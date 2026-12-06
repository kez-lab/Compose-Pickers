# API 안정성 정책

> 상태: `0.9.0` 기준. `1.0.0` 이전까지 이 문서가 실제 약속을 정의한다.
> 관련 문서: [wheel-picker-engine-direction.md](wheel-picker-engine-direction.md), [../RELEASING.md](../RELEASING.md)

## 현재 단계: 0.x

`0.x`에서는 **source compatibility보다 최종 API 형태를 우선한다.** 메인테이너가 명시적으로 승인한
breaking change는 minor 버전에서 발생할 수 있다. 대신 다음을 항상 함께 제공한다.

- `CHANGELOG.md`의 `Changed (Breaking)` 항목
- `docs/migration/` 아래의 마이그레이션 문서
- 갱신·리뷰된 `pickers/api/` ABI dump
- README, README_KO, KDoc의 동시 갱신

## 무엇이 공개 API인가

공개 API는 `pickers/api/`의 ABI dump에 기록된 것이 전부다. dump에 없는 것은 지원 대상이 아니다.

- `pickers/api/pickers.klib.api` — 공통 및 Kotlin/Native·Wasm 타겟
- `pickers/api/android/pickers.api` — Android
- `pickers/api/desktop/pickers.api` — Desktop(JVM)

이 dump는 릴리스 게이트 데이터로 커밋된다. 공개 API를 바꾸는 PR은 `:pickers:updateKotlinAbi`로
dump를 갱신하고, 리뷰어는 의도한 picker/state API 변경과 컴파일러가 만들어내는 부수적 diff를
분리해서 본다.

`:pickers`는 Kotlin explicit API mode를 사용한다. 새 선언이 visibility를 생략해서 실수로 공개
API가 되는 일은 컴파일 단계에서 막힌다.

명시적으로 공개 API가 **아닌** 것:

- `internal` 선언. 예: composite picker가 사용하는 settled-only `Picker`.
- `@Preview` composable. 도구용 private 코드이며 ABI dump에 나타나면 안 된다.
- `:sample`, `:benchmark`, `:screenshot-tests` 모듈의 모든 코드. `QuantityUnitPicker`와
  combined `DateTimePicker`는 저장소 계약 증거일 뿐 배포 API가 아니다.
- 전이 의존성이 제공하는 타입. `compose-material3`는 기본값 계산에만 쓰이며 공개 시그니처에
  등장하지 않는다.

## 1.0.0에서 약속할 것

`1.0.0`부터는 다음을 지킨다.

- **Binary compatibility**: `1.x` 안에서 ABI dump의 항목을 제거하거나 시그니처를 바꾸지 않는다.
- **Source compatibility**: 위와 동일한 범위에서 유지한다.
- **제거 절차**: 공개 API 제거는 최소 한 개의 minor 버전 동안 `@Deprecated(WARNING)`를 거쳐
  `ERROR`로 올린 뒤 다음 major에서만 삭제한다.
- **실험 API**: 확정되지 않은 새 API는 `@ExperimentalPickersApi` (`RequiresOptIn.Level.WARNING`)
  opt-in 어노테이션 뒤에 두고, 그 API에는 위 호환성 약속을 적용하지 않는다. 실험 API도 리뷰 가시성을
  위해 ABI dump에는 기록되지만, `1.x`의 patch/minor 릴리스에서도 변경되거나 제거될 수 있다.

`1.0.0` 이전에 충족해야 하는 조건은
[wheel-picker-engine-direction.md](wheel-picker-engine-direction.md)의 Phase 4에 있다. 특히 외부
개발자 first-use 기록과 외부 pilot 기록은 API를 동결하기 전에 필요하다. 저장소 내부의 테스트,
샘플, AI 리뷰는 품질 증거이지 외부 수요 증거가 아니다.

## 버전 규칙

`MAJOR.MINOR.PATCH` (Semantic Versioning). `VERSION_NAME`은 `gradle.properties`에 있고, 릴리스
tag는 `v` 접두사 없이 같은 문자열을 쓴다.

| 변경 | 0.x | 1.x 이후 |
| :--- | :--- | :--- |
| 공개 API 제거·시그니처 변경 | MINOR | MAJOR |
| 공개 API 추가 | MINOR | MINOR |
| 동작 변경(공개 API 유지) | MINOR | MINOR, CHANGELOG에 명시 |
| 버그 수정 | PATCH | PATCH |

