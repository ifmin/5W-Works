# 공조 위젯 | Climate Widget

[한국어](#공조-위젯--climate-widget) · [English](#english)

현대·기아 Gen5W 내비게이션 지도 위에서 좌석 열선·통풍 및 공조 기능을 조작하는 미니 위젯입니다. 국내 초기형 아이오닉 5를 기준으로 개발했습니다. 차량 UI는 한국어이며 NEMESIS Store에는 **Climate Widget**으로 표시됩니다.

![실차 구동 화면: 상단 다크 모드와 열선, 하단 라이트 모드와 통풍](docs/actual-vehicle.jpg)

*실제 차량 구동 사진 — 상단: 다크 모드 + 열선 / 하단: 라이트 모드 + 통풍. 제공된 사진의 개인정보 가림 처리를 유지했습니다.*

## 다운로드

[**v1.0.0 정식 릴리즈**](https://github.com/ifmin/5W-Works/releases/tag/ClimateWidget-v1.0.0)

| 파일 | 용도 |
| --- | --- |
| `ClimateWidget-v1.0.0-nemesis.zip` | USB 설치용 |
| `ClimateWidget-v1.0.0-nemesis-package.zip` | NEMESIS Store용 패키지 |
| `ClimateWidget-v1.0.0-source.zip` | 공개 빌드 소스 |
| `SHA256SUMS.txt` | 파일 무결성 확인 |

## 주요 기능

- 운전석·조수석 열선 및 통풍 1~3단, 핸들 열선, A/C, DRIVER ONLY
- 순정 지도 화면 오버레이, 위치 저장, 활성화 설정 재부팅 복원
- 계절별 열선/통풍 모드, 순정 테마 연동 및 주간/야간 고정
- 충전구 열기·닫기 명령, 별도 진단 로그 관리 (기본 OFF)

개인용 beta19의 메인 위젯을 바탕으로 한 독립 공개판입니다. 오토락 연동, 가상엔진 제2 위젯 및 자동 송풍 실험 기능은 포함하지 않습니다.

## 설치 및 호환성

1. NEMESIS 및 HMG-API 1.1.0-rc.10 이상을 준비합니다 (스토어 패키지 버전 `1.0.99.10` 이상).
2. USB 설치 시 `-nemesis.zip`을 압축 해제하고 `NEMESIS.data`, `packages/`, `log/`, `README.txt`를 USB 최상위에 복사한 뒤 NEMESIS에서 설치합니다. 스토어 설치에는 `-nemesis-package.zip`을 사용합니다.
3. 개인용 공조 위젯을 사용 중이라면 먼저 해당 위젯을 OFF로 설정합니다. 두 위젯을 동시에 실행하지 않습니다.
4. 설치 후 차량의 공조 위젯 앱을 실행합니다.

국내 초기형 아이오닉 5 (Gen5W, `NEEV.KOR.*.*`) 기준입니다. 다른 차종 및 펌웨어는 검증되지 않았습니다. 이 패키지는 개인용과 별도 ID를 사용합니다.

## 사용 방법

| 조작 | 설명 |
| --- | --- |
| 지도 위젯 실행 / 위젯 끄기 | 앱에서 시작 또는 중지. 활성 설정은 재부팅 후 복원됩니다. |
| 열선 / 통풍 버튼 짧게 터치 | 계절 모드 전환 |
| 열선 / 통풍 버튼 드래그 | 위젯 이동 및 위치 저장 |
| 운전석 / 조수석 | 각 좌석 OFF → 3 → 2 → 1 → OFF 순으로 전환 |
| 핸들 열선 / A/C | 열선 모드에서는 핸들 열선, 통풍 모드에서는 A/C ON/OFF |
| DRIVER ONLY | 운전석 전용 공조 ON/OFF |
| 충전구 아이콘 | READY·P단·정차 상태에서만 열기/닫기 명령 전송 |
| 위젯 테마 | 순정 테마 연동, 주간 고정, 야간 고정 |

제어는 READY 상태 및 순정 지도 화면에서 가능합니다. A/C 조작은 에어컨 ON/OFF만 제어하며 풍량·풍향·AUTO를 자동 변경하지 않습니다. 충전구 표시는 마지막으로 전송에 성공한 명령이며 실제 개폐 상태의 센서값이 아닙니다. 반드시 실제 상태를 확인하세요. 설정 및 조작은 안전하게 정차한 상태에서 진행하세요.

### 로그 관리

기록은 기본 OFF입니다. 앱의 **로그 관리**에서 위젯 서비스 실행 중에만 기록을 시작할 수 있습니다. 기록 종료 후 USB의 `log` 폴더에 복사할 수 있습니다. USB 복사는 내부 로그를 유지하며, 내부 삭제는 USB 로그를 삭제하지 않습니다. 필요한 경우에만 기록을 켜세요.

### 업데이트 및 문제 해결

이후 같은 공개 패키지 ID 및 서명키를 사용하는 호환 업데이트를 설치합니다. 개인용 위젯과 공개용 위젯을 동시에 실행하지 마세요. 위젯이 보이지 않으면 지도 위젯 실행 상태, 순정 지도 화면, READY 상태, HMG-API 및 호환 펌웨어를 확인하세요. 지원 요청 시 차량·펌웨어·HMG-API 버전과 재현 방법을 적고, 로그에 개인정보가 있는지 확인 후 공유하세요.

## 변경 이력

- **v1.0.0** — 최초 공개 안정화판. 개인용 beta19 기반 A/C 제어, 독립 충전구 제어, 별도 로그 관리, 영문 스토어 메타데이터. 공개용 패키지 분리.

## 검증 및 출처

호스트 모의 테스트 140개 통과는 기존 [TEST_RESULTS.txt](TEST_RESULTS.txt)에 기록되어 있습니다. 2026-11-30 개발자가 실차 사용 완료를 보고했으며 첨부 사진에서 다크+열선 및 라이트+통풍 UI를 확인할 수 있습니다. 모든 차종이나 개별 기능의 독립적인 검증을 의미하지 않습니다.

원본 참고: **Gen5W Climate Mini 0.9.10 — yong1045-code**. 개발자 ifmin은 원제작자로부터 이용 및 공개 배포 허락을 받았다고 확인했습니다. 원본 제작자께 감사드립니다. 원본 출처 및 권리 조건은 [ATTRIBUTION.md](ATTRIBUTION.md)를 참조하세요. 원본에 확인되지 않은 라이선스를 새로 부여하지 않습니다.

---

## English

**Climate Widget v1.0.0** is a Korean-language map overlay for Hyundai/Kia Gen5W, developed for the early Korean IONIQ 5. The real vehicle photo above shows dark mode with seat heating (top) and light mode with ventilation (bottom).

- [Download v1.0.0](https://github.com/ifmin/5W-Works/releases/tag/ClimateWidget-v1.0.0)
- Requires NEMESIS and HMG-API 1.1.0-rc.10 or later (Store version 1.0.99.10+). Other vehicles and firmware are untested.
- USB: extract `-nemesis.zip` to the USB root and install using NEMESIS. Store: use `-nemesis-package.zip`. Turn off the personal overlay before using the public one.
- Open the app and select Start map widget (지도 위젯 실행). Controls require READY and the stock map screen. Tap the season button to switch heat/ventilation; drag it to move the widget. Seat levels cycle OFF → 3 → 2 → 1 → OFF. Heating mode offers heated steering wheel; ventilation mode offers A/C. DRIVER ONLY is available in both. A/C toggles only, without automatic fan/direction/AUTO changes.
- The charge door button sends commands only in READY, Park and stationary status. Its indication represents the last successfully sent command, not the actual door position. Verify the door physically. Operate while safely parked.
- Select system, light or dark theme in settings. Enabled state and position are saved. Diagnostic logging defaults to OFF; start/stop in the separate log screen, then export to the USB `log` folder. Internal deletion does not delete USB copies.
- v1.0.0: initial public stable release; no AutoLock integration, virtual-engine second widget or experimental fan automation.

See [Attribution and permission](ATTRIBUTION.md) for upstream Gen5W Climate Mini 0.9.10 (yong1045-code) and the maintainer's confirmation of permission to use and publicly distribute. No unverified upstream license is assigned.
