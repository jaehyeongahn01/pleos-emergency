<div align="center">

# 🚨 강도 몰래 신고 🚨

**원형교차로 팀**

택시 기사가 위협받는 상황에서, 핸들의 음소거 버튼만 눌러 강도에게  
들키지 않고 긴급 신고하는 Pleos Connect 차량용 앱

**APK:** [`apk/원형교차로_강도몰래신고_release.apk`](apk/원형교차로_강도몰래신고_release.apk)

![Platform](https://img.shields.io/badge/Platform-Pleos%20Connect-14204A)
![Android](https://img.shields.io/badge/Android-minSdk%2028-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)
![Version](https://img.shields.io/badge/Version-0.3.0-E5484D)

<img src="docs/images/gangdo_main.png" width="860" alt="강도 몰래 신고 메인 이미지">

<video src="https://github.com/jaehyeongahn01/pleos-emergency/raw/main/docs/demo/gangdo_demo_v0.3.0.mp4" width="860" controls muted></video>

**[▶ 시연 영상 보기 (v0.3.0 새 화면)](docs/demo/gangdo_demo_v0.3.0.mp4)**  
<sub>[이전 버전(v0.2.0) 시연 영상](docs/pleos-emergency_upload/docs/demo/gangdo_main_mov.mp4)</sub>

</div>

---

현재 버전은 **0.3.0 (새 화면 디자인: 왼쪽 메뉴, 작동 테스트, 신고 기록)** 입니다.  
계속 업데이트하고 있으며, 변경 내용은 [CHANGELOG.md](CHANGELOG.md)에 기록합니다.

---

## 📖 목차

1. [APK 파일 위치](#apk-파일-위치)
2. [한눈에 보기](#한눈에-보기)
3. [기능 구현 현황](#기능-구현-현황)
4. [테스트 환경](#테스트-환경)
5. [실행 방법](#실행-방법)
6. [소스에서 빌드](#소스에서-빌드)
7. [동작 구조](#동작-구조)
8. [에뮬레이터 검증 결과](#에뮬레이터-검증-결과)
9. [확인 필요한 제한 사항들](#확인-필요한-제한-사항들)
10. [로드맵](#로드맵)

---

## APK 파일 위치

| 항목 | 경로 |
|---|---|
| release APK | [`apk/원형교차로_강도몰래신고_release.apk`](apk/원형교차로_강도몰래신고_release.apk) |
| 패키지명 | `com.example.emergency` |
| 버전 | 0.3.0 (versionCode 4) |

---

## 한눈에 보기

<div align="center">

<img src="docs/images/gangdo_main_2.png" width="900" alt="MUTE 버튼 4번으로 강도 몰래 신고하는 4컷 만화">

</div>

1. 운행을 시작할 때 앱을 한 번 실행해 둡니다. 이후에는 재부팅해도 자동으로 시작됩니다.
2. 기사는 평소처럼 내비게이션 등 다른 앱을 사용합니다.
3. 위급할 때 핸들의 **MUTE 버튼을 빠르게 4번** 누릅니다.
4. 앱이 화면을 바꾸지 않고 패턴을 인식하고, 주행 정보 영역 맨 윗줄에 작은 파란 점으로 인식됐음을 알려 줍니다.
5. 설정해 둔 문구로 신고 메시지가 만들어집니다. (실제 발송은 다음 단계)

<table>
<tr>
<td width="50%" align="center"><img src="docs/images/overlay_before_final.png" alt="MUTE 4회 입력 전"><br><b>MUTE 4회 입력 전</b></td>
<td width="50%" align="center"><img src="docs/images/overlay_dot.png" alt="MUTE 4회 입력 후"><br><b>MUTE 4회 입력 후</b></td>
</tr>
</table>

<div align="center">

*내비게이션이 떠 있는 상태에서 MUTE 4회 입력 전(왼쪽)과 후(오른쪽)의 화면입니다.  
차량 배터리와 0km/h 사이의 “파란 점”이 인식 표시입니다.*

</div>

---

## 기능 구현 현황

| 기능 | 상태 |
|---|---|
| MUTE 버튼 4회 연속 누르기 감지 (다른 앱 사용 중에도 동작) | ✅ 구현, 에뮬레이터 검증 |
| 오인식 방지 (누름 간격 1.5초 초과 시 다시 셈, 3회 이하 무시) | ✅ 구현, 에뮬레이터 검증 |
| 기존 음소거 동작 유지 (짝수 횟수라 원래 소리 상태로 돌아옴) | ✅ 구현, 에뮬레이터 검증 |
| 인식 표시 점 (앱에서 끄거나 재부팅하면 사라짐) | ✅ 구현, 에뮬레이터 검증 |
| 부팅 시 자동 시작 | ✅ 구현, 에뮬레이터 검증 |
| 앱 아이콘 (Pleos 기본 앱 스타일, 독과 앱 목록에 표시) | ✅ 구현, 에뮬레이터 검증 |
| 화면 구성 (위쪽 로고 + 왼쪽 메뉴: 홈 / 신고 설정 / 작동 테스트 / 신고 기록 / 도움말) | ✅ 구현, 에뮬레이터 검증 |
| 사용법 안내 (처음 실행 시 자동 표시, '도움말'로 다시 보기) | ✅ 구현, 에뮬레이터 검증 |
| 작동 테스트 (실제 신고 없이 MUTE 4회 감지 시험) | ✅ 구현, 에뮬레이터 검증 |
| 신고 기록 (실제 인식과 테스트 이력, 상세 보기) | ✅ 구현, 에뮬레이터 검증 |
| 신고 설정 (수신 번호, 차량번호, 문구 편집, 미리보기) | ✅ 구현, 에뮬레이터 검증 |
| 인식 시 설정한 문구로 신고 메시지 생성 | ✅ 구현, 에뮬레이터 검증 (생성까지만) |
| 신고 메시지 실제 발송 (문자 등) |  예정 (발송 방식 결정 필요) |
| GPS 위치 연동 (메시지의 {위치}) |  예정 |
| 평범한 앱처럼 보이는 위장 UI |  예정 (현재 화면은 검증용) |

---

## 테스트 환경

| 항목 | 값 |
|---|---|
| 에뮬레이터 | **Pleos Connect v2.1.0** (AVD 이름 `Pleos_Connect_v2.1.0`, 빌드 `RELEASE.release_connect_v2.1.0`) |
| 시스템 이미지 | `system-images/android-34/pleos_car_emulator/arm64-v8a` (Android Automotive, 42dot) |
| Android 버전 | Android 14 (API 34) |
| 화면 규격 | **2560 × 1440 px, 160 dpi** (1dp = 1px), 가로 |
| 에뮬레이터 RAM | 4 GB |
| 테스트한 사용자 | 운전자 프로필 (user 10) |
| 호스트 | macOS (Apple Silicon), Android Studio (내장 JDK 21로 빌드, 컴파일 대상은 Java 17) |
| 빌드 도구 | Gradle 8.11.1, Android Gradle Plugin 8.7.3, Kotlin 2.0.21 |
| 앱 SDK 설정 | minSdk 28, targetSdk 34, compileSdk 34 |

---

## 실행 방법

### 1. 설치

```bash
adb install apk/원형교차로_강도몰래신고_release.apk
```

### 2. 앱 실행

앱 목록에서 앱을 한 번 엽니다. Android는 설치 후 한 번도 실행하지 않은 앱에는 부팅 알림을 보내지 않기 때문에, 이 단계를 거쳐야 이후 재부팅 때 자동으로 시작됩니다.

### 3. 접근성 서비스 켜기 (필수)

버튼 입력은 접근성 서비스로 받기 때문에, 서비스를 켜야 동작합니다. 에뮬레이터에서는 아래 명령으로 켜는 것을 확인했습니다. 이미 켜져 있는 다른 접근성 서비스는 그대로 두고 이 앱의 서비스만 추가합니다.

```bash
CUR=$(adb shell settings get secure enabled_accessibility_services | tr -d '\r'); [ "$CUR" = "null" ] && CUR=""
case "$CUR" in *com.example.emergency*) ;; *) adb shell settings put secure enabled_accessibility_services "com.example.emergency/com.example.emergency.ButtonService${CUR:+:$CUR}" ;; esac
adb shell settings put secure accessibility_enabled 1
```

홈 화면에 **"안전모드 활성화 / 감지 준비 중"**(초록)이 보이면 준비된 것입니다. 꺼져 있으면 "안전모드 꺼짐"과 함께 접근성 설정을 여는 버튼이 나옵니다. Pleos 설정 화면에서 직접 켜는 경로는 아직 확인하지 못했습니다.

### 4. 앱 화면

앱을 열면 왼쪽 메뉴로 다섯 화면을 오갑니다.

<table>
<tr>
<td width="50%"><img src="docs/images/home.png" alt="홈"><br><b>홈</b></td>
<td width="50%"><img src="docs/images/test.png" alt="작동 테스트"><br><b>작동 테스트</b></td>
</tr>
<tr>
<td width="50%"><img src="docs/images/settings.png" alt="신고 설정"><br><b>신고 설정</b></td>
<td width="50%"><img src="docs/images/records.png" alt="신고 기록"><br><b>신고 기록</b></td>
</tr>
</table>

- **홈**: 안전모드 상태를 보여 줍니다. 감지 준비 중(초록), 감지 꺼짐(접근성 설정을 켜러 가는 버튼), 인식됨(**인식 표시 끄기** 버튼) 세 가지 상태가 있습니다.
- **작동 테스트**: 실제 신고 없이 MUTE 4회가 감지되는지 시험합니다. 이 화면이 열려 있는 동안에는 파란 점과 신고 메시지가 만들어지지 않고, 끝낸 시험은 신고 기록에 (테스트)로 남습니다.
- **신고 설정**: 수신 번호(여러 개는 쉼표로 구분), 차량번호, 신고 메시지 문구를 정하고 미리보기로 확인합니다. 문구에는 `{시각}` `{위치}` `{차량}` 을 넣을 수 있습니다. 값을 고치는 화면은 키보드가 필요해서 주행 중에는 사용이 제한되도록 했습니다.
- **신고 기록**: 실제 인식(파란 점)과 작동 테스트(회색 점)의 이력, 항목별 상세(시각, 당시 화면, 만들어진 메시지)를 봅니다. 최근 100건을 기기 안에만 보관합니다.

> 입력한 번호는 기기 안에만 저장되며 저장소에는 올라가지 않습니다. 위 화면의 번호는 예시용 가짜 번호입니다.  
현재 버전은 감지되면 이 설정으로 메시지를 만들어서 기록하는 데까지 구현했고, 실제 발송은 아직 없습니다.

### 5. 사용법 안내 (도움말)

앱을 처음 열면 6쪽짜리 사용법 안내가 자동으로 나옵니다.  
이후에는 왼쪽 메뉴의 **도움말**로 다시 볼 수 있습니다.

<table>
<tr>
<td width="33%"><img src="docs/images/guide_screen.png" alt="화면 구성 안내"><br><b>화면 구성 안내</b></td>
<td width="33%"><img src="docs/images/guide_wheel.png" alt="핸들 버튼 안내"><br><b>핸들 버튼 안내</b></td>
<td width="33%"><img src="docs/images/guide_page.png" alt="인식되면 안내"><br><b>인식되면 안내</b></td>
</tr>
</table>

### 6. MUTE 버튼 입력 테스트

에뮬레이터에는 핸들 MUTE 버튼이 없습니다.  
그래서 가상 하드웨어 키보드를 만들어 MUTE 키를 보내는 스크립트를 제공하였습니다.

```bash
# 내비게이션 등 다른 앱을 띄워 둔 상태에서
./tools/mute_button.sh
# 스페이스/엔터 = MUTE 한 번 누르기, q = 종료
```

- 빠르게 4번 누르면 화면 왼쪽 위 배터리와 km/h 사이에 파란 점이 나타납니다.
- 앱을 열면 홈 화면이 "신호가 인식되었습니다"로 바뀌고, 신고 기록에 시각과 당시 화면이 남습니다.
- 점을 끄려면 홈 화면의 **인식 표시 끄기**를 누르거나 재부팅합니다.
- 실제 신고 없이 시험하려면 앱의 **작동 테스트**를 열어 둔 상태에서 누릅니다.
- 자동으로 4번 입력하려면 `adb shell uinput - < tools/mute_x4.jsonl` 을 실행합니다.

> **주의**: `adb shell input keyevent` 로 보낸 키는 접근성 서비스에 전달되지 않습니다. 반드시 위 스크립트(uinput 가상 장치)를 사용해 주세요.

로그는 `adb logcat -s BootProbe` 로 볼 수 있습니다.

---

## 소스에서 빌드

```bash
# debug 빌드
./gradlew assembleDebug

# 제출용 release APK (서명 키 필요) → apk/<팀명>_<앱이름>_release.apk
./gradlew exportReleaseApk
```

release 서명에는 저장소에 포함되지 않은 `keystore.properties` 가 필요합니다.

```properties
storeFile=/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

APK 파일명에 쓰는 팀명과 앱 이름은 `gradle.properties` 의 `submission.teamName`, `submission.appName` 에서 바꿀 수 있습니다.

---

## 동작 구조

```text
핸들 MUTE 버튼
   │  (키 이벤트, 다른 앱이 화면에 있어도 수신)
   ▼
ButtonService (AccessibilityService)
   ├─ 4회 연속 누르기 판단 (간격 ≤ 1.5초)
   ├─ 작동 테스트 화면이 열려 있으면(TestMode): 횟수만 알리고 신고는 만들지 않음 → 신고 기록에 (테스트)
   └─ 실제 인식이면
        ├─ 인식 상태 저장 (시각, 횟수, 당시 앱, 부팅 번호)
        ├─ DetectOverlay: 파란 점 표시 (터치 통과, 끌 때까지 유지)
        └─ ReportMessage: 설정한 문구로 신고 메시지 생성 → 신고 기록 (발송은 다음 단계)

BootReceiver → ProbeService (foreground service): 부팅 시 자동 시작, 상주 확인

MainActivity (틀: 위쪽 로고 + 왼쪽 메뉴)
   ├─ HomeScreen      안전모드 상태, 인식 표시 끄기
   ├─ SettingsScreen  신고 설정 목록 → EditActivity (값 편집, 정차 중에만)
   ├─ TestScreen      작동 테스트
   ├─ RecordsScreen   신고 기록
   └─ HelpScreen      도움말 (처음 실행 시 자동 표시)
```

| 파일 | 역할 |
|---|---|
| `app/src/main/java/com/example/emergency/ButtonService.kt` | 버튼 입력 감지, 패턴 판단, 인식 기록, 시험 모드 처리 |
| `.../DetectOverlay.kt` | 인식 표시 점 (크기, 위치, 색은 파일 하단 상수) |
| `.../MainActivity.kt` | 틀(로고, 왼쪽 메뉴)과 화면 전환 |
| `.../HomeScreen.kt`, `.../SettingsScreen.kt`, `.../TestScreen.kt`, `.../RecordsScreen.kt`, `.../HelpScreen.kt` | 메뉴별 화면 (`Screen.kt`가 공통 틀) |
| `.../EditActivity.kt` | 신고 설정 값 편집 (키보드 입력, 정차 중에만) |
| `.../ReportMessage.kt`, `.../ReportLog.kt` | 신고 메시지 설정·생성, 신고 기록 저장 |
| `.../TestMode.kt` | 작동 테스트 중에만 켜지는 시험 모드 (연장이 끊기면 자동 해제) |
| `.../GuideArt.kt` | 도움말 그림 (실제 화면 캡처, 핸들 사진 위 설명) |
| `.../Ui.kt`, `.../Icons.kt` | 차량 화면용 공통 스타일, 선 아이콘 |
| `.../BootReceiver.kt`, `.../ProbeService.kt` | 부팅 시 자동 시작, 상주 서비스 |
| `.../EventLog.kt` | 이벤트 로그 (logcat 태그 `BootProbe`) |
| `tools/mute_button.sh`, `tools/mute_x4.jsonl` | 에뮬레이터용 MUTE 입력 도구 |
| `docs/design/` | 화면 디자인 시안 |

---

## 에뮬레이터 검증 결과

| 시나리오 | 결과 |
|---|---|
| 내비게이션이 떠 있을 때 MUTE 4회 연속 | 인식됨, 화면은 내비 그대로 |
| MUTE 3회 / 2초 간격으로 천천히 누르기 | 인식 안 됨 |
| 인식 후 15초 경과 | 표시 점 유지 |
| 인식 후 재부팅 | 표시 점 사라짐, 이후 다시 인식 가능 |
| 앱을 한 번 실행한 뒤 재부팅 | 백그라운드 서비스와 버튼 감지 자동 재시작 |
| 설치만 하고 실행하지 않은 채 재부팅 | 자동 시작 안 됨 (Android 정책) |
| 작동 테스트 화면에서 MUTE 3회 / 4회 | 체크 3개 / 4개와 "감지 성공". 파란 점과 신고 메시지는 만들어지지 않음 |
| 작동 테스트를 마친 뒤 신고 기록 | (테스트)로 남음 (회색 점) |
| 내비게이션 사용 중 MUTE 4회 (작동 테스트 밖) | 파란 점 표시, 홈이 "인식됨"으로 바뀜, 신고 기록에 실제 항목(파란 점) 추가 |
| 홈에서 인식 표시 끄기 | 파란 점이 꺼지고 홈이 "감지 준비 중"으로 돌아옴 |
| 신고 설정에서 값 저장 | 목록과 미리보기에 바로 반영. 키보드가 올라와도 입력창과 미리보기가 가려지지 않음 |
| 처음 설치 후 앱 첫 실행 | 도움말이 자동으로 열리고, 마지막 쪽의 '시작하기'로 홈으로 이동 |
| v0.2.0 위에 덮어 설치 | 기존 설정 유지, 첫 화면은 홈 |

---

## 확인 필요한 제한 사항들

- **실차 핸들 버튼**: 에뮬레이터에서는 가상 키보드로 MUTE 키를 보냈습니다. 실차 핸들 버튼이 같은 경로(`KEYCODE_VOLUME_MUTE`)로 들어오는지는 아직 확인하지 못했습니다.
- **시동 OFF/ON**: 에뮬레이터의 재부팅으로 대신 시험했습니다. 실차에서 시동을 끄면 헤드유닛이 재부팅되는지, 절전만 하는지는 확인이 필요합니다.
- **시스템 볼륨 팝업**: MUTE를 누를 때마다 Pleos 시스템의 볼륨 팝업이 잠깐 표시됩니다. 앱에서 제어할 수 없습니다.
- **접근성 서비스 켜기**: 실차에서 사용자가 직접 켜는 경로와 앱 마켓 심사 허용 여부는 확인이 필요합니다.
- **표시 점 위치**: 2560×1440, 160dpi 화면에 맞춘 값입니다. 화면 규격이 다르면 위치가 달라질 수 있습니다.
- **작동 테스트 중 음소거**: 작동 테스트에서도 MUTE 키 자체는 막지 않아서, 누를 때마다 실제 음소거가 켜졌다 꺼집니다. 4번을 누르면 원래 상태로 돌아옵니다.
- **작동 테스트와 실제 신고**: 작동 테스트 화면이 열려 있는 동안에는 실제 신고가 만들어지지 않습니다. 다른 메뉴로 이동하거나 앱이 가려지면 바로 해제됩니다. 화면 갱신이 끊기면 몇 초 뒤 저절로 풀리도록 만들었습니다(강제 종료 상황은 따로 시험하지 않았습니다).

---

## 로드맵

- [ ] 신고 메시지 실제 발송 (방식 결정 필요)
- [ ] 인식 시 GPS(Fused Location)와 차량 정보(Pleos Vehicle SDK) 수집
- [ ] 발송 결과를 확인하는 표시
- [ ] 접근성 서비스가 꺼졌을 때 관제 서버에 "감지 불가" 보고
- [ ] 평범한 앱처럼 보이는 위장 UI
- [ ] 오인식 방지 조건 보강 (주행/정차 상태 등)
- [ ] 장시간(8~12시간) 상주 검증