## 플랫폼·툴체인 지원 범위

다음 항목의 변경은 공개 API 변경과 동일하게 CHANGELOG의 breaking 항목으로 기록한다.

- **Android `minSdk`**: 현재 24. 상향은 breaking으로 취급한다.
- **배포 타겟**: 현재 Android, iOS(`iosArm64`, `iosSimulatorArm64`), Desktop(JVM), Web(Wasm).
  타겟 제거는 breaking이다. `0.8.0`의 `iosX64` 제거가 그 예다.
- **Kotlin / Compose Multiplatform 버전**: 라이브러리는 컴파일에 사용한 Kotlin·CMP 버전과
  호환되는 소비자를 대상으로 한다. 자세한 소비자 바이너리 호환성 기대치는 아래
  [Kotlin / Compose Multiplatform 소비자 바이너리 호환성](#kotlin--compose-multiplatform-소비자-바이너리-호환성)을
  따른다.
- **JVM target**: 17.

## 0.x upstream public dependencies

`:pickers`는 현재 두 개의 `0.x` upstream 라이브러리를 `api(...)` 의존성으로 노출한다.

| 의존성 | 현재 버전 | 공개 API 노출 근거 |
| :--- | :--- | :--- |
| `org.jetbrains.kotlinx:kotlinx-datetime` | `0.8.0` | `LocalDate`, `LocalTime`, `YearMonth`(`0.9.0`부터)가 picker 상태·제약·콜백 시그니처에 직접 등장한다. |
| `org.jetbrains.kotlinx:kotlinx-collections-immutable` | `0.5.1` | `ImmutableList`가 `DatePickerLayout`, `DurationPickerLayout`, `TimePickerLayout`, `YearMonthPickerLayout`의 생성자·프로퍼티·`copy`/`component*` 시그니처에 직접 등장한다 (`pickers/api/desktop/pickers.api` 확인). |

두 의존성 모두 공개 ABI에 실제 타입이 노출되므로 `implementation`으로 내릴 수 없다.

`1.0.0` 이후의 호환성 정책은 다음과 같다.

- **안정(non-experimental) 심볼만 노출한다**: upstream `0.x` 라이브러리라도 `@RequiresOptIn`이 붙은
  실험 심볼은 공개 시그니처에 노출하지 않는다. 예를 들어 `kotlinx.datetime.YearMonth`는
  `kotlinx-datetime 0.8.0`에서 opt-in이 없는 안정 클래스임을 클래스패스 기준으로 확인한 뒤 채택했다.
- **최소 지원 버전을 명시한다**: `1.0.0` 릴리스 시점에 검증된 `kotlinx-datetime` 및
  `kotlinx-collections-immutable` 최소 버전을 README와 CHANGELOG에 명시한다.
- **upstream breaking 상향은 라이브러리 breaking으로 취급한다**: upstream `0.x`가 `:pickers` 공개
  시그니처에 노출된 타입에 바이너리/소스 호환성을 깨는 변경을 도입한 경우, 그 버전으로의 상향은
  `1.x` patch/minor 릴리스에 조용히 포함하지 않고 `MAJOR` 릴리스(또는 `0.x` 동안은 마이그레이션 문서를
  동반한 `MINOR` 릴리스)로만 진행한다.
- **`1.0.0` 동결 전 재검토**: `kotlinx-collections-immutable`의 `ImmutableList`가 레이아웃 공개
  시그니처에 계속 남아야 하는지(또는 일반 `List` 기반 불변 방어 복사/래퍼로 대체할지)는 `1.0.0`
  동결 전 API 감사에서 최종 확정한다. 유지하기로 결정하면 위 upstream 호환성 정책을 그대로 적용한다.

## `compose-material3` 전이 의존성 정책

`compose-material3`는 공개 API 시그니처에 단 하나의 타입도 등장하지 않지만, `implementation` 전이
의존성으로 의도적으로 유지한다.

- **유지 이유**: `PickerDefaults.colors(...)`와 `PickerDefaults.textStyles(...)`가 material3의
  `LocalContentColor`와 `LocalTextStyle`을 읽어 호스트 앱의 `MaterialTheme`(다크 테마 포함)을
  자동으로 따른다. `compose-foundation`에는 이를 대체할 테마 연동 컴포지션 로컬이 없다.
- **노출 최소화**: 실제 picker 항목 렌더링은 material3 `Text` 대신 `BasicText`를 사용하며,
  material3 타입은 `pickers/api/` ABI dump에 포함되지 않는다.
- **모듈 분리 유보**: `compose-pickers-core`(foundation 전용)와 `compose-pickers-material3`로
  artifact를 분리하는 방안은 `1.0.0` 이전 단계에서 의도적으로 유보한다. 모듈 분리는 배포·문서·버전
  정렬 비용을 크게 늘리는 반면, 현재까지 foundation 전용 코어를 요구하는 외부 수요 증거가 없기
  때문이다. 외부 pilot 피드백에서 material3 전이 의존성이 실제 채택 장벽으로 확인되면 그때 분리를
  검토한다.

## AGP 9 호환성 플래그와 AGP 10 마이그레이션 로드맵

현재 저장소 빌드는 `gradle.properties`에 다음 두 플래그를 설정해 AGP `9.3.1`을 호환 모드로 실행한다.

```properties
android.builtInKotlin=false
android.newDsl=false
```

- **플래그가 필요한 이유**: AGP 9는 `org.jetbrains.kotlin.multiplatform` 플러그인과 기존
  `com.android.library`/`com.android.application` 플러그인의 조합(`:pickers`, `:sample`)을 기본
  모드에서 금지하며, `:benchmark`와 `:benchmark-app`이 사용하는 `org.jetbrains.kotlin.android`도
  새 DSL과 호환되지 않는다.
- **소비자 영향**: 이 플래그들은 이 저장소를 빌드할 때만 적용되며, 배포된 Maven artifact 소비자
  프로젝트에는 전파되지 않는다.
- **AGP 10 로드맵**: AGP 10은 두 호환성 플래그를 모두 제거한다. AGP 10을 채택하기 전에 다음 세
  작업을 순서대로 완료한다.
  1. KMP·Compose Multiplatform·Maven Central 배포·Compose screenshot 테스트 툴링이
     `com.android.kotlin.multiplatform.library`를 완전히 지원하면 `:pickers`를 새 Android KMP
     라이브러리 플러그인으로 이전한다.
  2. `:sample`의 Android 앱 진입점을 비-KMP 전용 Android 앱 서브프로젝트로 분리한다.
  3. `:benchmark`와 `:benchmark-app`을 AGP 내장 Kotlin(built-in Kotlin)으로 이전한다.

## Kotlin / Compose Multiplatform 소비자 바이너리 호환성

현재 배포 artifact는 Kotlin `2.4.10`, Compose Multiplatform `1.11.1`, JVM target `17`,
Android `minSdk 24`로 빌드된다.

- **Android / Desktop(JVM) 소비자**: Kotlin 표준 메타데이터·JVM 바이너리 호환성 규칙을 따른다.
  소비자는 라이브러리 메타데이터를 읽을 수 있는 Kotlin 컴파일러 버전(동일 minor 이상 또는 호환되는
  `-language-version`)과 빌드 시점 CMP와 호환되는 Compose 런타임/컴파일러를 사용해야 한다.
- **iOS(`iosArm64`, `iosSimulatorArm64`) / Web(`wasmJs`) 소비자**: klib 바이너리 포맷은 JVM
  바이트코드보다 Kotlin·CMP 툴체인 버전에 더 민감하다. 소비자는 라이브러리가 빌드된 Kotlin/CMP
  minor 라인 이상(klib 하위 호환이 보장되는 범위)을 사용해야 한다.
- **Compose 컴파일러 생성 시그니처**: Compose 컴파일러 플러그인이 생성하는 `$changed`,
  `$default`, stability 메타데이터는 `pickers/api/`에 기록된다. 툴체인 상향만으로 발생하는
  컴파일러 생성 ABI diff는 소스 레벨 공개 API 변경과 구분해 PR과 CHANGELOG에 명시한다.

## 배포 artifact에 포함되지 않는 것

라이브러리 소비자에게 전달되면 안 되는 의존성은 `debugImplementation`으로 격리한다. 현재 대상은
Android Studio preview 렌더러(`ui-tooling`)와 테스트 매니페스트다. 새 의존성을 추가할 때는
`:pickers:publishToMavenLocal` 후 생성된 POM의 `dependencies`를 확인한다.
