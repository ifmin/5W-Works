package com.climatewidget.release;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Parcel;
import android.os.SystemClock;
import android.util.Log;

/**
 * Optional read-only observer of the stock MNSoft navigation map-view state.
 * Korean Gen5W launcher smali documents an exported bindable service:
 * com.mnsoft.navi/.InterfaceService, IInterfaceService.getNaviMapViewState(),
 * Binder transaction 5. Different firmware may not expose this interface.
 * A missing/unavailable service must never make MAP disappear by itself.
 * This class sends no navigation commands and never reads search text.
 */
final class NaviMapStateMonitor {
    private static final String TAG = "ClimateNaviMapState";
    private static final String NAV_PKG = "com.mnsoft.navi";
    private static final String NAV_SERVICE = "com.mnsoft.navi.InterfaceService";
    private static final String DESCRIPTOR = "com.mnsoft.navi.IInterfaceService";
    private static final int GET_MAP_VIEW = 5;
    private static final int GET_DRAW_VIEW = 13; // stock IInterfaceService.getNaviDrawViewState()

    private volatile IBinder remote;
    private volatile Boolean stable;
    private volatile boolean hasSeenMapTrue;
    private volatile long stableAt;
    private volatile boolean started;
    private volatile Boolean lastMapRaw;
    private volatile Integer lastDrawRaw;
    private volatile Integer stableDraw;
    private volatile long stableDrawAt;
    private Integer lastDrawCandidate;
    private int drawConsistent;
    private volatile String diagnostic = "waiting for NAV binder";
    private HandlerThread worker;
    private Handler background;
    private Context context;
    private boolean bound;
    private boolean everLogged;
    private Boolean lastRaw;
    private int consistent;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder service) {
            try {
                String actual = service.getInterfaceDescriptor();
                if (!DESCRIPTOR.equals(actual)) {
                    Log.w(TAG, "Unavailable nav interface: " + actual);
                    remote = null;
                    return;
                }
                remote = service;
                diagnostic = "bound";
                Log.i(TAG, "Read-only nav map-view observer connected");
            } catch (Throwable ex) {
                remote = null;
                Log.w(TAG, "Nav map observer could not attach", ex);
            }
        }
        @Override public void onServiceDisconnected(ComponentName name) {
            remote = null;
            diagnostic = "disconnected";
            lastMapRaw = null;
            lastDrawRaw = null;
            stableDraw = null;
            stableDrawAt = 0;
            lastDrawCandidate = null;
            drawConsistent = 0;
            stable = null;
            stableAt = 0;
            Log.i(TAG, "Nav map observer disconnected");
        }
    };

    void start(Context ctx) {
        if (started) return;
        started = true;
        context = ctx.getApplicationContext();
        worker = new HandlerThread("climate-map-state");
        worker.start();
        background = new Handler(worker.getLooper());
        try {
            Intent intent = new Intent().setClassName(NAV_PKG, NAV_SERVICE);
            bound = context.bindService(intent, connection, Context.BIND_AUTO_CREATE);
            diagnostic = bound ? "binding" : "bind refused";
            Log.i(TAG, "Nav map observer bind result: " + bound);
        } catch (Throwable ex) {
            bound = false;
            diagnostic = "bind error: " + ex.getClass().getSimpleName();
            Log.w(TAG, "Nav map observer unavailable; use foreground fallback", ex);
        }
        background.post(sample);
    }

    private final Runnable sample = new Runnable() {
        @Override public void run() {
            if (!started) return;
            IBinder b = remote;
            if (b != null && b.isBinderAlive()) {
                Parcel data = Parcel.obtain();
                Parcel reply = Parcel.obtain();
                try {
                    data.writeInterfaceToken(DESCRIPTOR);
                    if (b.transact(GET_MAP_VIEW, data, reply, 0)) {
                        reply.readException();
                        boolean current = reply.readInt() != 0;
                        lastMapRaw = current;
                        Boolean previous = lastRaw;
                        consistent = previous != null && previous.booleanValue() == current
                                ? Math.min(consistent+1, 20) : 1;
                        lastRaw = Boolean.valueOf(current);
                        if (consistent >= 3) {
                            if (current) hasSeenMapTrue = true;
                            Boolean next = Boolean.valueOf(current);
                            if (!next.equals(stable) || !everLogged) {
                                Log.i(TAG, "Stock nav getNaviMapViewState=" + current);
                                everLogged = true;
                            }
                            stable = next;
                            stableAt = SystemClock.uptimeMillis();
                        }
                    }
                    // A second, independent, read-only OEM query. The meaning of
                    // this int is not guessed; we only record values to compare
                    // a real MAP screen against the NAV search menu.
                    Parcel drawReq = Parcel.obtain();
                    Parcel drawRep = Parcel.obtain();
                    try {
                        drawReq.writeInterfaceToken(DESCRIPTOR);
                        if (b.transact(GET_DRAW_VIEW, drawReq, drawRep, 0)) {
                            drawRep.readException();
                            int value = drawRep.readInt();
                            lastDrawRaw = value;
                            if (lastDrawCandidate != null && lastDrawCandidate.intValue() == value) {
                                drawConsistent = Math.min(drawConsistent + 1, 20);
                            } else {
                                lastDrawCandidate = value;
                                drawConsistent = 1;
                            }
                            if (drawConsistent >= (value == 2 ? 1 : 2)) {
                                stableDraw = Integer.valueOf(value);
                                stableDrawAt = SystemClock.uptimeMillis();
                            }
                        } else {
                            lastDrawRaw = null;
                            stableDraw = null;
                        }
                    } catch (Throwable readError) {
                        lastDrawRaw = null;
                        stableDraw = null;
                        diagnostic = "draw read error: " + readError.getClass().getSimpleName();
                    } finally {
                        drawRep.recycle();
                        drawReq.recycle();
                    }
                } catch (Throwable ex) {
                    diagnostic = "map read error: " + ex.getClass().getSimpleName();
                    stable = null;
                    stableDraw = null;
                    consistent = 0;
                    Log.w(TAG, "Nav map read failed; use foreground fallback", ex);
                } finally {
                    reply.recycle();
                    data.recycle();
                }
            }
            if (started && background != null) background.postDelayed(this, 250);
        }
    };

    /** Exposes only OEM numeric screen states; never reads addresses or search text. */
    String diagnosticSnapshot() {
        String m = lastMapRaw == null ? "?" : (lastMapRaw ? "1" : "0");
        String d = lastDrawRaw == null ? "?" : String.valueOf(lastDrawRaw);
        boolean active = remote != null && remote.isBinderAlive();
        return "binder=" + (active ? "OK" : diagnostic) + " map=" + m + " draw=" + d;
    }

    /** null means no trustworthy fresh reading: caller may fall back to NAV Activity. */
    Boolean mapVisible() {
        // Fail open until the OEM signal has actually reported MAP=true at least once.
        // Some V039 firmware may expose the method but leave it false permanently.
        if (!hasSeenMapTrue || stable == null || SystemClock.uptimeMillis() - stableAt > 2400) return null;
        return stable;
    }

    /**
     * Korean V039 parked test (MAP -> NAV Search/Route -> MAP):
     * draw 1 -> 2 -> 1 with the foreground reported as NaviApp.
     * Read-only OEM response; no search terms or destinations are accessed.
     * Return false for missing/stale/unexpected values to preserve the map.
     */
    boolean navSearchVisible() {
        return stableDraw != null && stableDraw.intValue() == 2
                && SystemClock.uptimeMillis() - stableDrawAt <= 2400;
    }

    // Require the observed V039 MAP draw=1, reject missing or stale values.
    int freshDraw() { Integer d=stableDraw; return d!=null && remote!=null && remote.isBinderAlive() && SystemClock.uptimeMillis()-stableDrawAt<=1200?d:-1; }
    void stop() {
        started = false;
        if (background != null) background.removeCallbacksAndMessages(null);
        if (bound && context != null) {
            try { context.unbindService(connection); } catch (Throwable ignored) { }
        }
        bound = false;
        remote = null;
        if (worker != null) worker.quitSafely();
        worker = null;
        background = null;
    }
}
