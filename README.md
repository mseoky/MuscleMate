# MuscleMate - Android Health Care App

> **Note:** 본 프로젝트는 부산대학교 **소프트웨어설계및실험 (COMPUTER SOFTWARE DESIGN & LAB)** 과목의 텀프로젝트로 제작되었습니다.

## 📺 시현 영상 (Demo Video)
[![MuscleMate Demo](https://img.youtube.com/vi/AWGQ1JCi8uw/0.jpg)](https://youtu.be/AWGQ1JCi8uw)

## 🖼 UI/UX 흐름
<p align="center">
  <img src="./MuscleMate_UIUX.png" alt="MuscleMate UI/UX Flow" width="820" />
</p>

## 📌 개요 (Overview)
- **앱 이름:** MucleMate (프로젝트 설정상 앱 라벨: `MuscleMate`)
- **프로젝트 성격:** 헬스 케어(Android) 앱
- **개발 기간:** 2025.06 (약 1주)
- **개발 환경:** Android Studio + Kotlin
- **과목:** 소프트웨어설계및실험 (COMPUTER SOFTWARE DESIGN & LAB)
- **주요 목표:** 운동 기록/조회, 시각화, 위치 기반 헬스장 탐색, 사용자 정보 관리를 모바일에서 통합 제공

## 🛠 기술 스택 (Tech Stack)
- **Language:** Kotlin 1.8.20
- **IDE:** Android Studio (AGP 8.0.2 기반, Flamingo 2022.2.1 계열 이상 권장)
- **Build:** Android Gradle Plugin 8.0.2, Gradle Wrapper 8.11.1 (저장소 설정 기준)
- **JDK:** jbr-21 (`.idea/misc.xml` 기준)
- **Android SDK:** compileSdk 33 / targetSdk 33 / minSdk 21
- **UI:** Android View System(XML), ViewBinding, Material Components, ConstraintLayout
- **Jetpack/AndroidX:** RecyclerView, Fragment-KTX, ViewPager2
- **Data:** SQLite (`SQLiteOpenHelper`), SharedPreferences
- **Chart:** MPAndroidChart 3.0.3
- **Map/Location:** Google Maps API, 위치 권한 기반 탐색

## 🔑 핵심 기능 (Key Features)
- **회원가입/로그인/로그아웃:** SharedPreferences 기반 로컬 인증
- **자동 라우팅:** 앱 시작 시 로그인 상태에 따라 로그인/홈 화면 자동 분기
- **날짜별 운동 루틴 기록:** 부위/종목, 세트, 무게, 횟수, 1RM(추정값) 저장
- **운동 세션 기록 UI:** Warm-up/Working set를 동적으로 추가/삭제
- **최근 루틴 불러오기 및 루틴 비교:** 종목별 최신 기록 조회 및 이전 기록 대비 변화 확인
- **종목별 변화 및 체성분 변화 시각화:** Weight/Reps/1RM 중심 차트 기반 트렌드 확인
- **헬스장 위치 기반 탐색 및 기구 확인:** Google Maps API 기반 위치 정보 활용
- **프로필 저장:** 닉네임/나이/성별/프로필 사진(문서 URI 영구 권한) 저장

## 🏗 프로젝트 구조 (Structure)
```text
app/src/main
├── AndroidManifest.xml
├── java/                              # 앱 Kotlin 소스 루트
│   └── com/
│       └── example/
│           └── musclemate/            # Activity, DB, Adapter 등 핵심 앱 로직
│               ├── HomeActivity.kt
│               ├── LoginActivity.kt
│               ├── MainActivity.kt
│               ├── MyInfoActivity.kt
│               ├── RegisterActivity.kt
│               ├── SelectExercisesActivity.kt
│               ├── WorkoutAdapter.kt
│               ├── WorkoutDbHelper.kt
│               ├── WorkoutRecordActivity.kt
│               ├── WorkoutSessionActivity.kt
│               └── pref/              # 로컬 사용자 상태/프로필 저장(SharedPreferences)
│                   ├── Prefs.kt
│                   └── UserPrefs.kt
└── res/                               # UI 리소스(XML, 색상, 문자열, 아이콘 등)
    ├── drawable/                      # 일반 drawable 리소스(아이콘/shape)
    │   ├── circle_background.xml
    │   ├── circle_mask.xml
    │   ├── ic_baseline_account_circle_24.xml
    │   ├── ic_launcher_background.xml
    │   └── outline_gray_rounded.xml
    ├── drawable-v24/                  # API 24+ drawable 리소스
    │   └── ic_launcher_foreground.xml
    ├── layout/                        # 화면/컴포넌트 레이아웃 XML
    │   ├── activity_chart.xml
    │   ├── activity_home.xml
    │   ├── activity_login.xml
    │   ├── activity_main.xml
    │   ├── activity_my_info.xml
    │   ├── activity_register.xml
    │   ├── activity_select_exercises.xml
    │   ├── activity_workout_record.xml
    │   ├── activity_workout_session.xml
    │   ├── dialog_input_record.xml
    │   ├── fragment_onerm_chart.xml
    │   ├── fragment_reps_chart.xml
    │   ├── fragment_weight_chart.xml
    │   ├── item_exercise_selection.xml
    │   ├── item_workout.xml
    │   ├── view_exercise_session.xml
    │   └── view_set_input.xml
    ├── menu/                          # 옵션 메뉴 리소스
    │   └── menu_workout.xml
    ├── mipmap-anydpi-v26/             # adaptive launcher icon
    │   ├── ic_launcher.xml
    │   └── ic_launcher_round.xml
    ├── mipmap-hdpi/
    │   ├── ic_launcher.webp
    │   └── ic_launcher_round.webp
    ├── mipmap-mdpi/
    │   ├── ic_launcher.webp
    │   └── ic_launcher_round.webp
    ├── mipmap-xhdpi/
    │   ├── ic_launcher.webp
    │   └── ic_launcher_round.webp
    ├── mipmap-xxhdpi/
    │   ├── ic_launcher.webp
    │   └── ic_launcher_round.webp
    ├── mipmap-xxxhdpi/
    │   ├── ic_launcher.webp
    │   └── ic_launcher_round.webp
    ├── values/                        # 문자열/색상/테마/배열 등 기본 값
    │   ├── arrays.xml
    │   ├── colors.xml
    │   ├── strings.xml
    │   └── themes.xml
    ├── values-night/                  # 다크 모드 테마 값
    │   └── themes.xml
    └── xml/                           # 백업/데이터 추출 규칙
        ├── backup_rules.xml
        └── data_extraction_rules.xml
```

## 🚀 실행 방법 (How to Run)
### 1. 사전 준비
- **Git** 설치
- **Android Studio** 설치
  - 프로젝트 설정 기준 AGP는 `8.0.2`입니다.
  - 따라서 **Android Studio Flamingo (2022.2.1) 이상** 사용을 권장합니다.
- **Android SDK 33** 설치 (SDK Manager)
- **에뮬레이터 또는 실제 Android 디바이스** 준비

### 2. 프로젝트 클론
```bash
git clone https://github.com/mseoky/MuscleMate.git
cd MuscleMate
```

### 3. Android Studio에서 프로젝트 열기
1. Android Studio 실행
2. `Open` 선택 후 `MuscleMate` 폴더 지정
3. Gradle Sync 완료까지 대기

### 4. SDK/JDK 확인
1. `File > Settings > Build, Execution, Deployment > Build Tools > Gradle`
2. Gradle JDK가 `jbr-21` 또는 호환 JDK로 설정되어 있는지 확인
3. `File > Settings > Android SDK`에서 API Level 33 설치 확인

### 5. 실행 디바이스 설정
1. `Device Manager`에서 에뮬레이터 생성 또는 USB 디바이스 연결
2. 상단 실행 타겟에서 디바이스 선택

### 6. 앱 실행
1. 상단 Run Configuration이 `app`인지 확인
2. Android Studio 상단의 **Run(▶) 버튼 클릭**
3. 앱 실행 후 로그인/회원가입 기능부터 순서대로 테스트

## 🧩 현재 한계 및 개선 계획
- **UI/디자인 완성도:** 개발 기간이 1주로 짧아 시각적 완성도와 디테일이 아쉬움
- **차트 모듈 연동 보완:** 레이아웃/의존성은 준비되어 있으나 일부 화면 전환 및 클래스 구성 정리가 필요
- **지도/탐색 기능 고도화:** 헬스장/기구 정보 데이터 정확도 및 필터링 UX 개선 필요
- **데이터 계층 고도화:** 향후 Room, 암호화 저장소, 클린 아키텍처 적용 검토
- **품질 강화:** 단위 테스트/계측 테스트 추가 및 예외 처리 정교화

## 📚 회고
짧은 기간 내에 로그인, 운동 기록, 사용자 프로필 관리, 차트 기반 시각화, 지도 기반 탐색 흐름까지 구현하며 Android 앱의 전체 흐름(화면 전환, 로컬 저장, UI 바인딩, 위치 기반 기능)을 통합적으로 경험한 프로젝트입니다.
