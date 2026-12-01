# 차빼주세요 (MoveYourCar)

이중주차한 차 주인에게 전화번호 대신 **QR코드 채팅**으로 연락하는 안드로이드 앱입니다.

> 2021 제9회 K-Hackathon 우수상 수상작

📦 **[APK 다운로드 (Releases)](https://github.com/Sumiran-lee/moveyourcar-android/releases/latest)** · Android 6.0 이상

## 어떻게 쓰나요

1. 회원가입 후 **내 차 QR코드**를 만들어 앞 유리에 붙여둡니다.
2. 이중주차를 하는 사람은 앞차의 QR을 스캔해 **매칭**하고, 출차 예정 시간을 남깁니다.
3. 두 사람은 앱 안에서 **채팅**으로 "지금 나갈게요", "10분만 기다려주세요" 같은 메시지를 주고받습니다.
4. 출차가 끝나면 매칭을 종료합니다.

개인 전화번호를 차에 노출하지 않아도 연락할 수 있는 것이 핵심입니다.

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
