# 콜업 (Callup)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Android 13+](https://img.shields.io/badge/Android-13%2B-3DDC84)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF)

<img src="docs/images/icon.png" width="96" alt="콜업 아이콘">

갤럭시에서 통화가 끝나면 그 통화 녹음을 플라우드(Plaud)나 클로바노트로 넘겨 주는 안드로이드 앱입니다.

통화 녹음을 받아쓰기 앱에 하나씩 옮기는 게 귀찮아서 만들었습니다. 녹음 파일을 찾아서 공유하는 일을 콜업이 대신합니다.

<img src="docs/images/first-run.png" width="300" alt="처음 설정 화면">

<img src="docs/images/notification.png" width="560" alt="통화가 끝나면 뜨는 알림, 접힌 상태에서도 올리기 버튼이 보인다">

## 할 수 있는 것

- 통화가 끝나면 알림에 [올리기] 버튼이 뜹니다. 누른 통화만 올라갑니다.
- 연락처 이름에 정해 둔 말(예: 고객)이 들어간 1분 넘는 통화는 누르지 않아도 알아서 올라가고, "올렸어요" 알림이 옵니다.
- 놓친 통화는 앱 목록에서 골라서 한꺼번에 올릴 수 있습니다.
- 보낼 곳은 플라우드, 클로바노트, 둘 다 중에서 고릅니다.
- 다른 앱에서 [공유 → 콜업]으로 보낸 음성 파일도 같은 곳으로 넘깁니다.

## 이런 분이 쓸 수 있어요

| 필요한 것 | 내용 |
|---|---|
| 폰 | 갤럭시, 안드로이드 13 이상 |
| 통화 녹음 | 삼성 전화 앱의 "통화 자동 녹음" 켜기 |
| 받을 앱 | 플라우드 또는 클로바노트 앱 설치·로그인 |

- T전화·에이닷 전화의 녹음 폴더(`TPhoneCallRecords`)도 찾도록 만들었지만, 실제 T전화 녹음으로는 시험하지 못했습니다.
- 아이폰은 통화 녹음을 다른 앱이 읽을 수 없어서 이 방식으로는 안 됩니다.
- 구글 전화 앱처럼 녹음을 앱 안에만 두는 폰은 자동 감지가 안 되고, 그 앱에서 [공유 → 콜업]을 눌러야 합니다.

## 어떻게 동작하나

- 폰의 미디어 목록에서 통화 녹음 폴더(`Recordings/Call/`)에 새 파일이 생기는 걸 감지합니다. 상주 서비스 없이 안드로이드 JobScheduler 로 깨어납니다.
- 녹음을 받을 앱에 넘길 때는 안드로이드 기본 공유 기능(Intent)만 씁니다. 플라우드·클로바노트의 비공식 API나 별도 서버를 쓰지 않습니다.
- 콜업에는 인터넷 권한이 없습니다. 녹음은 폰 안에서 받을 앱으로만 넘어가고, 업로드는 그 앱이 합니다.
- 원본 녹음 파일은 읽기만 하고 바꾸거나 지우지 않습니다.

쓰는 권한

| 권한 | 왜 필요한가 |
|---|---|
| 오디오 읽기 (`READ_MEDIA_AUDIO`) | 통화 녹음 파일을 찾기 |
| 알림 (`POST_NOTIFICATIONS`) | 통화 끝 [올리기] 알림 |
| 다른 앱 위에 표시 (`SYSTEM_ALERT_WINDOW`) | 화면을 안 보고 있을 때 받는 앱을 열기(키워드 자동 업로드, 여러 개 차례로 보내기) |
| 부팅 완료 받기 (`RECEIVE_BOOT_COMPLETED`) | 폰을 다시 켠 뒤 감지를 다시 걸기 |

## 설치

### 직접 빌드하기

JDK 17과 안드로이드 SDK(compileSdk 36)가 필요합니다. 안드로이드 스튜디오로 열면 SDK 위치가 자동으로 잡힙니다. 터미널에서 빌드할 때는 `ANDROID_HOME` 에 SDK 위치를 넣거나, `local.properties` 파일에 `sdk.dir=<SDK 위치>` 를 적어 주세요.

