# 차빼주세요 (MoveYourCar)

이중주차한 차 주인에게 전화번호 대신 **QR코드 채팅**으로 연락하는 안드로이드 앱입니다.

> 2021 제9회 K-Hackathon 우수상 수상작

📦 **[APK 다운로드 (Releases)](https://github.com/Sumiran-lee/moveyourcar-android/releases/latest)** · Android 6.0 이상

<p align="center">
  <img src="docs/screenshots/row1.png" width="100%">
  <img src="docs/screenshots/row2.png" width="100%">
</p>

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

## 실행하기

1. Firebase 프로젝트에 Android 앱(`com.moveyourcar.app`)을 등록하고 `google-services.json`을 `app/` 폴더에 넣습니다.
2. Realtime Database 규칙은 `firebase deploy --only database`로 배포합니다.
3. Android Studio에서 열어 실행합니다.
