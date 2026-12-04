# 자기소개 안드로이드 앱 (SelfIntroApp)

Kotlin과 Jetpack Compose, Material Design 3, 그리고 Room Database를 활용하여 제작한 개인 자기소개 Android 애플리케이션입니다.  
프로필 카드 형태로 이름, 학과, 관심 분야, 나의 꿈을 한눈에 보여 주며, **인사하기 · 나의 꿈 · 칭찬하기** 인터랙션과 로컬 데이터베이스 기반 **프로필 저장/조회/수정/삭제(CRUD)** 기능을 제공합니다.

---

## 1. 프로젝트 소개

- **앱 이름**: 자기소개 (`SelfIntroApp`)
- **패키지 / Application ID**: `com.example` / `com.aistudio.selfintro.hgdwqk`
- **목적**: Jetpack Compose의 선언형 UI와 상태 관리(`StateFlow`), Room 로컬 데이터베이스 연동을 깔끔한 단일 화면 구조로 구현한 학습 및 포트폴리오용 Android 프로젝트입니다.
- **아키텍처**: MVVM + Repository 패턴 (`UI` ↔ `ViewModel` ↔ `Repository` ↔ `DAO / Room Database`)

---

## 2. 개발 환경

| 구분 | 내용 |
| --- | --- |
| **언어** | Kotlin `2.4.21` |
| **UI 프레임워크** | Jetpack Compose (Compose BOM `2024.09.00`), Material 3 |
| **로컬 데이터베이스** | Room `2.7.0` (`room-runtime`, `room-ktx`, `room-compiler`) |
| **어노테이션 프로세서** | KSP (`2.3.5`) |
| **비동기 / 상태 관리** | Kotlin Coroutines `1.10.2`, Flow / StateFlow, Lifecycle ViewModel Compose `2.8.7` |
| **빌드 시스템** | Android Gradle Plugin (AGP) `9.1.1`, Gradle `9.3.1` (Kotlin DSL) |
| **SDK 버전** | `minSdk 24` · `targetSdk 36` · `compileSdk 36.1` |
| **Java 호환성** | Java 11 |

---

## 3. 주요 기능

1. **자기소개 프로필 카드 조회**
   - 상단 `PROFILE CARD` 배지, 원형 프로필 아바타, 이름(`박태웅`), 학과(`컴퓨터공학과`), 관심 분야(`인공지능`, `앱 개발` 칩)를 Material 3 카드 레이아웃으로 표시합니다.
   - 쉼표(`,`)로 구분된 관심 분야 문자열을 자동으로 분리하여 `FlowRow` 칩으로 렌더링합니다.
2. **인사하기**
   - **인사하기** 버튼을 누르면 `AnimatedVisibility` 스프링 애니메이션과 함께 *"반갑습니다! 오늘도 즐거운 코딩 되세요 :)"* 환영 카드가 나타납니다.
3. **나의 꿈 확인**
   - **나의 꿈** 버튼을 누르면 현재 선택된 프로필의 꿈 내용(기본값: *"재밌게 돈 버는것 / 하고 싶은것을 하는것"*)이 부드럽게 펼쳐집니다.
4. **칭찬하기 입력 및 목록 나열**
   - **칭찬하기** 버튼을 누르면 칭찬 입력란(`OutlinedTextField`)이 열리며, 내용을 작성해 등록하면 하단에 번호 순서대로 칭찬 카드가 차곡차곡 추가됩니다.
5. **Room Database 기반 프로필 CRUD 및 영구 저장**
   - **저장(Create)**: 상단 `+` 버튼으로 새 프로필(이름, 학과, 관심 분야, 나의 꿈)을 추가할 수 있습니다.
   - **조회(Read)**: 저장된 프로필이 2개 이상이면 상단 `FilterChip` 목록이 나타나 원하는 프로필을 선택해 조회할 수 있습니다.
   - **수정(Update)**: 연필 아이콘을 눌러 현재 프로필 정보를 수정하고 즉시 반영할 수 있습니다.
   - **삭제(Delete)**: 휴지통 아이콘과 확인 다이얼로그를 통해 프로필을 삭제할 수 있으며, 모든 프로필이 삭제되면 빈 상태 안내 카드와 기본 프로필 복원 버튼을 제공합니다.
   - 기기 내부 SQLite DB에 저장되므로 앱을 종료하고 다시 실행해도 변경된 정보가 유지됩니다.

---

## 4. 데이터베이스 구조

### 데이터 흐름
```text
SelfIntroScreen (Compose UI)
        │  collectAsStateWithLifecycle()
        ▼
SelfIntroViewModel (StateFlow<ProfileUiState>)
        │  suspend CRUD / Flow<List<ProfileEntity>>
        ▼
ProfileRepository
        │
        ▼
ProfileDao (@Dao) ──▶ AppDatabase (@Database / SQLite: "self_intro_database")
```

### 테이블 스키마 (`profiles`)

| 컬럼명 | 타입 | 제약 조건 | 설명 |
| --- | --- | --- | --- |
| `id` | `Int` | `PrimaryKey(autoGenerate = true)` | 프로필 고유 식별자 (자동 증가) |
| `name` | `String` | `NOT NULL` | 이름 |
| `department` | `String` | `NOT NULL` | 학과 |
| `interests` | `String` | `NOT NULL` | 관심 분야 (쉼표 `,`로 구분된 문자열) |
| `dream` | `String` | `NOT NULL` | 나의 꿈 |