```bash
git clone https://github.com/aixlife/callup-android.git
cd callup-android
export ANDROID_HOME=<SDK 위치>   # 예: ~/Library/Android/sdk
./gradlew assembleDebug
adb install -r --user 0 app/build/outputs/apk/debug/app-debug.apk
```

- 개발용 빌드는 "콜업 (개발)"이라는 이름으로, 정식 앱과 따로 깔립니다.
- 갤럭시에서 `--user 0` 없이 설치하면 듀얼 메신저 공간에도 같이 깔릴 수 있습니다.
- 서명된 release 를 만들려면 환경변수 `CALLUP_KEYSTORE`, `CALLUP_KEYSTORE_PASSWORD`, `CALLUP_KEY_ALIAS` 를 주고 `./gradlew assembleRelease` 를 실행합니다. 키 파일은 저장소에 넣지 마세요.

### 처음 설정

1. 콜업을 열고 "보낼 곳"에서 플라우드, 클로바노트, 둘 다 중 하나를 고릅니다.
2. 맨 위 "처음 설정" 카드를 위에서부터 누릅니다. 받을 앱 설치·로그인, 녹음 읽기·알림 허용, 다른 앱 위에 표시 허용 순서입니다.
3. 자동으로 올릴 통화가 있으면 "자동 업로드 키워드"에 연락처 이름에 들어간 말을 적습니다. 비워 두면 알림만 뜹니다.
4. 짧게 통화해 보고 알림의 [올리기]를 눌러, 받을 앱 목록에 그 통화가 보이면 끝입니다.

## 알려진 한계

- 받는 앱이 파일을 실제로 받았는지는 콜업이 알 수 없습니다. 받는 앱 화면을 열면 "올림"으로 표시합니다.
- 키워드 자동 업로드는 1분 넘는 통화만 대상입니다. 연결만 되고 끊긴 통화가 올라가지 않게 하려는 기준입니다.
- 클로바노트는 한 번에 1개씩만 받아서, 여러 개는 4초 간격으로 차례로 넘깁니다. 요약은 클로바노트에서 직접 눌러야 생깁니다.
- 플라우드로 넘길 때는 플라우드 화면을 새로 엽니다. 플라우드가 뒤에 켜져 있으면 넘긴 파일을 무시하는 동작이 있어서입니다.
- 화면이 잠겨 있으면 키워드 통화는 잠금이 풀린 뒤에 올라갑니다.

## 통화 녹음과 개인정보

통화 녹음에는 상대방의 목소리와 개인정보가 들어 있습니다. 녹음을 외부 서비스(플라우드·클로바노트)에 올리는 것이 상대방 동의나 관련 법에 맞는지는 쓰는 사람이 확인해야 합니다. 업무 통화라면 상대에게 미리 알리는 것을 권합니다.

이슈나 PR에 실제 통화 녹음, 연락처, 받아쓰기 내용을 올리지 마세요.

## 상표

플라우드(Plaud), 클로바노트(CLOVA Note, NAVER), 삼성·갤럭시(Samsung, Galaxy), T전화·에이닷(SK텔레콤)은 각 회사의 상표입니다. 콜업은 이 회사들과 관계가 없는 개인 프로젝트이고, 각 앱이 제공하는 안드로이드 공유 기능만 사용합니다.

## 기여

버그 제보와 PR 환영합니다. [CONTRIBUTING.md](CONTRIBUTING.md)를 먼저 봐 주세요. 보안 문제는 [SECURITY.md](SECURITY.md)의 방법으로 알려 주세요.

## 라이선스

[MIT](LICENSE). 상표·제3자 고지는 [NOTICE](NOTICE)에 있습니다. 소프트웨어는 있는 그대로 제공되며, 사용으로 생긴 문제에 대해 만든 사람은 책임지지 않습니다.

---

## English (short)

Callup is an Android app for Samsung Galaxy phones. When a call ends, it offers to send the call recording to Plaud or CLOVA Note (or both) through Android's standard share intent. Calls whose contact name contains a keyword you set are sent automatically. The app has no internet permission and uses no unofficial APIs. Build with `./gradlew assembleDebug` (JDK 17). MIT licensed. Not affiliated with Plaud, NAVER, Samsung or SK Telecom.
