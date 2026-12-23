# 뮤즈옥션 (Muse Auction)

> **전시관과 스마트폰을 연결한 실시간 예술품 경매 Android 앱**

예술품을 등록하고, 실시간으로 바뀌는 가격을 보며 입찰하는 앱입니다. 전시관에 들어서면 **Beacon**이 알림을 보내고, 낙찰받은 작품은 **NFC** 태그로 현장에서 수령합니다. 작품을 등록할 때는 휴대폰 안에서 실행되는 **온디바이스 AI**가 설명과 시작 가격을 제안합니다.

- **개발 기간**: 2025.11 ~ 2025.12 (약 6주)
- **팀 구성**: 2명 (김민서, 진윤세)
- **과정**: 삼성청년SW·AI아카데미(SSAFY) 14기

---

## 주요 화면

### 1. 상품 목록과 실시간 입찰

<img src="docs/images/auction-bidding.gif" alt="한 휴대폰에서 입찰하면 다른 휴대폰의 상품 목록 가격이 바뀌는 화면" width="560">

휴대폰 두 대로 같은 경매를 보는 장면입니다. 오른쪽 휴대폰에서 입찰에 성공하면, 왼쪽 휴대폰의 상품 목록에서도 새로고침 없이 가격이 바뀝니다.

- **실시간 가격 반영**: 앱이 Firebase Realtime Database의 가격 변화를 계속 지켜보다가, 값이 바뀌면 LiveData를 통해 화면을 바로 갱신합니다.
- **입찰 조건 확인**: 현재가보다 높은 금액인지, 5,000원 단위인지 확인합니다. 본인이 등록한 작품에는 입찰할 수 없습니다.
- **입찰 결과 안내**: 보유 금액 부족이나 경매 종료처럼 입찰할 수 없는 경우에는 이유를 알려줍니다.

관련 코드: [`AuctionBiddingFragment.kt`](app/src/main/java/com/ssafy/ssafyfinalproject/secondActivity/fragment/AuctionBiddingFragment.kt), [`AuctionPriceRepository.kt`](app/src/main/java/com/ssafy/ssafyfinalproject/secondActivity/repository/AuctionPriceRepository.kt)

### 2. 온디바이스 AI 작품 분석

<img src="docs/images/on-device-ai.gif" alt="작품 사진을 고르면 온디바이스 AI가 설명과 시작 가격을 채워 주는 화면" width="280">

경매에 올릴 작품 사진을 고르면 AI가 작품을 분석해 **설명**과 **시작 가격**을 자동으로 채워 줍니다.

- **휴대폰 안에서 분석**: Gemma 3n E4B 모델을 MediaPipe로 휴대폰에서 직접 실행합니다. 분석을 위해 사진을 외부 AI 서버로 보내지 않습니다.
- **결과를 입력란에 연결**: 마지막 줄에 가격만 숫자로 적도록 프롬프트를 만들고, 앱에서 설명과 가격을 나눠 각 입력란에 넣습니다.
- **중복 실행 방지**: 분석 중에 다른 사진을 고르면 안내 문구를 띄워 요청이 겹치지 않게 합니다.
- **작가 이름 자동완성**: 이름의 일부만 입력해도 작가 목록에서 고를 수 있습니다.

관련 코드: [`Helper.kt`](app/src/main/java/com/ssafy/ssafyfinalproject/ai/Helper.kt), [`AuctionRegistrationFragment.kt`](app/src/main/java/com/ssafy/ssafyfinalproject/secondActivity/fragment/AuctionRegistrationFragment.kt)

### 3. GPT 작품 질문 채팅

<img src="docs/images/gpt-chat.gif" alt="AI 탭에서 작품에 대해 GPT에게 질문하는 화면" width="280">

작품이나 작가에 대해 궁금한 점을 GPT에게 물어보는 채팅 화면입니다.

- **서버를 거쳐 요청**: 앱은 질문을 서버로 보내고, 서버에서 받은 답변을 채팅창에 보여줍니다.
- **진행 상태 표시**: 답변을 기다리는 동안 로딩 문구를 보여주고, 실패하면 네트워크를 확인하라고 안내합니다.

관련 코드: [`AiFragment.kt`](app/src/main/java/com/ssafy/ssafyfinalproject/secondActivity/fragment/AiFragment.kt), [`AiChatViewModel.kt`](app/src/main/java/com/ssafy/ssafyfinalproject/secondActivity/viewModel/AiChatViewModel.kt)

---

## 그 밖의 기능

| 기능 | 설명 |
| --- | --- |
| **Beacon 전시관 알림** | 전시관 Beacon이 5m 안에서 감지되면 알림을 띄웁니다. 같은 알림은 1시간 안에 다시 보내지 않습니다. |
| **NFC 수령 확인** | 작품의 NFC 태그를 읽어 수령 대상자가 맞는지 확인한 뒤 수령 처리합니다. |
| **NFC 작품 리뷰** | 전시 작품의 태그를 읽으면 별점과 감상을 남길 수 있습니다. |
| **푸시 알림** | FCM으로 경매 알림을 받고, 알림을 누르면 관련 화면으로 이동합니다. |
| **로그인** | 일반 로그인과 Google, 카카오 로그인을 지원합니다. |

---

## 기술 스택

| 구분 | 기술 |
| --- | --- |
| **Android** | Kotlin, MVVM, ViewModel, LiveData, Coroutines, ViewBinding, Room |
| **통신** | Retrofit2, OkHttp3, JWT 인증 |
| **실시간·알림** | Firebase Realtime Database, Firebase Cloud Messaging |
| **AI** | MediaPipe LLM Inference, Gemma 3n E4B, GPT API |
| **기기 연동** | Beacon(AltBeacon), NFC |
| **서버** | Spring Boot, MySQL (별도 저장소) |

---

## 프로젝트 구조

```text
app/src/main/java/com/ssafy/ssafyfinalproject
├── ai/               # 온디바이스 AI 실행
├── baseCode/         # 공통 Activity, Fragment, 저장소
├── dto/              # 서버 통신 데이터
├── firstActivity/    # 로그인, 회원가입
├── secondActivity/   # 홈, 경매, 마이페이지, AI 채팅, Beacon
└── util/             # 인증, 알림, NFC, 권한
```

---

## 실행 방법

1. Android Studio에서 프로젝트를 엽니다. Android 7.0(API 24) 이상 기기가 필요합니다.
2. 루트 폴더의 `local.properties`에 카카오 앱 키를 추가합니다.

   ```properties
   kakao_native_app_key=발급받은_키
   ```

3. 온디바이스 AI를 사용하려면 `gemma-3n-E4B-it-int4.litertlm` 모델 파일을 앱 내부 저장소(`filesDir`)에 넣습니다.
4. 앱을 실행합니다. 로그인과 경매 기능은 별도 서버가 켜져 있어야 동작합니다.