### 주요 파일 구성

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # 앱 진입점, DB·Repository·ViewModel 연결
├── data/
│   ├── ProfileEntity.kt             # @Entity: profiles 테이블 정의
│   ├── ProfileDao.kt                # @Dao: Flow 조회 및 suspend 저장·수정·삭제
│   ├── AppDatabase.kt               # @Database: 싱글톤 DB 인스턴스 및 최초 1회 초기 데이터 시드
│   └── ProfileRepository.kt         # DAO 접근을 추상화하는 Repository
└── ui/
    ├── SelfIntroViewModel.kt        # StateFlow 상태 관리 및 CRUD 비즈니스 로직
    ├── SelfIntroScreen.kt           # 메인 자기소개 화면, 빈 상태, 프로필 선택 칩
    ├── ProfileDialogs.kt            # 프로필 추가/수정 폼 다이얼로그 및 삭제 확인 다이얼로그
    └── theme/                       # Indigo & Sky Blue Material 3 테마 (Color, Type, Theme)
```

---

## 5. 실행 방법

### 사전 준비
- **Android Studio** (최신 버전 권장, JDK 11 이상 포함)
- Android SDK Platform 36 및 Android Emulator 또는 디버깅이 활성화된 실기기 (Android 7.0 / API 24 이상)

### 실행 단계
1. 저장소를 클론합니다.
   ```bash
   git clone https://github.com/<your-username>/<your-repo-name>.git
   cd <your-repo-name>
   ```
2. Android Studio에서 프로젝트를 열고 **Gradle Sync**가 완료될 때까지 기다립니다.
3. 상단 실행 대상에서 에뮬레이터 또는 연결된 Android 기기를 선택한 뒤 **Run (`Shift + F10`)**을 누릅니다.
4. 터미널에서 직접 APK를 빌드하려면 아래 명령어를 실행합니다.
   ```bash
   ./gradlew assembleDebug
   ```

---

## 6. 개발 과정

1. **기본 자기소개 UI 구축**
   - Material 3 인디고·스카이 블루 컬러 팔레트와 그라데이션 배경을 적용한 `SelfIntroScreen`을 구성하고, `remember { mutableStateOf(...) }`와 `AnimatedVisibility`를 이용해 **인사하기** 인터랙션을 구현했습니다.
2. **인터랙션 확장 (나의 꿈 · 칭찬하기)**
   - **인사하기** 버튼 아래에 **나의 꿈**(`OutlinedButton`)과 **칭찬하기**(`FilledTonalButton`)를 추가했습니다.
   - **칭찬하기** 클릭 시 `OutlinedTextField` 입력창이 열리고, 등록된 칭찬 문구가 번호가 매겨진 카드 리스트로 누적 표시되도록 확장했습니다.
3. **Room Database 연동 및 계층 분리**
   - KSP와 Room 의존성을 활성화한 뒤, `ProfileEntity` → `ProfileDao` → `AppDatabase` → `ProfileRepository` → `SelfIntroViewModel` 계층으로 데이터 로직을 분리했습니다.
   - 앱 최초 설치 시에만 `AppDatabase`의 `Callback.onCreate()`로 기본 프로필(`박태웅`, `컴퓨터공학과`, `인공지능, 앱 개발`)을 1회 저장하고, 이후 모든 추가·수정·삭제 내역이 앱 재실행 후에도 유지되도록 완성했습니다.

---

## 7. 실행 화면

| 화면 구분 | 주요 구성 요소 |
| --- | --- |
| **메인 자기소개 화면** | 상단 프로필 전환 칩(2개 이상일 때 표시), `PROFILE CARD` 헤더 및 추가(`+`)·수정(✎)·삭제(🗑) 버튼, 원형 아바타, 이름/학과 정보 카드, 관심 분야 칩 |
| **버튼 인터랙션 상태** | **인사하기** 클릭 시 *"반갑습니다!"* 카드 노출 · **나의 꿈** 클릭 시 저장된 꿈 카드 노출 · **칭찬하기** 클릭 시 입력란 및 누적 칭찬 리스트 노출 |
| **프로필 저장 / 수정 다이얼로그** | 이름, 학과, 관심 분야(쉼표 구분), 나의 꿈 입력 필드 및 빈 값 유효성 검사 |
| **삭제 확인 / 빈 상태 화면** | 삭제 전 확인 `AlertDialog` 표시 · 모든 프로필 삭제 시 *"새 자기소개 작성하기"* 및 *"기본 프로필 불러오기"* 안내 화면 제공 |

> 💡 **스크린샷 추가 안내**: 에뮬레이터나 기기에서 실행 화면을 캡처해 `docs/screenshots/` 폴더에 저장한 뒤, 아래와 같이 이미지를 연결해 사용할 수 있습니다.
> ```markdown
> | 메인 화면 | 나의 꿈 & 칭찬하기 | 프로필 추가/수정 |
> | :---: | :---: | :---: |
> | ![메인 화면](docs/screenshots/main.png) | ![인터랙션](docs/screenshots/interaction.png) | ![편집 다이얼로그](docs/screenshots/dialog.png) |
> ```
