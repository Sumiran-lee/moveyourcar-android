# 차빼주세요 (MoveYourCar)

이중주차한 차 주인에게 전화번호 대신 **QR코드 채팅**으로 연락하는 안드로이드 앱입니다.

> 2021 제9회 K-Hackathon 우수상 수상작

📦 **[APK 다운로드 (Releases)](https://github.com/Sumiran-lee/moveyourcar-android/releases/latest)** · Android 6.0 이상

<p align="center">
  <img src="docs/screenshots/01_intro.png" width="280" alt="앞차는 언제 나가지? 내 차 앞엔 누가 이중주차했지?">
  <img src="docs/screenshots/02_preview.png" width="280" alt="채팅과 홈 화면 미리보기">
</p>

## 왜 만들었나요

이중주차는 양쪽 모두 불편합니다.

- **이중주차한 사람**은 앞차가 언제 나갈지 몰라 계속 신경이 쓰입니다.
- **막힌 사람**은 내려가 보고 나서야 차가 막힌 걸 알게 됩니다.

차빼주세요는 출차 시간을 미리 공유하고, 차에 붙인 QR코드로 전화번호 없이 채팅하게 해서 이 문제를 해결합니다.

## 어떻게 쓰나요

### 먼저 주차한 사람

QR코드를 앞 유리에 붙여두고, 언제 차를 뺄지 등록해 둡니다.

| 연락용 QR 코드 | 출차 시간 등록 |
|:---:|:---:|
| <img src="docs/screenshots/03_myqr.png" width="260"> | <img src="docs/screenshots/04_time.png" width="260"> |
| 전화번호 대신 앞 유리에 QR코드를 붙여요 | 1시간 뒤·3시간 뒤·내일 아침 중에 골라<br>출차 예정 시간을 남겨요 |

### 이중주차한 사람

앞차의 QR을 스캔하면 매칭되고, 앞차가 언제 나가는지 바로 볼 수 있습니다.

| 앞차 QR 스캔 | 앞차 출차 시간 | 빠른 답장 | 출차 완료 알림 |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/05_scan.png" width="200"> | <img src="docs/screenshots/06_home.png" width="200"> | <img src="docs/screenshots/07_reply.png" width="200"> | <img src="docs/screenshots/08_exit.png" width="200"> |
| 스캔 한 번으로<br>앞차와 매칭돼요 | 앱을 열면 앞차 출차 시간이<br>바로 보여요 | "지금 나갈게요", "10분만요"를<br>버튼으로 보내요 | 차를 옮기면 상대에게 알리고<br>매칭을 끝내요 |

## 기술 스택

- Java, Android SDK (minSdk 23 / targetSdk 34)
- Firebase Authentication (이메일 로그인)
- Firebase Realtime Database (회원·주차 정보·매칭·채팅)
- ZXing (QR 생성·스캔)

## 2026 리팩터링

2021년 당시 코드는 최대한 살리고, 다시 보며 발견한 문제를 고쳤습니다.

**보안**
- 회원 비밀번호가 DB에 평문으로 저장되던 문제 수정 (로그인은 Firebase Auth가 담당하므로 저장 자체를 제거하고 기존 데이터 삭제)
- 로그인만 하면 DB 전체를 읽고 쓸 수 있던 보안 규칙을 경로별 규칙으로 교체 ([`database.rules.json`](database.rules.json))
  - 회원 정보·주차 정보는 본인만 수정
  - 매칭은 빈 방에 자기 계정으로만 신청 가능
  - 채팅은 방 주인과 매칭된 상대만 읽고, 상대는 새 메시지 추가만 가능

**디자인**
- 화면을 하나의 디자인 시스템(색상·버튼·입력창 스타일)으로 통일
- 시스템 기본 Toast를 상태(성공·오류·안내)별 아이콘이 있는 커스텀 토스트로 교체 (`TdsToast`)
- 이미지로 통째로 그려져 있던 화면(회원가입 완료 등)을 실제 레이아웃으로 재작성
- 새 앱 아이콘 (adaptive icon)

**구조·버그**
- 패키지명 정리 (`com.example.cseungeun` → `com.moveyourcar.app`)
- 로그인 상태면 시작 화면을 건너뛰고, 시작하기 버튼이 눌리지 않던 문제 수정
- 데이터 변경 때마다 같은 채팅 메시지가 반복 전송될 수 있던 리스너 수정

## 실행하기

1. Firebase 프로젝트에 Android 앱(`com.moveyourcar.app`)을 등록하고 `google-services.json`을 `app/` 폴더에 넣습니다.
2. Realtime Database 규칙은 `firebase deploy --only database`로 배포합니다.
3. Android Studio에서 열어 실행합니다.
