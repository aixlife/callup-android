<div align="center">

<img src="docs/images/icon.png" width="128" alt="콜업 아이콘">

# 콜업 (Callup)

**갤럭시에서 통화가 끝나면, 그 통화 녹음을 클로바노트나 플라우드로 바로 넘겨 주는 앱입니다.**<br>
알림에 뜬 [올리기]만 누르면 클로바노트가 받아쓰기를 시작해요.

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![GitHub release](https://img.shields.io/github/v/release/aixlife/callup-android)](https://github.com/aixlife/callup-android/releases)
![Android 13+](https://img.shields.io/badge/Android-13%2B-3DDC84)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF)

[설치 가이드](#설치-가이드) · [쓰는 법](#6-쓰는-법) · [플라우드](#7-플라우드를-쓰는-분) · [안 될 때](#8-안-될-때) · [개발자용 정보](#개발자용-정보) · [개인정보](#통화-녹음과-개인정보) · [English](#english-short)

### [콜업 설치 파일 받기 (callup.apk)](https://github.com/aixlife/callup-android/releases/latest/download/callup.apk)

[최신 버전 릴리스 페이지](https://github.com/aixlife/callup-android/releases/latest)

<img src="docs/images/notification.png" width="480" alt="통화가 끝나면 뜨는 알림의 올리기 버튼">

<p>
<img src="docs/images/first-run.png" width="220" alt="콜업 첫 실행 화면">
<img src="docs/guide/use-2.png" width="220" alt="클로바노트 받아쓰기 완료와 AI 요약하기">
</p>

<sub>통화 끝 알림의 [올리기] → 받아쓰기 완료. 실제 앱 화면입니다.</sub>

</div>

## 이런 분께 맞습니다

| 이런 분 | 콜업이 하는 일 |
|---|---|
| **통화 녹음을 받아쓰기 앱으로 옮기는 분** | 통화 끝날 때마다 녹음 파일 찾아서 옮기는 일을 대신합니다 |
| **특정 고객 통화를 자동으로 올리고 싶은 분** | 연락처 이름에 정해 둔 키워드가 들어간 통화는 끝나면 바로 올립니다 |
| **녹음이 밖으로 나가는 게 걱정인 분** | 콜업은 인터넷 권한이 없는 앱이라 녹음이 콜업을 거쳐 밖으로 나가지 않습니다 |

## 설치 가이드

갤럭시 폰에서 위 [설치 파일 링크](https://github.com/aixlife/callup-android/releases/latest/download/callup.apk)를 누르면 바로 받아져요. 설치부터 첫 통화까지 아래 순서대로 따라 하시면 됩니다.

1. [시작 전에 준비할 것](#1-시작-전에-준비할-것)
2. [통화 자동 녹음 켜기](#2-통화-자동-녹음-켜기)
3. [콜업 설치하기](#3-콜업-설치하기)
4. [처음 설정 4단계](#4-처음-설정-4단계)
5. [자동으로 올릴 통화 정하기](#5-자동으로-올릴-통화-정하기)
6. [쓰는 법](#6-쓰는-법)
7. [플라우드를 쓰는 분](#7-플라우드를-쓰는-분)
8. [안 될 때](#8-안-될-때)

### 1. 시작 전에 준비할 것

| 필요한 것 | 내용 |
|---|---|
| 폰 | 갤럭시, 안드로이드 13 이상 |
| 받아쓰기 앱 | [클로바노트](https://play.google.com/store/apps/details?id=com.naver.clova.minute) 앱을 깔고 네이버 아이디로 로그인. 플라우드를 쓰면 [플라우드](https://play.google.com/store/apps/details?id=ai.plaud.android.plaud) 앱 로그인 |
| 통화 녹음 | 삼성 전화 앱의 "통화 자동 녹음" 켜기 (바로 아래 2번) |

- 아이폰은 다른 앱이 통화 녹음을 읽을 수 없어서 쓸 수 없어요.
- 플라우드 기기가 없어도 됩니다. 클로바노트만 있으면 돼요.

### 2. 통화 자동 녹음 켜기

콜업은 폰이 녹음해 둔 통화 파일을 찾아서 넘기는 앱이라, 통화 자동 녹음이 켜져 있어야 해요. 이미 켜져 있으면 3번으로 넘어가세요.

전화 앱을 열고 키패드 화면 오른쪽 위 점 3개를 누르고, 설정으로 들어갑니다.

<p>
<img src="docs/guide/rec-1.png" width="280" alt="전화 앱 키패드 화면 오른쪽 위 점 3개">
<img src="docs/guide/rec-2.png" width="280" alt="메뉴에서 설정">
</p>

통화 녹음을 누르고, 통화 자동 녹음을 "사용 중"으로 켠 뒤 "모든 통화"를 고릅니다.

<p>
<img src="docs/guide/rec-3.png" width="280" alt="통화 설정에서 통화 녹음">
<img src="docs/guide/rec-4.png" width="280" alt="통화 자동 녹음 사용 중, 모든 통화">
</p>

### 3. 콜업 설치하기

플레이 스토어에 올린 앱이 아니라서 경고 창이 몇 번 떠요. 콜업은 인터넷 권한이 없는 앱이라 녹음이 콜업을 거쳐 밖으로 나가지 않습니다. 순서대로 누르시면 됩니다.

맨 위 [콜업 설치 파일 받기](https://github.com/aixlife/callup-android/releases/latest/download/callup.apk) 링크를 크롬에서 누르면 "유해한 파일일 수도 있음" 창이 떠요. [무시하고 다운로드]를 누릅니다.

<img src="docs/guide/inst-1.png" width="420" alt="유해한 파일일 수도 있음, 무시하고 다운로드">

다 받아지면 크롬 오른쪽 위 점 3개를 누르고 [다운로드]로 들어가서 callup.apk를 누릅니다.

<p>
<img src="docs/guide/inst-2.png" width="280" alt="크롬 메뉴의 다운로드">
<img src="docs/guide/inst-3.png" width="280" alt="다운로드 목록의 callup.apk">
</p>

앱을 고르는 창이 뜨면 "패키지 설치 프로그램"을 고르고 [이번만]을 누르세요. 이 창은 안 뜨는 폰이 더 많아요.

<img src="docs/guide/inst-4.png" width="420" alt="연결 앱 창에서 패키지 설치 프로그램, 이번만">

"권한 필요" 창이 뜨면 [설정]을 누르고, "권한 허용"을 켭니다. 켜면 설치 창으로 바로 돌아와요.

<p>
<img src="docs/guide/inst-5.png" width="280" alt="권한 필요 창의 설정">
<img src="docs/guide/inst-6.png" width="280" alt="출처를 알 수 없는 앱 설치, 권한 허용 켜기">
</p>

[설치]를 누릅니다. 위 캡처는 이미 깔린 폰이라 [업데이트]로 보이고, 처음 까는 폰에서는 같은 자리에 [설치]가 떠요.

<img src="docs/guide/inst-7.png" width="420" alt="설치 확인 창">

"앱 설치가 권장되지 않음" 창에서 [무시하고 설치]를 누릅니다. 이어서 플레이 프로텍트 창이 뜨면 [앱 검사]를 누르고, "안전한 앱으로 판단됨"이 나오면 [설치]를 누릅니다.

<p>
<img src="docs/guide/inst-8.png" width="420" alt="앱 설치가 권장되지 않음, 무시하고 설치">
</p>

<p>
<img src="docs/guide/inst-9.png" width="280" alt="플레이 프로텍트 앱 검사">
<img src="docs/guide/inst-10.png" width="280" alt="안전한 앱으로 판단됨, 설치">
</p>

설치가 끝나면 [열기]를 누릅니다.

<img src="docs/guide/inst-11.png" width="420" alt="설치 완료, 열기">

### 4. 처음 설정 4단계

콜업을 처음 열면 맨 위에 "처음 설정" 카드가 보여요. 4단계를 다 끝내면 카드가 사라집니다.

먼저 통화를 보낼 곳을 클로바노트로 바꿉니다. "보낼 곳" 옆 [바꾸기]를 누르고 [클로바노트]를 고르세요. 플라우드를 쓰면 [플라우드], 둘 다 쓰면 [둘 다]를 고르면 됩니다.

<p>
<img src="docs/guide/app-1.png" width="280" alt="보낼 곳 바꾸기">
<img src="docs/guide/app-2.png" width="280" alt="통화를 보낼 곳에서 클로바노트">
</p>

1단계는 클로바노트 앱이 깔려 있으면 저절로 체크돼요. 2단계 [설정]을 누르면 허용 창이 2번 뜹니다. 둘 다 [허용]을 누르세요.

<p>
<img src="docs/guide/app-3.png" width="280" alt="처음 설정 1단계 체크, 2단계 설정">
<img src="docs/guide/app-4.png" width="280" alt="알림 허용">
<img src="docs/guide/app-5.png" width="280" alt="음악과 오디오 허용">
</p>

3단계 [설정]을 누르면 앱 목록이 나와요. 아래로 내려서 콜업 스위치를 켜고 뒤로 돌아옵니다. 화면을 안 보고 있을 때도 클로바노트로 넘기려면 필요해요.

<p>
<img src="docs/guide/app-6.png" width="280" alt="3단계 다른 앱 위에 표시 허용 설정">
<img src="docs/guide/app-7.png" width="280" alt="앱 목록에서 콜업 스위치 켜기">
</p>

4단계 [설정]을 누르고, 뜨는 창에서 [확인]을 누릅니다. 이걸 안 하면 폰을 한참 안 쓰다가 통화했을 때 콜업을 열어야 알림이 떠요.

<img src="docs/guide/app-8.png" width="280" alt="4단계 배터리 사용 제한 없음, 확인">

### 5. 자동으로 올릴 통화 정하기

"자동 업로드 키워드"에 연락처 이름에 들어간 말을 적고 [저장]을 누르세요. 그 말이 들어간 연락처와 1분 넘게 통화하면, 안 눌러도 끝나자마자 클로바노트로 올라가고 "올렸어요" 알림이 떠요.

<img src="docs/guide/key-1.png" width="420" alt="자동 업로드 키워드에 고객 적고 저장">

- 예: 고객 연락처를 "홍길동 고객"처럼 저장해 두고 키워드에 "고객"을 적으면, 고객 통화만 알아서 올라갑니다.
- 여러 개는 쉼표로 적어요. 예: 고객, 상담
- 비워 두면 자동으로 올리지 않고, 통화가 끝날 때마다 [올리기] 알림만 떠요.

### 6. 쓰는 법

통화가 끝나면 알림이 떠요. [올리기]를 누르면 클로바노트가 열리고 바로 받아쓰기를 시작합니다.

<img src="docs/guide/use-1.png" width="420" alt="통화가 끝나면 뜨는 알림의 올리기">

몇 초 기다리면 받아쓰기가 끝나요. 요약은 클로바노트에서 [AI 요약하기]를 직접 눌러야 생깁니다.

<img src="docs/guide/use-2.png" width="280" alt="클로바노트 받아쓰기 완료와 AI 요약하기">

알림을 놓쳤으면 콜업을 열어 "안 올린 통화"에서 올릴 통화를 눌러 고르고 아래 버튼을 누르세요. 여러 개를 한꺼번에 올릴 수 있어요.

<img src="docs/guide/use-3.png" width="280" alt="안 올린 통화에서 골라 클로바노트로 올리기">

- 클로바노트는 한 번에 1개씩 받아서, 여러 개를 고르면 4초 간격으로 차례로 넘어가요.
- 올린 통화는 목록에 "올림"으로 표시돼요. 표시를 바꾸고 싶으면 그 통화를 길게 누르세요.

### 7. 플라우드를 쓰는 분

4번에서 보낼 곳을 [플라우드]로 고르면 나머지는 똑같아요. [올리기]를 누르면 플라우드 앱이 열리고, 통화가 "가져오기"에 들어갑니다.

<img src="docs/guide/use-plaud.png" width="420" alt="플라우드 가져오기에 도착한 통화">

- 플라우드에서 폴더로 옮기는 건 플라우드 앱에서 직접 해야 해요. 밖에서 폴더를 정해 넣는 기능을 플라우드가 열어 두지 않았어요.
- 클로바노트와 플라우드에 같이 올리려면 보낼 곳을 [둘 다]로 고르세요.

### 8. 안 될 때

| 이럴 때 | 이렇게 |
|---|---|
| 통화가 끝나도 알림이 안 떠요 | 콜업을 열어 "처음 설정" 카드가 남아 있는지 보세요. 남은 단계를 끝내면 됩니다. 전화 앱의 통화 자동 녹음도 켜져 있어야 해요 |
| 콜업을 열어야 알림이 떠요 | 처음 설정 4단계(배터리 사용 제한 없음)를 하지 않은 경우예요 |
| 키워드 통화가 자동으로 안 올라가요 | 1분 넘는 통화만 자동으로 올라가요. 화면이 잠겨 있으면 잠금을 풀었을 때 올라가요 |
| 설치가 막혀요 | 설정 > 보안 및 개인정보 보호 > 자동 차단이 켜져 있으면 잠깐 끄고 설치한 뒤 다시 켜세요 |
| 새 버전으로 바꾸고 싶어요 | 맨 위 설치 파일 받기 링크로 다시 받아서 설치하면 돼요. 키워드와 설정은 그대로 남아요 |

통화 녹음에는 상대방 목소리가 들어 있어요. 업무 통화를 받아쓰기 앱에 올릴 때는 상대에게 미리 알리는 것을 권합니다.

---

## 개발자용 정보

### 할 수 있는 것

- 통화가 끝나면 알림에 [올리기] 버튼이 뜹니다. 누른 통화만 올라갑니다.
- 연락처 이름에 정해 둔 말(예: 고객)이 들어간 1분 넘는 통화는 누르지 않아도 알아서 올라가고, "올렸어요" 알림이 옵니다.
- 놓친 통화는 앱 목록에서 골라서 한꺼번에 올릴 수 있습니다.
- 보낼 곳은 플라우드, 클로바노트, 둘 다 중에서 고릅니다.
- 다른 앱에서 [공유 → 콜업]으로 보낸 음성 파일도 같은 곳으로 넘깁니다.
- T전화·에이닷 전화의 녹음 폴더(`TPhoneCallRecords`)도 찾도록 만들었지만, 실제 T전화 녹음으로는 시험하지 못했습니다.
- 구글 전화 앱처럼 녹음을 앱 안에만 두는 폰은 자동 감지가 안 되고, 그 앱에서 [공유 → 콜업]을 눌러야 합니다.

### 어떻게 동작하나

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
| 배터리 최적화 예외 요청 (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) | 오래 안 쓰면 폰이 앱을 대기 버킷 RARE로 내리고, 새 녹음 감지 작업이 할당량에 막혀 앱을 열 때까지 미뤄진다. 예외 앱은 할당량을 받지 않는다 |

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


### 알려진 한계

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

Callup is an Android app for Samsung Galaxy phones. When a call ends, it offers to send the call recording to Plaud or CLOVA Note (or both) through Android's standard share intent. Calls whose contact name contains a keyword you set are sent automatically. The app has no internet permission and uses no unofficial APIs. Prebuilt APK: see Releases. Build with `./gradlew assembleDebug` (JDK 17). MIT licensed. Not affiliated with Plaud, NAVER, Samsung or SK Telecom.
