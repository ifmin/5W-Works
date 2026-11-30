# 엉뜨통풍 자동시작 | Seat Climate Auto Start

**v1.0.1** · 초기형 아이오닉 5용 비공식 HMG-API MOD

[한국어](#한국어) · [English](#english) · [최신 설치 파일](https://github.com/ifmin/5W-Works/releases/tag/SeatClimateAutoStart-v1.0.1)

## 한국어

시동 시 요일·시간대에 맞춰 운전석/조수석 열선·통풍과 핸들 열선을 자동으로 설정합니다. 조수석 미탑승 자동 OFF 및 진단 로그 관리 기능을 제공합니다.

![실제 차량 구동 화면](docs/actual-vehicle.jpg)

*2026-11-30 실차 촬영 사진. 화면 영역만 크롭한 원본이며, 이름 변경 전의 표시명(열선 통풍 / Auto Start)이 보입니다. v1.0.1은 명칭 변경판으로 제어 로직과 프로필 UI의 동작은 동일합니다.*

### 주요 기능

- 운전석·조수석 열선 1~3단, 통풍 1~3단 또는 OFF를 각각 설정
- 핸들 열선 자동 ON/OFF
- 요일 및 시간 구간별 프로필 3개, 개별 활성화 및 설정 자동 저장
- 조수석 미탑승 자동 OFF (OFF / 1분 / 3분 / 5분)
- 현재 시트·핸들 상태, 탑승·벨트 상태, 남은 시간 및 서비스 상태 표시
- 별도 진단 로그 관리 화면: 기록 ON/OFF, USB 내보내기, 내부 삭제

### 설치 및 업데이트

1. 초기형 아이오닉 5의 5W 인포테인먼트에서 HMG-API 및 NEMESIS 설치 환경을 준비합니다. MOD 선언은 HMG-API `>=1.1.0`입니다. 다른 차량/펌웨어의 호환성은 보장하지 않습니다.
2. [v1.0.1 릴리즈](https://github.com/ifmin/5W-Works/releases/tag/SeatClimateAutoStart-v1.0.1)에서 [SeatClimateAutoStart-v1.0.1-Korean.zip](https://github.com/ifmin/5W-Works/releases/download/SeatClimateAutoStart-v1.0.1/SeatClimateAutoStart-v1.0.1-Korean.zip)을 다운로드합니다. 소스 ZIP은 차량 설치 파일이 아닙니다.
3. 설치 ZIP을 압축 해제하고 `NEMESIS.data`, `packages/` 등 설치 내용물을 USB 최상위에 복사합니다. 기존의 다른 설치용 파일과 섞지 않습니다.
4. 정차 상태에서 NEMESIS로 설치한 뒤 앱을 실행합니다. 다른 자동 열선·통풍 MOD는 중복 제어를 피하기 위해 OFF로 설정합니다.
5. 기존 AutoSeatClimate / AutoSeatComfort는 동일 서명키라면 삭제하지 않고 업데이트할 수 있습니다. 설정과 MOD ID 및 APK 패키지는 유지됩니다. 업데이트 실패 시 무작정 삭제하지 말고 서명 및 기존 설정을 먼저 확인하세요.

### 사용 방법

| 화면 항목 | 사용 방법 |
| --- | --- |
| 전체 ON/OFF | 우측 스위치를 눌러 자동 제어를 활성화하거나 비활성화합니다. OFF는 자동화 중지이며 현재 열선·통풍을 즉시 끄는 버튼은 아닙니다. |
| 시동 | 프로필 설정 화면으로 이동합니다. 차량을 원격 시동하는 버튼이 아닙니다. |
| 프로필 1~3 | 이름 영역을 눌러 편집할 프로필을 선택합니다. 각 우측 스위치로 해당 프로필을 활성화합니다. |
| 초록 테두리 / NOW | 테두리는 선택한 편집 프로필입니다. NOW는 현재 시간에 해당하는 구간이며, 해당 프로필이 OFF여도 표시될 수 있습니다. 실제 적용에는 전체 및 해당 프로필 ON이 필요합니다. |
| 시작 / 종료 | 요일, 시, 분을 선택해 주간 구간을 지정합니다. 시작은 10분 단위, 종료의 59분은 다음 정각 직전까지를 뜻합니다. 시작과 종료가 같을 수 없습니다. |
| 운전석 / 조수석 | 열선·통풍 단계 또는 OFF를 각각 선택합니다. |
| 핸들 아이콘 | 해당 프로필의 핸들 열선을 ON/OFF로 설정합니다. |
| 조수석 탑승 아이콘 | 누를 때마다 OFF → 1분 → 3분 → 5분 → OFF 순으로 미탑승 자동 OFF 시간을 변경합니다. |
| 하단 상태 표시 | 실제 차량에서 조회한 열선·통풍·핸들 상태와 서비스 상태를 확인합니다. |

설정은 자동 저장됩니다. 활성 프로필의 시간이 중복되면 조정 안내가 표시됩니다. 자동 조정에 동의하면 편집 중인 구간을 유지하고 다른 구간을 줄이거나 완전히 겹친 프로필을 OFF로 변경합니다. 조정할 수 없는 경우 시간을 직접 수정하세요.

#### 자동 제어 시점

- 정상 시동 및 HV READY 조건에서 시동 시점의 활성 프로필을 적용합니다. 원격·예약 공조는 지원하지 않습니다.
- 시동 중 시간대가 바뀌거나 프로필을 편집해도 자동으로 새 프로필을 다시 적용하는 기능은 아닙니다. 다음 정상 시동에서 확인하세요.
- 조수석 미탑승 자동 OFF는 시동 시 설정한 조수석 열선/통풍이 작동하고 타이머가 활성화된 경우에만 적용됩니다. 탑승 확인 또는 수동 조작에 따른 상태 변경 시 자동 OFF가 취소될 수 있습니다. 미탑승이 확인되지 않으면 자동 OFF를 강제하지 않습니다.

### 로그 관리

신규 설치 시 진단 기능은 기본 **OFF**입니다. 기존 사용자의 저장된 설정은 업데이트 시 유지됩니다.

1. `로그 관리`에서 진단 기능 스위치를 ON으로 켭니다.
2. 정차 상태에서 문제를 재현한 뒤 진단 기능을 OFF로 끕니다.
3. USB에 `log/` 폴더가 존재하는지 확인하고 `USB로 로그 내보내기`를 누릅니다. 쓰기 가능한 USB 로그 폴더는 하나만 연결하세요.
4. `log_SeatClimateAutoStart_YYYYMMDD_HHMMSS.log` 파일을 확인합니다. 내보내기 후 내부 로그는 유지됩니다.
5. 필요하면 `내부 로그 삭제`를 사용합니다. 프로필과 설정은 삭제하지 않습니다.

내부 로그는 최대 약 10 MiB(5 MiB 파일 2개)로 순환 저장됩니다. 문제를 제보할 때에는 개인정보가 포함되어 있지 않은지 확인한 후 로그를 첨부하세요.

### 변경 이력

- **v1.0.1** — 한글/영문 공식 명칭, 앱 표시명, 화면 제목, MOD 표시명, USB 로그 파일명 변경. 기존 제어 로직, 서명 및 설정 구조 유지.
- **v1.0.0** — 최초 정식 공개. 정상 시동 기반 자동 제어, 3개 주간 프로필, 미탑승 자동 OFF 및 로그 관리.
- 이전 베타 변경 이력은 [README.txt](README.txt)를 참고하세요.

### 지원 및 저작권

- [GitHub Issues](https://github.com/ifmin/5W-Works/issues): 재현 조건, HMG-API 버전, 앱 버전과 필요한 로그를 포함해 제보해 주세요. 개인 편의용 비공식 프로그램이며 지원 및 호환성에는 제한이 있습니다. 정차 상태에서 확인하세요.
- [출처 및 이용 허락](ATTRIBUTION.md) · [AGPL-3.0 라이선스](LICENSE) · [빌드 안내 및 상세 변경 이력](README.txt)
- 기존 공조 관련 코드를 참고하였으며, 원본 코드 제작자 및 관련 개발자분들께 감사드립니다. 이용 허락 기록 및 적용 범위에 대해서는 ATTRIBUTION.md를 참고하세요. 기존 라이선스는 유지합니다.
- 빌드는 기존 SDK 및 소스 트리 외부에 보관하는 서명키를 사용하여 `bash build.sh`로 진행합니다.

## English

Seat Climate Auto Start is an unofficial HMG-API mod for the early IONIQ 5 with 5W infotainment. It applies seat heating, ventilation and steering wheel heating at normal ignition. The photograph above is a real vehicle photo cropped to the display; it shows the earlier app title before the v1.0.1 branding update.

### Features

- Independent driver/passenger heating or ventilation (levels 1–3 or OFF), steering wheel heating.
- Three weekly time-range profiles, independent toggles, automatic settings persistence.
- Passenger vacancy auto-off (OFF / 1 / 3 / 5 minutes), live status and diagnostic log management.

### Installation and updates

1. Prepare the HMG-API and NEMESIS environment (declared HMG-API requirement: `>=1.1.0`). Compatibility with other vehicles/firmware is not guaranteed.
2. Download [SeatClimateAutoStart-v1.0.1-Korean.zip](https://github.com/ifmin/5W-Works/releases/download/SeatClimateAutoStart-v1.0.1/SeatClimateAutoStart-v1.0.1-Korean.zip), not the source ZIP.
3. Extract the installation contents (`NEMESIS.data`, `packages/`, etc.) to the USB root. Install through NEMESIS while parked. Disable other automatic seat climate mods.
4. Update without uninstalling if signing identities match; the existing MOD/APK IDs and stored settings are retained.

### Usage

Enable the master switch. Select a profile by tapping its name and enable it using its own switch. Set start/end weekday and time, seat levels, wheel heating and the vacancy timer. Settings save automatically. The green outline identifies the selected profile; NOW indicates a matching time range, even if disabled. Overlapping enabled schedules require adjustment. The ignition tab is a settings page, not a remote-start control.

The applicable enabled profile is selected at normal ignition with HV READY; this version does not continuously reapply profiles as the schedule changes during a drive. Remote/scheduled climate is unsupported. Passenger auto-off requires confirmed vacancy and is cancelled when occupancy or a manual state change is detected. The master OFF switch disables automation rather than immediately switching off the current seat climate.

### Diagnostics

Diagnostics default to OFF for fresh installs; saved preferences are preserved. Enable diagnostics, reproduce the issue while parked, disable diagnostics, and export via the log management page to a writable USB `log/` folder. The export preserves internal logs; internal deletion does not reset settings. Check logs for personal information before sharing.

### Changelog and attribution

- v1.0.1 — Branding and USB log filename update; control behavior, settings and signing identities unchanged.
- v1.0.0 — First stable release.

See [README.txt](README.txt) for build instructions and beta history, [ATTRIBUTION.md](ATTRIBUTION.md) for upstream attribution and permission notes, and [LICENSE](LICENSE) for AGPL-3.0. Build with `bash build.sh` using the existing SDK and signing keys kept outside the source tree. Report issues via [GitHub Issues](https://github.com/ifmin/5W-Works/issues). Test while parked; support is limited.
