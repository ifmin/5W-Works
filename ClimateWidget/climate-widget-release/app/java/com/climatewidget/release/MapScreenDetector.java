package com.climatewidget.release;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.util.Log;
import java.util.List;

/**
 * Korean Gen5W navigation screen gate.
 * Stock application exposes separate launchable entry points:
 * Public US Gen5W launchers label MapApp as MAP and NaviApp as NAV.
 * But Korean V039 on-car screen observations have reported NaviApp even
 * when the map is in front. Excluding NaviApp unconditionally therefore
 * hides the climate bar on the actual map.
 * Distinguishing menus requires a second, independent signal.
 */
final class MapScreenDetector {
    static final String TAG = "ClimateMapGate";
    static final String NAV_PACKAGE = "com.mnsoft.navi";
    static final String MAP_ACTIVITY = "com.mnsoft.navi.MapApp";
    static final String MENU_ACTIVITY = "com.mnsoft.navi.NaviApp";
    private final ActivityManager am;
    private String lastActivity = "";

    MapScreenDetector(Context context) {
        am = (ActivityManager) context.getApplicationContext().getSystemService(Context.ACTIVITY_SERVICE);
    }

    ComponentName foreground() {
        try {
            @SuppressWarnings("deprecation")
            List<ActivityManager.RunningTaskInfo> tasks = am.getRunningTasks(1);
            ComponentName top = tasks != null && !tasks.isEmpty() ? tasks.get(0).topActivity : null;
            String current = top == null ? "unknown" : top.flattenToShortString();
            if (!current.equals(lastActivity)) {
                lastActivity = current;
                // Log component names, never search text or saved destinations.
                Log.i(TAG, "foreground activity: " + current);
            }
            return top;
        } catch (Throwable ex) { Log.w(TAG, "Activity detection unavailable", ex); }
        return null;
    }

    // Old incorrectly learned map values from 0.5-0.7 are deliberately ignored.
    boolean trained() { return true; }
    boolean learn(ComponentName name) { return false; }

    boolean isMap(ComponentName top) {
        // V039 can report NaviApp even when MAP is actually shown.
        // The actual map/menu distinction is handled by NaviMapStateMonitor
        // using the fresh draw-state gate.
        return top != null && NAV_PACKAGE.equals(top.getPackageName())
            && (MAP_ACTIVITY.equals(top.getClassName())
                || MENU_ACTIVITY.equals(top.getClassName()));
    }

    boolean isNavMenu(ComponentName top) {
        return top != null && NAV_PACKAGE.equals(top.getPackageName())
            && MENU_ACTIVITY.equals(top.getClassName());
    }
}
