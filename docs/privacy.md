# 개인정보 및 진단 / Privacy and diagnostics

## 한국어

**공조 위젯.** 진단 기록은 기본 OFF입니다. 켜면 시각, 지도·오버레이 상태, 공조 값과 명령 결과를 앱 내부에 저장합니다. 확인과 클립보드 복사는 수동입니다. 기록을 꺼도 일부 시스템 로그는 남습니다. USB 내보내기와 앱 내 기록 삭제 버튼은 없습니다. 앱 데이터 초기화 시 위젯 설정도 삭제됩니다.

**자동열선·통풍.** 선택형 저널은 기본 OFF입니다. 켜면 시각, 시동·READY, 좌석 점유, 프로필·공조 단계, 명령 결과와 오류가 기록됩니다. 사용자 요청과 쓰기 가능한 USB 로그 폴더 하나가 있을 때만 내보냅니다. 앱에서 저널을 중지하거나 기기 내 저널 파일을 삭제할 수 있습니다. USB 복사본은 USB에서 삭제해야 합니다. 저널을 꺼도 화면 표시용 서비스 상태 출력은 계속됩니다.

검토한 앱 기능에서 VIN·기기 ID의 명시적 수집과 자동 외부 전송 경로는 확인되지 않았습니다. 예외 메시지와 프레임워크 로그에는 환경 정보가 들어갈 수 있으므로 공유 전에 내용을 확인하세요.

## English

**Climate Widget.** The diagnostic history is off by default. When enabled, it writes timestamps, map/overlay status, climate readings and command results to local app preferences. Viewing or copying the report is manual. Android logcat can still contain lifecycle, activity and exception messages with the history off. The widget has no USB diagnostic export in this candidate. Turning history off stops new entries. It does not erase old entries. There is no in-app clear-history button. Android app-data reset also clears widget settings.

**Auto Seat Climate.** The optional local journal defaults to off. When enabled, it records timestamped ignition/READY and seat occupancy information, profile and climate levels, command results and errors. Export requires a user request and one writable HMG-API USB log folder. The app can disable journal writing and delete on-device journal files. USB copies must be deleted on the USB drive. Background status messages used by the UI still go to HMG-API service output with the journal off.

Source review found no explicit VIN or device-ID collection and no automatic external transfer in these app functions. Exception messages and framework-managed logs may carry environmental details. Keep raw reports local. To report an issue, share only the necessary redacted excerpt.
