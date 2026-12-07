# Compose Pickers

[![Maven Central](https://img.shields.io/maven-central/v/io.github.kez-lab/compose-pickers?label=maven%20central)](https://central.sonatype.com/artifact/io.github.kez-lab/compose-pickers)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](./LICENSE)
[![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20iOS%20%7C%20Desktop%20%7C%20Web-4F46E5)](#)
[![Live demo](https://img.shields.io/badge/live%20demo-%EB%B8%8C%EB%9D%BC%EC%9A%B0%EC%A0%80%EC%97%90%EC%84%9C%20%EC%B2%B4%ED%97%98-4F46E5)](https://kez-lab.org/Compose-Pickers/)
[![Read in English](https://img.shields.io/badge/README-English-blue)](./README.md)

**Compose Multiplatform을 위한 constraint-aware wheel selection 라이브러리입니다.**

어떤 값 목록에도 쓸 수 있는 generic `WheelPicker<T>` 하나와, 그 위에 올린 date, time, duration preset을
제공합니다. 여러 wheel이 서로 의존할 때 불가능한 조합을 앱이 직접 보정하도록 떠넘기지 않고, 라이브러리가
하나의 유효한 논리 상태로 유지합니다.

**[▶ 라이브 데모 열기](https://kez-lab.org/Compose-Pickers/)** — Kotlin/Wasm으로 브라우저에서 바로 실행되는 샘플 앱입니다.

<p align="center">
  <img src="docs/images/demo-overview.gif" alt="DatePicker 윤년 자동 보정과 DurationPicker 범위 제한 보정을 보여주는 Compose Pickers 데모" width="748" />
</p>

<p align="center">
  <img src="docs/images/sample/sample-home.png" alt="샘플 앱 홈 화면" width="23%" />
  <img src="docs/images/sample/sample-wheel-picker.png" alt="Generic WheelPicker 샘플 화면" width="23%" />
  <img src="docs/images/sample/sample-date-picker.png" alt="DatePicker 샘플 화면" width="23%" />
  <img src="docs/images/sample/sample-time-picker.png" alt="TimePicker 샘플 화면" width="23%" />
</p>

## 빠른 시작

generic wheel로 아무 값 목록이나 선택할 수 있습니다.

```kotlin
var size by remember { mutableStateOf("Medium") }

WheelPicker(
    items = listOf("Small", "Medium", "Large"),
    selectedItem = size,
    onSelectedItemChange = { size = it }
)
```

temporal preset은 자체 state를 소유합니다.

```kotlin
val state = rememberTimePickerState()

TimePicker(
    state = state,
    onSelectedTimeChange = { time -> /* 앱 상태에 반영 */ }
)
```

이 문서의 나머지 내용 — 범위 제한, 커스텀 item 목록, 스타일링, column 순서, 접근성 label, 프로그래밍 방식
선택 — 은 모두 위 두 형태 위에 선택적으로 얹는 설정입니다.

## 제공하는 컴포넌트

| 컴포넌트 | 용도 |
| :--- | :--- |
| `WheelPicker<T>` | 임의의 값 한 열. live 변경과 별도의 settled callback을 제공합니다. |
| `TimePicker` | 12시간(AM/PM) 또는 24시간 시간 선택. 선택적으로 `minTime`/`maxTime` 경계를 적용합니다. |
| `DatePicker` | 연·월·일 선택. 일 자동 보정과 선택적 `minDate`/`maxDate` 경계를 제공합니다. |
| `DateRangePicker` | 예약·필터·리포트 흐름을 위한 순서 보장 시작일/종료일. |
| `YearMonthPicker` | 연·월만 선택하며 `YearMonth`를 일급 값으로 다룹니다. |
| `DurationPicker` | 서로 의존하는 시/분 column을 하나의 bounded duration으로 commit합니다. |
| `DateTimePicker` | 연·월·일·시·분을 하나의 `LocalDateTime`으로 선택하며 선택적 `minDateTime`/`maxDateTime` 경계를 적용합니다. |

모든 컴포넌트는 controlled Compose API입니다. state는 saveable이고, 사용자 조작으로 인한 변경은 의존 column이
settle된 뒤 단 한 번의 `onSelected*Change` callback으로 전달되며, 프로그래밍 방식 `state.select*` 호출은 그
callback을 발생시키지 않습니다. 접근성 semantics(column label, 현재 값, 이전/다음 action, disabled 상태)는
기본 제공되며 지역화할 수 있습니다.

공통 특성:

- **멀티플랫폼**: 하나의 코드베이스로 Android, iOS, Desktop (JVM), Web (Wasm)을 지원합니다. 배포되는
  iOS 타깃은 `iosArm64`(실기기)와 `iosSimulatorArm64`(Apple Silicon 시뮬레이터)입니다. `iosX64`
  (인텔 Mac 시뮬레이터)는 Compose Multiplatform 1.11을 따라 `0.8.0`부터 배포하지 않습니다.
- **커스터마이징**: 파라미터 목록을 계속 늘리는 대신 `PickerStyle`, format, layout, semantics 옵션 객체를
  사용합니다.
- **제약 보정**: 복원된 값이나 preset을 picker와 동일한 규칙으로 정규화할 수 있도록 public `contains` /
  `coerce*` helper를 제공합니다.

## 샘플 앱

이 저장소에는 generic wheel, temporal preset, 의존 column 계약(quantity/unit, date-time), bottom sheet 통합,
스타일링을 모두 다루는 Compose Multiplatform 샘플 앱이 포함되어 있습니다.

```bash
./gradlew :sample:desktopRun
```

같은 앱이 `main`에 푸시될 때마다 [GitHub Pages](https://kez-lab.org/Compose-Pickers/)에 배포되므로, 아무것도 빌드하지 않고
바로 사용해 볼 수 있습니다. 같은 빌드에서 생성되는
[API 레퍼런스](https://kez-lab.org/Compose-Pickers/api/)도 함께 배포됩니다.

<p align="center">
  <img src="docs/images/sample/sample-duration-picker.png" alt="DurationPicker 샘플 화면" width="23%" />
  <img src="docs/images/sample/sample-date-range-picker.png" alt="DateRangePicker 샘플 화면" width="23%" />
  <img src="docs/images/sample/sample-year-month-picker.png" alt="YearMonthPicker 샘플 화면" width="23%" />
  <img src="docs/images/sample/sample-bottom-sheet.png" alt="Bottom sheet picker 샘플 화면" width="23%" />
</p>

이 중 **Quantity + Unit**과 **Exact Date-Time Slots** 두 흐름은 저장소 계약 검증 전용입니다. date/time 도메인
밖에서의 의존 column 보정을 보여주기 위한 예제이며 배포되는 artifact API에는 포함되지 않습니다.

## 설치 방법

버전 카탈로그 또는 빌드 파일에 의존성을 추가하여 사용할 수 있습니다.

### 버전 카탈로그 (libs.versions.toml)

```toml
[versions]
composePickers = "0.9.0"

[libraries]
compose-pickers = { module = "io.github.kez-lab:compose-pickers", version.ref = "composePickers" }
```

### Gradle (build.gradle.kts)

```kotlin
dependencies {
    implementation("io.github.kez-lab:compose-pickers:0.9.0")
}
```

> **`0.8.0`에서 업그레이드:** `0.9.0`은 라이브러리 자체 `date.YearMonth`를
> `kotlinx.datetime.YearMonth`로 교체하고, 공개 `data class` 설정 타입을 일반 `@Immutable` 클래스로
> 전환합니다(`componentN()` 구조 분해 제거). 자세한 절차는
> [마이그레이션 가이드](docs/migration/0.8-to-0.9.md)를 참고하고, `0.8.0`과 일치하는 문서가
> 필요하면 `0.8.0` tag를 확인하세요.
>
> **`0.7.0`에서 업그레이드:** `0.8.0`은 호환 계층이 없는 breaking 릴리스입니다. 모든 Kotlin import가
> `com.kez.picker`에서 `io.github.kezlab.compose.pickers`로 바뀌고, generic `Picker` composable이
> `WheelPicker`로 대체되며, `util` 패키지가 제거되었습니다. `0.7.0`을 계속 사용 중이라면 해당 릴리스와
> 일치하는 문서를 `0.7.0` tag에서 확인하세요.

[0.8.0에서 마이그레이션](docs/migration/0.8-to-0.9.md)에 `YearMonth` 변경을 정리했습니다.
[0.7.0에서 마이그레이션](docs/migration/0.7-to-0.8.md)에 모든 rename과 적용 절차를 정리했습니다.
릴리스 노트와 업그레이드 영향은 영문 [CHANGELOG.md](CHANGELOG.md)를, API 안정성 약속은
[docs/product/api-stability-policy.md](docs/product/api-stability-policy.md)를 참고하세요.

### 의존성

이 artifact는 Compose runtime, foundation, UI와 `kotlinx-datetime`, `kotlinx-collections-immutable`을
`api` 의존성으로 노출합니다. `LocalDate`, `LocalTime`, `YearMonth`, `Duration`, `ImmutableList`가 공개
API에 나타나기 때문입니다. 두 라이브러리 모두 upstream이 `0.x`이며, 이에 대한 버전 정책은
[docs/product/api-stability-policy.md](docs/product/api-stability-policy.md)에 있습니다.

**`compose-material3`**도 전이 의존성으로 함께 따라옵니다. 공개 API에 material3 타입이 등장하지는
않지만, `PickerDefaults.colors(...)`와 `PickerDefaults.textStyles(...)`가 material3의
`LocalContentColor`와 `LocalTextStyle`을 읽습니다. 기본 picker 색상과 텍스트 스타일이 다크 테마를
포함해 호스트 `MaterialTheme`을 따라가는 것이 이 때문입니다. material3를 쓰지 않는 앱에서도 동작하며,
`PickerStyle`을 명시적으로 전달하면 이 기본값은 읽히지 않습니다.

Android Studio preview 렌더러(`ui-tooling`)는 릴리스 artifact와 함께 배포되지 **않습니다**.

## 사용법

### State와 Callback 사용 패턴

`TimePicker`, `DurationPicker`, `DatePicker`, `DateTimePicker`, `DateRangePicker`, `YearMonthPicker`는 `remember*State(...)`로 만든
picker state 객체를 composable에 전달해서 사용합니다. Picker UI 내부에서 현재 선택값의 단일 source of
truth는 이 state 객체입니다.

- 현재 값은 `state.selectedTime`, `state.selectedDuration`, `state.selectedDate`, `state.selectedDateRange`,
  `state.selectedYearMonth`에서 읽습니다.
- 사용자 조작으로 바뀐 값을 앱 state, `ViewModel`, form data에 반영해야 할 때만 `onSelected*Change`를
  사용합니다.
- `TimePicker`, `DurationPicker`, `DatePicker`, `DateTimePicker`는 변경한 column이 settle되고 모든 dependent 값이 보정된 뒤 callback을
  한 번만 호출합니다. callback에는 picker state에 이미 commit된 최종 선택 가능 logical value가
  전달되며, visual `columnOrder`는 이 transition 결과를 바꾸지 않습니다.
- 변경된 column 값은 현재 constrained source에 계속 포함될 때만 보존됩니다. 그 source에서 더 이상
  선택할 수 없는 late value는 무시합니다. upstream settle이 움직이는 dependent child source를 교체하면
  그 무효화된 child interaction은 callback 없이 취소됩니다.
- 앱이 버튼, preset, 외부 값 변경으로 `state.select*`를 직접 호출할 때는 `onSelected*Change`가 호출되지
  않습니다. 이 경우 같은 이벤트 핸들러 안에서 `state.select*(...)`와 앱이 소유한 값 갱신을 함께 수행하세요.
- picker를 reset하려고 `remember*State`를 새로 만들지 마세요. 기존 state 객체를 유지하고 public
  `select*` 메서드를 호출합니다.

### TimePicker

시간 선택을 위해 `TimePicker`를 사용합니다. 12시간 및 24시간 형식을 지원합니다.

#### 1. 24시간 형식

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import io.github.kezlab.compose.pickers.time.TimeFormat
import io.github.kezlab.compose.pickers.currentDateTime

@Composable
fun TimePicker24hExample() {
    val initialTime = remember { currentDateTime().time }
    val state = rememberTimePickerState(
        initialTime = initialTime,
        timeFormat = TimeFormat.HOUR_24
    )

    TimePicker(
        state = state,
        onSelectedTimeChange = { selectedTime ->
            // 앱 state, ViewModel, form data를 여기서 갱신합니다.
        }
    )

    // 앱 로직에 전달할 때는 state.selectedTime을 사용합니다.
}
```

#### 2. 12시간 형식 (오전/오후)

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import io.github.kezlab.compose.pickers.time.TimeFormat
import io.github.kezlab.compose.pickers.currentDateTime

@Composable
fun TimePicker12hExample() {
    // 12시간 형식 변환은 이제 state 내부에서 처리됩니다.
    val initialTime = remember { currentDateTime().time }
    val state = rememberTimePickerState(
        initialTime = initialTime,
        timeFormat = TimeFormat.HOUR_12
    )

    TimePicker(
        state = state
    )

    // state.selectedTime은 항상 kotlinx.datetime.LocalTime입니다.
}
```

#### 3. 시간 범위 제한

폼에서 특정 시간 범위만 허용해야 한다면 `PickerDefaults.timePickerItems(minTime = ..., maxTime = ...)`를
사용하세요. 같은 `items` 객체로 state를 만들면 복원값이나 preset 값이 picker가 렌더링되기 전에 가장
가까운 선택 가능 시간으로 보정됩니다.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import kotlinx.datetime.LocalTime

@Composable
fun BusinessHoursTimePickerExample() {
    val items = remember {
        PickerDefaults.timePickerItems(
            minuteItems = listOf(0, 15, 30, 45),
            minTime = LocalTime(8, 0),
            maxTime = LocalTime(18, 0)
        )
    }
    val state = rememberTimePickerState(
        items = items,
        initialHour = 7,
        initialMinute = 30
    )

    TimePicker(
        state = state,
        items = items
    )
}
```

### DurationPicker

시간대나 시각이 아니라 운동·타이머·예약 길이처럼 경과 시간을 선택할 때 `DurationPicker`를 사용합니다.
아래 예제는 0분부터 90분까지 5분 단위로 선택합니다.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.duration.DurationPicker
import io.github.kezlab.compose.pickers.duration.rememberDurationPickerState
import kotlin.time.Duration.Companion.minutes

@Composable
fun BoundedDurationPickerExample() {
    val items = remember {
        PickerDefaults.durationPickerItems(
            hourItems = listOf(0, 1),
            minuteItems = (0..55 step 5).toList(),
            minDuration = 0.minutes,
            maxDuration = 90.minutes
        )
    }
    val state = rememberDurationPickerState(
        items = items,
        initialDuration = 45.minutes
    )

    DurationPicker(
        state = state,
        items = items,
        onSelectedDurationChange = { selectedDuration ->
            // 앱 state, ViewModel, form data를 여기서 갱신합니다.
        }
    )
}
```

값은 finite, non-negative, whole-minute `kotlin.time.Duration`이어야 합니다. hour column은
time-of-day가 아닌 경과 시간이라 custom item에 `24` 이상의 값을 넣을 수 있습니다. scalar bound 때문에
hour가 바뀌어 현재 minute를 유지할 수 없다면 가장 가까운 선택 가능 duration으로 보정하고, 거리가 같으면
더 작은 값을 선택합니다.

### Quantity + Unit dependent sample

sample app에는 unit별 coarse allowed-weight bucket을 위한 sample-local `QuantityUnitPicker` vertical slice가
있습니다. 아직 지원되는 library public API가 아닙니다. generic multi-column wheel engine API나 quantity
preset을 공개하기 전에 core source-repair와 state-first callback 경로가 실제 non-temporal task에서도
반복되는지 검증하기 위한 예제입니다.

- gram은 `100..5000`, 100 g step을 사용합니다.
- kilogram은 `1..5`, 1 kg step을 사용합니다.
- unit 변경은 quantity source, 표시 형식, 접근성 설명을 함께 교체합니다.
- `2500 g`에서 `kg`로 바꾸면 같은 거리의 후보 중 normalized mass가 더 작은 `2 kg`로 보정합니다.
- user-settled 변경은 state를 먼저 commit한 뒤 callback 한 번을 호출하며 programmatic preset은 callback을
  호출하지 않습니다.

의도적으로 거친 정수 grid를 사용해 selection repair를 쉽게 관찰할 수 있게 한 constrained selection
예제이며, 정밀 단위 변환기가 아닙니다. reference implementation의
[state와 constraint 계약](sample/src/commonMain/kotlin/io/github/kezlab/compose/pickers/sample/ui/screen/quantity/QuantityUnitPickerContract.kt),
[picker composable](sample/src/commonMain/kotlin/io/github/kezlab/compose/pickers/sample/ui/screen/quantity/QuantityUnitPicker.kt),
[sample screen](sample/src/commonMain/kotlin/io/github/kezlab/compose/pickers/sample/ui/screen/QuantityUnitPickerSampleScreen.kt)을
함께 참고하세요. 앞의 두 파일이 core reference이며 screen은 저장소 전용 presentation component에 의존하므로
단독 copy target이 아닙니다. 이 sample은 미래 engine API를 결정하기 위한 증거이며 mass conversion을 core picker library에
포함하겠다는 약속이 아닙니다.

### DateTimePicker

연·월·일·시·분을 하나의 `LocalDateTime`으로 묶고 선택적 inclusive `minDateTime`/`maxDateTime` 경계를
적용해야 할 때 `DateTimePicker`를 사용합니다.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.datetime.DateTimePicker
import io.github.kezlab.compose.pickers.datetime.rememberDateTimePickerState
import kotlinx.datetime.LocalDateTime

@Composable
fun BoundedDateTimePickerExample() {
    val items = remember {
        PickerDefaults.dateTimePickerItems(
            yearItems = listOf(2026),
            minuteItems = listOf(0, 30),
            minDateTime = LocalDateTime(2026, 2, 28, 23, 0),
            maxDateTime = LocalDateTime(2026, 3, 1, 1, 30)
        )
    }
    val state = rememberDateTimePickerState(
        items = items,
        initialDateTime = LocalDateTime(2026, 2, 28, 23, 30)
    )

    DateTimePicker(
        state = state,
        items = items,
        onSelectedDateTimeChange = { selectedDateTime ->
            println("Selected date-time: $selectedDateTime")
        }
    )
}
```

`DateTimePicker`는 의존 순서(`YEAR -> MONTH -> DAY -> HOUR -> MINUTE`)대로 하위 column을 보정한 뒤
하나의 선택 가능한 `LocalDateTime`을 `state`에 commit합니다. 프로그래밍 방식의 `state.selectDateTime(...)`
호출은 `onSelectedDateTimeChange`를 호출하지 않으며 진행 중인 child wheel 애니메이션을 취소합니다.
전체 자정 경계 예제는 [sample screen](sample/src/commonMain/kotlin/io/github/kezlab/compose/pickers/sample/ui/screen/DateTimePickerSampleScreen.kt)을
참고하세요.

### DateTimePicker

| 파라미터 | 설명 | 기본값 |
| :--- | :--- | :--- |
| `state` | 하나의 whole-minute `LocalDateTime`을 보유하는 saveable 상태 객체입니다. | `rememberDateTimePickerState()` |
| `onSelectedDateTimeChange` | 변경한 column이 settle되고 dependent column이 보정된 뒤, commit된 선택 가능 `LocalDateTime`으로 한 번 호출됩니다. | `{}` |
| `enabled` | 사용자 scroll, click, semantics 선택 action을 허용할지 여부입니다. | `true` |
| `items` | 선택 가능한 연·월·일·시·분 목록과 선택적 inclusive `minDateTime`/`maxDateTime` 범위입니다. | `PickerDefaults.dateTimePickerItems()` |
| `format` | 다섯 picker column의 화면 표시 텍스트와 선택적 접근성 값 설명입니다. | `PickerDefaults.dateTimePickerFormat()` |
| `style` | 각 picker column의 시각/레이아웃 스타일입니다. | `PickerDefaults.style()` |
| `selectionIndicator` | picker 전체에 그려지는 공유 selection band입니다. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | 다섯 column의 weight와 표시 순서입니다. 명시적 width가 필요한 column은 weight를 `null`로 설정하세요. | `PickerDefaults.dateTimePickerLayout()` |
| `spacingBetweenPickers` | picker column 사이의 가로 간격입니다. | `0.dp` |
| `semantics` | 다섯 picker column의 접근성 label과 custom action label입니다. | `PickerDefaults.dateTimePickerSemantics()` |

**DateTimePickerState 속성:**

- `selectedDateTime`: 선택된 whole-minute `LocalDateTime`입니다.
- `selectedDate`: 선택된 `LocalDate`입니다.
- `selectedTime`: 선택된 whole-minute `LocalTime`입니다.
- `selectedYear`, `selectedMonth`, `selectedDay`, `selectedHour`, `selectedMinute`: 각 개별 선택 값입니다.
- `maxDay`: 현재 선택된 연·월의 최대 유효 일수입니다.

초기값이나 복원값을 첫 composition 전에 보정해야 한다면
`rememberDateTimePickerState(items = items, initialDateTime = value)`를 사용하세요. 이미 선택 가능한 값은
`state.selectDateTime(value)`로, custom item 목록과 `minDateTime`/`maxDateTime` 경계를 적용해야 하면
`state.selectDateTime(value, items)`로 변경합니다. 유효하지 않거나, 중복되거나, 비어 있거나, constraint 안에
가능한 조합이 없는 item source는 `IllegalArgumentException`을 발생시킵니다.

### DatePicker

연도, 월, 일을 함께 선택할 때 `DatePicker`를 사용합니다. 선택된 월에 유효하지 않은 일이 있으면 자동으로 보정됩니다.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.rememberDatePickerState
import io.github.kezlab.compose.pickers.currentDate
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

@Composable
fun DatePickerExample() {
    val initialDate = remember { currentDate() }
    val minDate = remember(initialDate.year) {
        LocalDate(initialDate.year, 1, 1)
    }
    val maxDate = remember(initialDate.year) {
        LocalDate(initialDate.year + 1, 12, 31)
    }
    val selectableYears = remember(minDate.year, maxDate.year) {
        (minDate.year..maxDate.year).toList()
    }
    val selectableDays = remember(initialDate.day) {
        listOf(1, 15, initialDate.day).distinct().sorted()
    }
    val items = remember(selectableYears, selectableDays, minDate, maxDate) {
        PickerDefaults.datePickerItems(
            yearItems = selectableYears,
            dayItems = selectableDays,
            minDate = minDate,
            maxDate = maxDate
        )
    }
    val state = rememberDatePickerState(
        items = items,
        initialYear = initialDate.year,
        initialMonth = initialDate.month.number,
        initialDay = initialDate.day
    )

    DatePicker(
        state = state,
        onSelectedDateChange = { selectedDate ->
            // 앱 state, ViewModel, form data를 여기서 갱신합니다.
        },
        items = items
    )

    // 앱 로직에 전달할 때는 state.selectedDate를 사용합니다.
}
```

`PickerDefaults.*Items(...)`로 선택 가능한 목록이나 날짜 범위를 제한할 때는 기억된 초기값 또는
복원된 state 값이 해당 규칙 안에 들어가도록 함께 설계하세요. 첫 composition 전에 보정해야 한다면
`rememberDatePickerState(items = items, initialDate = value)` 또는
`rememberDatePickerState(items = items, initialYear = year, initialMonth = month, initialDay = day)`를
사용하세요. composition 이후 외부 날짜가 바뀐다면 새 초기값 인자에 의존하지 말고
`state.selectDate(newDate, items)` 또는 `state.selectDate(year, month, day, items)`를 호출하세요.

### DateRangePicker

사용자가 시작일과 종료일을 순서가 보장된 범위로 선택해야 한다면 `DateRangePicker`를 사용합니다.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.date.DateRange
import io.github.kezlab.compose.pickers.date.DateRangePicker
import io.github.kezlab.compose.pickers.date.rememberDateRangePickerState
import io.github.kezlab.compose.pickers.currentDate
import kotlinx.datetime.LocalDate

@Composable
fun DateRangePickerExample() {
    val today = remember { currentDate() }
    val todayRange = remember(today) {
        DateRange(startDate = today, endDate = today)
    }
    val items = remember(today.year) {
        PickerDefaults.datePickerItems(
            yearItems = listOf(today.year),
            minDate = LocalDate(today.year, 1, 1),
            maxDate = LocalDate(today.year, 12, 31)
        )
    }
    val state = rememberDateRangePickerState(
        items = items,
        initialDateRange = todayRange
    )

    DateRangePicker(
        state = state,
        items = items,
        onSelectedDateRangeChange = { selectedRange: DateRange ->
            // 앱 state, ViewModel, form data를 여기서 갱신합니다.
        }
    )
}
```

### YearMonthPicker

특정 연도와 월을 선택할 때 `YearMonthPicker`를 사용합니다.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.date.YearMonthPicker
import io.github.kezlab.compose.pickers.date.rememberYearMonthPickerState
import io.github.kezlab.compose.pickers.currentDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth

@Composable
fun YearMonthPickerExample() {
    val initialYearMonth = remember { currentDate().yearMonth }
    val minYearMonth = initialYearMonth
    val maxYearMonth = remember {
        YearMonth(year = initialYearMonth.year + 1, month = initialYearMonth.month)
    }
    val items = remember {
        PickerDefaults.yearMonthPickerItems(
            minYearMonth = minYearMonth,
            maxYearMonth = maxYearMonth
        )
    }
    val state = rememberYearMonthPickerState(
        items = items,
        initialYearMonth = initialYearMonth
    )

    YearMonthPicker(
        state = state,
        items = items,
        onSelectedYearMonthChange = { selectedYearMonth: YearMonth ->
            // 앱 state, ViewModel, form data를 여기서 갱신합니다.
        }
    )

    // state.selectedYearMonth는 kotlinx.datetime.YearMonth입니다.
    // state.selectedMonthDate는 LocalDate 연동이 필요할 때 사용할 수 있습니다.
}
```

### BottomSheet 통합

Picker 컴포넌트는 `ModalBottomSheet`나 다른 다이얼로그 컴포넌트 내에서도 원활하게 작동합니다.
확정된 값과 sheet 내부의 임시 picker state를 분리하면, sheet를 닫거나 취소했을 때 앱 상태가
의도치 않게 바뀌지 않습니다.

```kotlin
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import io.github.kezlab.compose.pickers.time.TimePicker
import kotlinx.datetime.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetPickerExample() {
    var committedHour by rememberSaveable { mutableIntStateOf(9) }
    var committedMinute by rememberSaveable { mutableIntStateOf(30) }
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val committedTime = LocalTime(committedHour, committedMinute)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("선택된 시간: $committedTime")

        Button(onClick = { showBottomSheet = true }) {
            Text("시간 선택")
        }
    }

    if (showBottomSheet) {
        val draftState = rememberTimePickerState(initialTime = committedTime)

        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TimePicker(state = draftState)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showBottomSheet = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("취소")
                    }

                    Button(
                        onClick = {
                            val selected = draftState.selectedTime
                            committedHour = selected.hour
                            committedMinute = selected.minute
                            showBottomSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("적용")
                    }
                }
            }
        }
    }
}
```

위 예제는 Android Activity 재생성에도 보존하기 쉽도록 primitive 값인 hour/minute를
`rememberSaveable`로 저장하고, draft picker state를 만들기 전에 `LocalTime`을 다시 생성합니다.

### 스타일 프리셋과 3D 휠 곡률

`PickerDefaults`의 내장 프리셋으로 iOS/Cupertino 또는 Material 3 스타일을 한 줄로 적용하거나,
원하는 `PickerStyle`에 3D 휠 원근 곡률(`wheelCurvature`, `0f..1f`)을 선택적으로 켤 수 있습니다.

```kotlin
// iOS/Cupertino 스타일: 둥근 선택 하이라이트 바, 5개 행 표시, 은은한 3D 휠 곡률
DatePicker(
    state = dateState,
    style = PickerDefaults.cupertinoStyle()
)

// Material 3 토널 컨테이너 스타일: 호스트 MaterialTheme 색상/타이포그래피 자동 반영(라이트/다크)
TimePicker(
    state = timeState,
    style = PickerDefaults.material3Style()
)

// 곡률 커스터마이징 또는 프리셋 파라미터 오버라이드(.copy(...) 포함)
WheelPicker(
    items = items,
    selectedItem = selected,
    onSelectedItemChange = { selected = it },
    style = PickerDefaults.style(wheelCurvature = 0.4f)
)
```

`PickerStyle.wheelCurvature` 기본값은 `0f`(평면)이며 `0f..1f` 범위의 유한한 값이어야 합니다
(범위를 벗어나면 `IllegalArgumentException`이 발생합니다).

### 커스텀 나란히 휠 그룹과 항목 콘텐츠 주입

여러 개의 독립 `WheelPicker`를 가로로 나란히 배치할 때(선택적으로 `:` 구분자나 단위 라벨 포함)
`WheelPickerGroup`으로 감싸면 컬럼 경계의 모서리 끊김 없이 하나의 통합 선택 밴드를 공유합니다.

```kotlin
val style = PickerDefaults.cupertinoStyle()
WheelPickerGroup(
    style = style,
    spacing = 8.dp
) {
    WheelPicker(
        items = hours,
        selectedItem = selectedHour,
        onSelectedItemChange = { selectedHour = it },
        modifier = Modifier.weight(1f)
    )
    Text(":", style = style.textStyles.selectedTextStyle)
    WheelPicker(
        items = minutes,
        selectedItem = selectedMinute,
        onSelectedItemChange = { selectedMinute = it },
        modifier = Modifier.weight(1f)
    )
}
```

복합 피커(`DatePicker`, `TimePicker`, `YearMonthPicker`, `DurationPicker`, `DateTimePicker`, `DateRangePicker`)에서도 다음 디자인 주입을 지원합니다.

- `spacingBetweenPickers > 0.dp`일 때도 통합 Pill 배경을 유지하려면
  `selectionIndicator = PickerDefaults.selectionIndicator(style, backgroundMode = PickerSelectionBackgroundMode.SHARED)`를 전달할 수 있습니다(`PER_COLUMN`으로 컬럼별 분리 강제도 가능).
- `itemContent: (@Composable (PickerItemScope<String>) -> Unit)?` 슬롯으로 모든 컬럼의 행 UI를 커스텀 컴포저블로 주입할 수 있습니다.

## API 레퍼런스

공개 state API는 해당 컴포넌트 패키지에 함께 둡니다. `TimePicker`, `TimePickerState`,
`rememberTimePickerState`는 `io.github.kezlab.compose.pickers.time`에 있고, `DurationPicker`, `DurationPickerState`,
`rememberDurationPickerState`는 `io.github.kezlab.compose.pickers.duration`에 있으며, `DateTimePicker`,
`DateTimePickerState`, `rememberDateTimePickerState`는 `io.github.kezlab.compose.pickers.datetime`에
있습니다. `DatePicker`, `DatePickerState`,
`YearMonthPicker`, `YearMonthPickerState` 및 관련 `remember*State` 함수는
`io.github.kezlab.compose.pickers.date`에 있습니다.

format 옵션은 화면에 보이는 item text와 선택적인 접근성 값 설명을 한 곳에서 정의합니다.
item별 content description을 생략하면 picker는 화면에 보이는 텍스트를 접근성 값의 기본값으로
사용합니다. 이 동작은 화면 텍스트와 스크린 리더 값이 조용히 어긋나는 문제를 막지만, TalkBack이
"1시간", "1월", "오후"처럼 더 자연스럽게 읽어야 한다면 여전히 명시적인 설명을 제공해야 합니다.

semantics 옵션은 picker column label과 이전/다음 action label 같은 구조적 semantics를 정의합니다.
선택 상태는 고정된 영어 문구를 붙이지 않고 Compose `selected` semantics로 전달됩니다. 단일
`WheelPicker<T>`에서는 `PickerDefaults.itemFormat(...)`를, composite picker value에는
`PickerDefaults.timePickerFormat(...)`, `durationPickerFormat(...)`, `datePickerFormat(...)`, `yearMonthPickerFormat(...)`를
사용하세요. 화면별 재사용 가능한 label/action 객체는 `PickerDefaults.semantics(...)`,
`timePickerSemantics(...)`, `durationPickerSemantics(...)`, `datePickerSemantics(...)`,
`yearMonthPickerSemantics(...)`로 만드세요.

```kotlin
TimePicker(
    state = state,
    format = PickerDefaults.timePickerFormat(
        hourItemText = { it.toString().padStart(2, '0') },
        minuteItemText = { it.toString().padStart(2, '0') },
        hourItemContentDescription = { "${it}시" },
        minuteItemContentDescription = { "${it}분" }
    ),
    semantics = PickerDefaults.timePickerSemantics(
        hourPickerLabel = "시간",
        minutePickerLabel = "분",
        previousItemActionLabel = "이전 항목 선택",
        nextItemActionLabel = "다음 항목 선택"
    )
)
```

### Generic WheelPicker

단일 custom wheel column이 필요하면 controlled `WheelPicker<T>`를 사용하세요.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.WheelPicker

@Composable
fun SizePickerExample() {
    val items = listOf("Small", "Medium", "Large")
    var selectedSize by rememberSaveable { mutableStateOf("Medium") }

    WheelPicker(
        items = items,
        selectedItem = selectedSize,
        onSelectedItemChange = { selectedSize = it },
        onSelectionSettled = { size ->
            // size로 preview를 commit하거나 expensive work를 시작합니다.
        },
        enabled = true,
        isInfinity = false,
        format = PickerDefaults.itemFormat(
            itemText = { size -> size.uppercase() },
            itemContentDescription = { it }
        ),
        semantics = PickerDefaults.semantics(
            pickerLabel = "Size"
        )
    )
}
```

`WheelPicker<T>`는 controlled component입니다. 선택값은 앱 state에 보관하고, 그 값을 `selectedItem`으로
전달하며, `onSelectedItemChange`에서 즉시 갱신하세요. 이 callback은 사용자 scroll, item click, semantics
action으로 다른 item이 중앙에 올 때 live로 호출됩니다. 중앙 item을 바꾼 interaction이 멈추면
`onSelectionSettled`가 한 번 호출되므로 expensive query나 preview commit은 여기에서 시작하세요. 앱이
`selectedItem`을 직접 변경하면 wheel 위치만 동기화되고 두 callback은 호출되지 않습니다.

settle된 선택에만 반응하려면 `onSelectedItemChange`를 비워 두고 `onSelectionSettled`만 처리하세요.
Composite temporal picker가 내부적으로 쓰는 계약이 바로 이것이며, 덕분에 인접 column이 scroll되는 동안
dependent column이 다시 만들어지지 않습니다.

두 API 모두 `items`는 비어 있으면 안 되고 중복값이 없어야 하며, `selectedItem`은 반드시 `items` 안에
있어야 합니다. `items`가 바뀔 수 있다면 렌더링 전에
앱이 소유한 `selectedItem`을 새 목록의 값으로 갱신하거나 보정하세요. Picker가 composition 중일 때는
`items`를 불변 목록처럼 다루고, 선택 가능한 값이 바뀌면 새 목록을 만들어 전달하세요. `T`가 saveable하지 않다면 앱
state에는 saveable한 key를 저장한 뒤 렌더링 전에 그 key를 item으로 매핑하세요.
현재 값을 표시하되 사용자의 scroll, click, semantics 선택 action을 막아야 한다면 `enabled = false`를
전달하세요. Disabled picker는 기본 텍스트, divider, 선택 영역 배경에 `PickerDefaults.colors(...)`의
disabled 색상 슬롯을 사용합니다.

custom `content`는 `PickerItemScope<T>`를 받습니다. 따라서 custom row에서도 기본 formatted text,
selected/enabled 상태, distance fraction, text style, content color를 그대로 재사용할 수 있습니다.

```kotlin
WheelPicker(
    items = items,
    selectedItem = selectedSize,
    onSelectedItemChange = { selectedSize = it },
    content = { item ->
        Text(
            text = if (item.isSelected) "[${item.text}]" else item.text,
            style = item.textStyle,
            color = item.contentColor
        )
    }
)
```

`style = PickerDefaults.style(...)`로 visible item count, 색상, 텍스트 스타일, divider, item padding,
선택 영역 배경, fading edge 동작을 하나의 재사용 가능한 객체로 커스터마이즈하세요.
화면에 보이는 텍스트와 스크린 리더 문구가 달라야 한다면 visible text는 `format.itemText`로, 접근성
값 설명은 `format.itemContentDescription`으로 분리하세요.

`PickerStyle`은 `WheelPicker`와 composite picker에서 공유할 수 있는 시각 설정을 묶습니다.

| Option | 용도 |
| :--- | :--- |
| `visibleItemsCount` | wheel에 보이는 행 개수입니다. |
| `colors` | 기본/선택/비활성 텍스트 색, divider 색, 선택 항목 배경색입니다. |
| `textStyles` | 기본 텍스트와 선택 텍스트 스타일입니다. |
| `selectedItemBackgroundShape` | 선택 항목 배경의 shape입니다. |
| `itemPadding` | 각 item 주위에 적용되는 padding입니다. |
| `fadingEdgeGradient` | 상하 fading edge mask입니다. |
| `horizontalAlignment` | 각 column 안에서 item content를 가로 정렬하는 방식입니다. |
| `dividerThickness`, `dividerShape`, `dividerWidth`, `isDividerVisible` | 독립 실행형 `WheelPicker`의 selection divider 설정입니다. Composite picker는 공유 band에 `selectionIndicator`를 사용합니다. |
| `hapticFeedbackEnabled` | 사용자 상호작용으로 중앙 항목이 다른 항목으로 이동할 때 `LocalHapticFeedback`으로 `HapticFeedbackType.SegmentFrequentTick` 햅틱 피드백을 실행할지 여부입니다(기본값 `true`). 초기 컴포지션, 비활성화된 picker, 프로그래밍 방식 선택 동기화에서는 실행되지 않습니다. |

독립 실행형 `WheelPicker`에서는 `dividerWidth`로 선택 divider의 길이를 제어할 수 있습니다.
`PickerDividerWidth.Fill`(기본값)은 column 전체 폭을 사용하고,
`PickerDividerWidth.Fraction(0f..1f)`은 column 폭의 비율을 사용하며,
`PickerDividerWidth.Fixed(Dp)`는 고정 폭을 사용합니다. divider는 가로 중앙에 배치됩니다.
`Fraction`은 `0f..1f` 값만 허용하고, `Fixed` width는 finite non-negative `Dp`여야 합니다.

```kotlin
WheelPicker(
    items = items,
    selectedItem = selectedItem,
    onSelectedItemChange = { selectedItem = it },
    style = PickerDefaults.style(dividerWidth = PickerDividerWidth.Fraction(0.6f))
)
```

Composite picker(`TimePicker`, `DatePicker`, `YearMonthPicker`, `DateRangePicker`)는 column마다
divider를 따로 그리지 않고 picker 전체를 가로지르는 **단일 selection band**를 그립니다. 그래서 column
폭이나 column 간격이 달라도 selection line이 정렬됩니다. Composite picker의 선택 line은 per-column
`style` divider 설정이 아니라 `selectionIndicator`로 제어하세요. 기본 `selectionIndicator`는 `style`에서
파생되므로 기존 `dividerColor` / `dividerThickness` / `disabledDividerColor` / `isDividerVisible`
커스터마이징은 계속 적용됩니다. `horizontalInset`으로 picker 양쪽 가장자리에서 band를 안쪽으로
넣을 수 있습니다. `thickness`와 `horizontalInset`은 finite non-negative `Dp`여야 합니다.

`PickerSelectionIndicator`는 composite band 설정을 per-column item styling과 분리합니다.

| Option | 용도 |
| :--- | :--- |
| `color` | picker가 활성화됐을 때 selection band line 색입니다. |
| `disabledColor` | picker가 비활성화됐을 때 selection band line 색입니다. |
| `thickness` | 각 band line 두께입니다. finite non-negative `Dp`여야 합니다. |
| `shape` | 각 band line의 shape입니다. |
| `horizontalInset` | band의 양쪽 가로 가장자리에 적용되는 inset입니다. finite non-negative `Dp`여야 합니다. |
| `isVisible` | band를 그릴지 여부입니다. |

```kotlin
TimePicker(
    selectionIndicator = PickerDefaults.selectionIndicator(horizontalInset = 16.dp),
)
```

커스텀 `PickerStyle`의 기본값으로 band를 만들고 싶다면 style을 명시적으로 전달하세요.

```kotlin
val style = PickerDefaults.style(
    colors = PickerDefaults.colors(
        dividerColor = Color(0xFF1565C0),
        disabledDividerColor = Color(0x551565C0),
    ),
)

TimePicker(
    style = style,
    selectionIndicator = PickerDefaults.selectionIndicator(style = style),
)
```

### 프로그래밍 방식 선택

`remember*State`로 picker state를 만들고 picker에 전달한 뒤, 이벤트 핸들러나
`LaunchedEffect(externalValue)`에서 공개 선택 메서드를 호출하세요. `LaunchedEffect`는 active item
source가 현재 값을 계속 포함할 때 적합합니다. item source나 constraint를 교체할 때는 replacement
source로 state를 먼저 보정한 뒤 그 source를 picker에 게시하세요. 선택값을 다시 맞추기 위해 state를
새로 만들 필요는 없습니다.

| State | Method |
| :--- | :--- |
| Generic `WheelPicker<T>` | 앱이 소유한 `selectedItem` 값을 갱신 |
| `time.TimePickerState` | `selectTime(LocalTime(...))`, `selectTime(hour, minute)` 또는 대응되는 `items` overload |
| `duration.DurationPickerState` | `selectDuration(Duration)`, `selectDuration(hours, minutes)` 또는 대응되는 `items` overload |
| `datetime.DateTimePickerState` | `selectDateTime(LocalDateTime)`, `selectDateTime(year, month, day, hour, minute)` 또는 대응되는 `items` overload |
| `date.DatePickerState` | `selectDate(LocalDate(...))`, `selectDate(year, month, day)` 또는 대응되는 `items` overload |
| `date.DateRangePickerState` | `selectDateRange(DateRange(...))`, `selectDateRange(startDate, endDate)`, `selectDateRange(startYear, startMonth, startDay, endYear, endMonth, endDay)`, `selectStartDate(...)`, `selectEndDate(...)` 또는 대응되는 `items` overload |
| `date.YearMonthPickerState` | `selectYearMonth(YearMonth(...))`, `selectYearMonth(year, month)`, `selectDate(LocalDate(...))`, 또는 대응되는 `items` overload |

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import io.github.kezlab.compose.pickers.time.TimePicker
import kotlinx.datetime.LocalTime

@Composable
fun ProgrammaticTimePickerExample() {
    val state = rememberTimePickerState(initialTime = LocalTime(8, 0))

    Column {
        Button(onClick = { state.selectTime(hour = 9, minute = 30) }) {
            Text("Set 09:30")
        }

        TimePicker(state = state)
    }
}
```

동적 item-source 교체에서는 같은 이벤트 핸들러 안에서 logical state를 먼저 갱신하고 source를 그다음
게시하세요.

```kotlin
fun replaceItems(newItems: TimePickerItems, requestedTime: LocalTime) {
    state.selectTime(requestedTime, newItems)
    items = newItems
}
```

요청한 값이 현재 item list에 포함되어 있으면 picker 스크롤 위치가 동기화됩니다. custom list는 엄격하게
검증됩니다. 비어 있지 않아야 하고, 중복이 없어야 하며, 지원 범위 안의 값만 포함해야 하고, 현재 선택값도
반드시 포함해야 합니다. `TimePicker`는 선택적 `minTime`/`maxTime` 범위에 맞춰 시간, 분, 오전/오후
column을 필터링합니다. `DurationPicker`는 선택적 scalar `minDuration`/`maxDuration` 범위에 맞춰
hour/minute 조합을 필터링합니다. `DatePicker`는 `dayItems`를 선택된 연/월의 최대 일수로 필터링하고,
선택적 `minDate`/`maxDate` 범위도 함께 적용합니다. 앱이 custom list나 설정된 범위 밖의 값을 복원하거나
요청할 수 있다면 먼저 `items.contains(...)`로 primitive 또는 value 객체가 선택 가능한지 검사하고, 값을
보정해야 한다면 `state.select*(value, items)` overload나 `items.coerce*` helper로 가장 가까운 선택 가능
값으로 이동한 뒤 picker를 렌더링하세요.
첫 composition의 초기값에도 같은 보정이 필요하면 `remember*State(items = items, initial... = value)`를
사용하세요. 이 items-aware state overload는 저장값을 recreated composition이 제공한 items로 다시
보정하므로 변경된 constraint 밖의 logical value를 복원하지 않습니다.

`onSelectedTimeChange`, `onSelectedDurationChange`, `onSelectedDateChange`, `onSelectedDateRangeChange`,
`onSelectedYearMonthChange`는 사용자가 picker를 조작해서 값이 바뀔 때 호출됩니다. 프로그래밍 방식의
`state.select*` 호출은 state를 직접 변경하므로, 그 이벤트 핸들러 안에서 앱이 소유한 값도 함께
갱신하세요. `TimePicker`, `DurationPicker`, `DatePicker`는 변경된 child wheel이 settle될 때까지 기다린 뒤 active
constraint에 맞게 dependent column을 보정하고, 하나의 logical value를 commit한 다음 callback을 한 번
호출합니다. 현재 값을 계속 포함하는 item-source 교체는 app-driven 변경이므로 callback을 호출하지
않습니다. 새 source가 현재 값을 제외한다면 composition 전에 그 새 source로 state를 보정하세요.
Date repair는 승인된 changed column을 보존한 뒤 year/month/day dependency 순서로 보정하고, Time repair는
period/hour/minute 순서로 보정합니다. Duration repair는 hour/minute column을 하나의 scalar elapsed
value로 다룹니다. 숫자 거리가 같으면 더 작은 값을 선택합니다.

composite picker의 column 비율을 조정해야 한다면 `PickerDefaults.timePickerLayout(...)`,
`durationPickerLayout(...)`, `datePickerLayout(...)`, `yearMonthPickerLayout(...)`을 사용하세요. 특정 column의 weight를
`null`로 전달하면 그 column은 `pickerModifier`의 명시적 width를 사용할 수 있습니다. locale,
제품, form 규칙에 따라 month/day/year처럼 다른 순서가 필요하면 `columnOrder`를 사용하세요.

```kotlin
DatePicker(
    state = state,
    layout = PickerDefaults.datePickerLayout(
        columnOrder = listOf(
            DatePickerColumn.MONTH,
            DatePickerColumn.DAY,
            DatePickerColumn.YEAR
        )
    )
)
```

`columnOrder`는 각 column을 정확히 한 번씩 포함해야 합니다. `TimePicker`에서
`TimePickerColumn.PERIOD`는 12시간 형식에서만 렌더링되고 24시간 형식에서는 무시됩니다.

### TimePicker

| 파라미터 | 설명 | 기본값 |
| :--- | :--- | :--- |
| `state` | Picker를 제어하기 위한 상태 객체입니다. | `rememberTimePickerState()` |
| `onSelectedTimeChange` | 변경한 column이 settle되고 dependent 값이 보정된 뒤, commit된 선택 가능 `LocalTime`으로 한 번 호출됩니다. | `{}` |
| `enabled` | 사용자 scroll, click, semantics 선택 action을 허용할지 여부입니다. | `true` |
| `items` | 선택 가능한 분, 24시간제 시간, 12시간제 표시 시간, 오전/오후 목록과 선택적 `minTime`/`maxTime` 범위입니다. | `PickerDefaults.timePickerItems()` |
| `format` | 각 picker column의 화면 표시 텍스트와 선택적 접근성 값 설명입니다. | `PickerDefaults.timePickerFormat()` |
| `style` | 각 picker column의 시각/레이아웃 스타일입니다. | `PickerDefaults.style()` |
| `selectionIndicator` | picker 전체에 그려지는 공유 selection band입니다. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | period, hour, minute picker column의 weight와 표시 순서입니다. 명시적 width가 필요한 column은 weight를 `null`로 설정하세요. | `PickerDefaults.timePickerLayout()` |
| `spacingBetweenPickers` | picker column 사이의 가로 간격입니다. | `0.dp` |
| `semantics` | 각 picker column의 접근성 label과 custom action label입니다. | `PickerDefaults.timePickerSemantics()` |

**TimePickerState 속성:**

- `selectedHour`: Picker에 표시되는 선택된 시간입니다.
- `selectedMinute`: 현재 선택된 분입니다. (0-59)
- `selectedPeriod`: 12시간 형식에서 선택된 오전/오후 값입니다.
- `selectedHourOfDay`: 선택된 시간을 24시간 기준(0-23)으로 변환한 값입니다.
- `selectedTime`: 선택된 값을 `kotlinx.datetime.LocalTime`으로 제공합니다.

`rememberTimePickerState`는 saveable state를 사용합니다. Android에서는 플랫폼 saveable registry가 제공될 때 Activity 재생성 이후에도 선택값을 복원할 수 있습니다.

초기값은 `rememberTimePickerState(initialTime = LocalTime(...))` 또는
`initialHour`/`initialMinute` 파라미터로 설정합니다. 초기 시간 또는 primitive parts를 첫 composition
전에 보정해야 한다면 같은 `items` 객체를 함께 전달하세요.

상태 생성 이후 선택값을 바꾸려면 `state.selectTime(LocalTime(...))` 또는
`state.selectTime(hour, minute)`을 호출합니다. custom item 목록이나 시간 범위를 함께 적용해야 한다면
`items`를 받는 overload를 사용하세요. 정수 `hour`는 `0..23` 범위의 hour-of-day로 해석됩니다. 앱이
소유한 12시간제 form 또는 preset 값이 표시 시간과 AM/PM으로 저장된다면
`items.coerceTime(displayHour = ..., minute = ..., period = ...)` 또는
`state.selectTime(displayHour = ..., minute = ..., period = ..., items = ...)`를 사용하세요.
`displayHour`는 `1..12` 범위입니다.

custom item 값이 유효 범위를 벗어나거나, 중복이 있거나, 필수 목록이 비어 있거나, 현재 선택값이 custom 목록 또는 시간 범위 밖이면 composition 중 `IllegalArgumentException`이 발생합니다. custom item 목록은 picker에 전달한 뒤 불변으로 다루고, 선택 가능한 값이 바뀌면 새 `items` 객체를 만들어 전달하세요. 12시간 형식의 `PickerDefaults.timePickerItems(hour12Items = ...)`는 표시 시간 기준(`1..12`)입니다. 예를 들어 `initialHour = 13`은 `state.selectedHour == 1`, `PM`으로 변환됩니다.

### DurationPicker

| 파라미터 | 설명 | 기본값 |
| :--- | :--- | :--- |
| `state` | 하나의 elapsed `Duration`을 보유하는 상태 객체입니다. | `rememberDurationPickerState()` |
| `onSelectedDurationChange` | 변경한 column이 settle되고 dependent 값이 보정된 뒤, commit된 선택 가능 `Duration`으로 한 번 호출됩니다. | `{}` |
| `enabled` | 사용자 scroll, click, semantics 선택 action을 허용할지 여부입니다. | `true` |
| `items` | non-negative elapsed-hour 및 minute-within-hour 목록과 선택적 scalar `minDuration`/`maxDuration` inclusive 범위입니다. 기본 hour source는 `0..23`이며 24시간 이상은 custom hour를 전달합니다. | `PickerDefaults.durationPickerItems()` |
| `format` | 두 picker column의 화면 표시 텍스트와 선택적 접근성 값 설명입니다. | `PickerDefaults.durationPickerFormat()` |
| `style` | 각 picker column의 시각/레이아웃 스타일입니다. | `PickerDefaults.style()` |
| `selectionIndicator` | picker 전체에 그려지는 공유 selection band입니다. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | elapsed-hour/minute column의 weight와 표시 순서입니다. 명시적 width가 필요한 column은 weight를 `null`로 설정하세요. | `PickerDefaults.durationPickerLayout()` |
| `spacingBetweenPickers` | picker column 사이의 가로 간격입니다. | `0.dp` |
| `semantics` | 두 picker column의 접근성 label과 custom action label입니다. | `PickerDefaults.durationPickerSemantics()` |

**DurationPickerState 속성:**

- `selectedDuration`: 선택된 finite, non-negative, whole-minute `kotlin.time.Duration`입니다.
- `selectedHours`: 경과 시간의 whole-hour component입니다. time-of-day처럼 23으로 제한되지 않습니다.
- `selectedMinutes`: minute-within-hour component입니다 (`0..59`).

초기값이나 복원값을 첫 composition 전에 보정해야 한다면
`rememberDurationPickerState(items = items, initialDuration = value)`를 사용하세요. 이미 선택 가능한 앱 주도
값은 `state.selectDuration(value)`로 바꾸고, custom item source와 scalar bound를 적용해야 하면
`state.selectDuration(value, items)`를 사용하세요. 프로그래밍 방식 호출은
`onSelectedDurationChange`를 호출하지 않습니다.

duration은 finite, non-negative, whole-minute 값이어야 합니다. custom hour item에는 `24` 이상의 elapsed
hour도 사용할 수 있지만 minute item은 `0..59`여야 합니다. 유효하지 않거나, 중복되거나, 비어 있거나,
constraint 안에 가능한 조합이 없는 item source는 `IllegalArgumentException`을 발생시킵니다. 거리가 같은
보정 후보 중에는 더 작은 duration을 선택합니다.

### DateTimePicker

| 파라미터 | 설명 | 기본값 |
| :--- | :--- | :--- |
| `state` | 하나의 whole-minute `LocalDateTime`을 보유하는 saveable 상태 객체입니다. | `rememberDateTimePickerState()` |
| `onSelectedDateTimeChange` | 변경한 column이 settle되고 dependent column이 보정된 뒤, commit된 선택 가능 `LocalDateTime`으로 한 번 호출됩니다. | `{}` |
| `enabled` | 사용자 scroll, click, semantics 선택 action을 허용할지 여부입니다. | `true` |
| `items` | 선택 가능한 연·월·일·시·분 목록과 선택적 inclusive `minDateTime`/`maxDateTime` 범위입니다. | `PickerDefaults.dateTimePickerItems()` |
| `format` | 다섯 picker column의 화면 표시 텍스트와 선택적 접근성 값 설명입니다. | `PickerDefaults.dateTimePickerFormat()` |
| `style` | 각 picker column의 시각/레이아웃 스타일입니다. | `PickerDefaults.style()` |
| `selectionIndicator` | picker 전체에 그려지는 공유 selection band입니다. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | 다섯 column의 weight와 표시 순서입니다. 명시적 width가 필요한 column은 weight를 `null`로 설정하세요. | `PickerDefaults.dateTimePickerLayout()` |
| `spacingBetweenPickers` | picker column 사이의 가로 간격입니다. | `0.dp` |
| `semantics` | 다섯 picker column의 접근성 label과 custom action label입니다. | `PickerDefaults.dateTimePickerSemantics()` |

**DateTimePickerState 속성:**

- `selectedDateTime`: 선택된 whole-minute `LocalDateTime`입니다.
- `selectedDate`: 선택된 `LocalDate`입니다.
- `selectedTime`: 선택된 whole-minute `LocalTime`입니다.
- `selectedYear`, `selectedMonth`, `selectedDay`, `selectedHour`, `selectedMinute`: 각 개별 선택 값입니다.
- `maxDay`: 현재 선택된 연·월의 최대 유효 일수입니다.

초기값이나 복원값을 첫 composition 전에 보정해야 한다면
`rememberDateTimePickerState(items = items, initialDateTime = value)`를 사용하세요. 이미 선택 가능한 값은
`state.selectDateTime(value)`로, custom item 목록과 `minDateTime`/`maxDateTime` 경계를 적용해야 하면
`state.selectDateTime(value, items)`로 변경합니다. 유효하지 않거나, 중복되거나, 비어 있거나, constraint 안에
가능한 조합이 없는 item source는 `IllegalArgumentException`을 발생시킵니다.

### DatePicker

| 파라미터 | 설명 | 기본값 |
| :--- | :--- | :--- |
| `state` | Picker를 제어하기 위한 상태 객체입니다. | `rememberDatePickerState()` |
| `onSelectedDateChange` | 변경한 column이 settle되고 dependent 값이 보정된 뒤, commit된 선택 가능 `LocalDate`로 한 번 호출됩니다. | `{}` |
| `enabled` | 사용자 scroll, click, semantics 선택 action을 허용할지 여부입니다. | `true` |
| `items` | 선택 가능한 연도/월/일 목록과 선택적 `minDate`/`maxDate` inclusive 범위입니다. 값은 `1000..9999`, `1..12`, `1..31` 범위여야 합니다. | `PickerDefaults.datePickerItems()` |
| `format` | 각 picker column의 화면 표시 텍스트와 선택적 접근성 값 설명입니다. | `PickerDefaults.datePickerFormat()` |
| `style` | 각 picker column의 시각/레이아웃 스타일입니다. | `PickerDefaults.style()` |
| `selectionIndicator` | picker 전체에 그려지는 공유 selection band입니다. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | year, month, day picker column의 weight와 표시 순서입니다. 명시적 width가 필요한 column은 weight를 `null`로 설정하세요. | `PickerDefaults.datePickerLayout()` |
| `spacingBetweenPickers` | picker column 사이의 가로 간격입니다. | `0.dp` |
| `semantics` | 각 picker column의 접근성 label과 custom action label입니다. | `PickerDefaults.datePickerSemantics()` |

**DatePickerState 속성:**

- `selectedYear`: 현재 선택된 연도입니다.
- `selectedMonth`: 현재 선택된 월입니다. (1-12)
- `selectedDay`: 현재 선택된 일입니다. 선택된 월에 맞게 자동 보정됩니다.
- `selectedDate`: 선택된 값을 `kotlinx.datetime.LocalDate`로 제공합니다.
- `maxDay`: 현재 선택된 연도/월에서 선택 가능한 최대 일입니다.

`rememberDatePickerState`는 saveable state를 사용합니다. Android에서는 플랫폼 saveable registry가 제공될 때 Activity 재생성 이후에도 선택값을 복원할 수 있습니다.

초기값은 `rememberDatePickerState(initialDate = LocalDate(...))` 또는
`initialYear`/`initialMonth`/`initialDay` 파라미터로 설정합니다. 초기값 또는 primitive parts를 첫
composition 전에 보정해야 한다면 같은 `items` 객체를 함께 전달하세요. 초기 연도는 `1000..9999`,
월은 `1..12` 범위여야 하고 일은 최소 `1`이어야 합니다. `initialDay`가 초기 연/월의 최대 일수보다 크면
그 최대 일수로 보정됩니다.

상태 생성 이후 선택값을 바꾸려면 `state.selectDate(LocalDate(...))` 또는
`state.selectDate(year, month, day)`를 호출합니다. custom item 목록이나 날짜 범위를 함께 적용해야
한다면 `items`를 받는 overload를 사용하세요.

custom item 값이 유효 범위를 벗어나거나, 중복이 있거나, 목록이 비어 있거나, 현재 선택된 연도/월/일이 custom 목록 또는 날짜 범위 밖이면 composition 중 `IllegalArgumentException`이 발생합니다. custom item 목록은 picker에 전달한 뒤 불변으로 다루고, 선택 가능한 값이 바뀌면 새 `items` 객체를 만들어 전달하세요. 연/월 변경으로 현재 월 또는 일이 선택 불가능해지면 설정된 제약 안에서 가장 가까운 선택 가능 값으로 이동합니다.

### DateRangePicker

| 파라미터 | 설명 | 기본값 |
| :--- | :--- | :--- |
| `state` | 선택된 시작일과 종료일을 제어하는 상태 객체입니다. | `rememberDateRangePickerState()` |
| `onSelectedDateRangeChange` | 사용자 조작으로 선택된 `DateRange`가 바뀐 뒤 호출됩니다. | `{}` |
| `enabled` | 사용자 scroll, click, semantics 선택 action을 허용할지 여부입니다. | `true` |
| `items` | 공유되는 연도/월/일 선택 목록과 선택적 `minDate`/`maxDate` inclusive 범위입니다. | `PickerDefaults.datePickerItems()` |
| `format` | 각 picker column의 화면 표시 텍스트와 선택적 접근성 값 설명입니다. | `PickerDefaults.datePickerFormat()` |
| `style` | 각 picker column의 시각/레이아웃 스타일입니다. | `PickerDefaults.style()` |
| `selectionIndicator` | 각 child `DatePicker`에 그려지는 공유 selection band입니다. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | 각 child `DatePicker`의 column weight와 표시 순서입니다. | `PickerDefaults.datePickerLayout()` |
| `spacingBetweenPickers` | 각 child `DatePicker` 내부 column 사이의 가로 간격입니다. | `0.dp` |
| `spacingBetweenDatePickers` | 시작/종료 child picker 사이의 세로 간격입니다. | `16.dp` |
| `startLabel` / `endLabel` | 각 child picker 위에 표시할 선택적 label입니다. | `"Start date"` / `"End date"` |
| `semantics` | 시작/종료 child picker의 접근성 label과 custom action label입니다. | `PickerDefaults.dateRangePickerSemantics()` |

`DateRangePickerState`는 `selectedStartDate <= selectedEndDate`를 항상 유지합니다. 사용자가 시작일을
현재 종료일 뒤로 이동하면 종료일도 같은 날짜로 이동하고, 종료일을 현재 시작일 앞으로 이동하면 시작일도
같은 날짜로 이동합니다.

초기값은 `rememberDateRangePickerState(initialDateRange = DateRange(...))`,
`rememberDateRangePickerState(initialStartDate = ..., initialEndDate = ...)`, 또는 명시적인
`initialStartYear`/`initialStartMonth`/`initialStartDay`와 대응되는 종료일 파라미터로 설정합니다.
상태 생성 이후 선택값을 바꾸려면 `DateRange`, `LocalDate`, 또는 명시적인 year/month/day 값을
사용해 `state.selectDateRange(...)`, `state.selectStartDate(...)`, `state.selectEndDate(...)`를
호출합니다.
`DateRange`도 명시적인 시작/종료 year, month, day 값으로 만들 수 있습니다. 앱의 시작/종료 field가
어느 순서로든 입력될 수 있다면 state에 전달하기 전에 `DateRange.ordered(startDate, endDate)` 또는
대응되는 year/month/day overload를 사용하세요. custom `items` 또는 `minDate`/`maxDate` 범위로
앱이 소유한 preset 값을 정규화해야 한다면 `items.coerceDateRange(...)`,
`rememberDateRangePickerState(items = ..., initialStartDate = ..., initialEndDate = ...)`, 또는
`state.selectDateRange(..., items)` overload를 사용하세요. 이 API들은 양쪽 경계를 가장 가까운 선택
가능 날짜로 보정하고 정렬된 `DateRange`를 반환, 생성, 또는 선택합니다. preset을 보정하지 않고
거부해야 한다면 먼저 `items.contains(DateRange(...))` 또는 대응되는 start/end overload를 호출하세요.
이 helper들은 선택 가능한 시작/종료 경계만 확인하며, range 안의 모든 날짜가 item 목록에 있는지는
검사하지 않습니다. 앱이 form field 값을 `LocalDate`로 만들기 전에 inclusive range 포함 여부를
확인해야 한다면 `range.contains(year, month, day)`를 사용하세요.
inclusive date와 range 확인에는 `date in range`, `childRange in range`,
`range.overlaps(blockedRange)`를 사용할 수 있습니다. 앱이 공유되는 하위 범위 자체가 필요하다면
`range.intersection(blockedRange)`를 사용하세요. 하루만 선택된 범위는 `range.isSingleDay`로 확인하고,
선택된 범위의 inclusive calendar day 수를 표시하려면 `range.dayCount`를 사용하세요.

### YearMonthPicker

| 파라미터 | 설명 | 기본값 |
| :--- | :--- | :--- |
| `state` | Picker를 제어하기 위한 상태 객체입니다. | `rememberYearMonthPickerState()` |
| `onSelectedYearMonthChange` | 사용자 조작으로 선택된 `YearMonth`가 바뀐 뒤 호출됩니다. | `{}` |
| `enabled` | 사용자 scroll, click, semantics 선택 action을 허용할지 여부입니다. | `true` |
| `items` | 선택 가능한 연도/월 목록과 선택적 `minYearMonth`/`maxYearMonth` 범위입니다. 값은 `1000..9999`와 `1..12` 범위여야 합니다. | `PickerDefaults.yearMonthPickerItems()` |
| `format` | 각 picker column의 화면 표시 텍스트와 선택적 접근성 값 설명입니다. | `PickerDefaults.yearMonthPickerFormat()` |
| `style` | 각 picker column의 시각/레이아웃 스타일입니다. | `PickerDefaults.style()` |
| `selectionIndicator` | picker 전체에 그려지는 공유 selection band입니다. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | year, month picker column의 weight와 표시 순서입니다. 명시적 width가 필요한 column은 weight를 `null`로 설정하세요. | `PickerDefaults.yearMonthPickerLayout()` |
| `spacingBetweenPickers` | picker column 사이의 가로 간격입니다. | `0.dp` |
| `semantics` | 각 picker column의 접근성 label과 custom action label입니다. | `PickerDefaults.yearMonthPickerSemantics()` |

**YearMonthPickerState 속성:**

- `selectedYear`: 현재 선택된 연도입니다.
- `selectedMonth`: 현재 선택된 월입니다. (1-12)
- `selectedYearMonth`: 선택된 값을 `kotlinx.datetime.YearMonth`로 제공합니다.
- `selectedMonthDate`: 선택된 연/월을 해당 월의 1일 `LocalDate`로 제공합니다.

`rememberYearMonthPickerState`는 saveable state를 사용합니다. Android에서는 플랫폼 saveable registry가 제공될 때 Activity 재생성 이후에도 선택값을 복원할 수 있습니다.

초기값은 연/월 전용 선택에는 `rememberYearMonthPickerState(initialYearMonth = YearMonth(...))`를 우선 사용하세요. 날짜 API와 연동해야 한다면 `initialDate = LocalDate(...)`로 초기화할 수도 있고, `initialYear`/`initialMonth` 파라미터도 사용할 수 있습니다. 초기 연도는 `1000..9999` 범위여야 합니다. `kotlinx.datetime.YearMonth` 타입 자체는 더 넓은 범위를 허용하므로, 이 범위를 벗어난 값을 전달하면 `IllegalArgumentException`이 발생합니다.

상태 생성 이후 선택값을 바꾸려면 `state.selectYearMonth(YearMonth(...))`,
`state.selectYearMonth(year, month)`, 또는 `state.selectDate(LocalDate(...))`를 호출합니다.

custom item 값이 유효 범위를 벗어나거나, 중복이 있거나, 목록이 비어 있거나, 현재 선택된 연도/월이 custom 목록 또는 연/월 범위 밖이면 composition 중 `IllegalArgumentException`이 발생합니다. custom item 목록은 picker에 전달한 뒤 불변으로 다루고, 선택 가능한 값이 바뀌면 새 `items` 객체를 만들어 전달하세요. 연도 변경으로 현재 월이 선택 불가능해지면 가장 가까운 선택 가능 `YearMonth`로 이동합니다.

## 가이드

- [실전 연동 레시피](docs/guides/recipes-ko.md) ([English](docs/guides/recipes.md)) — 바텀 시트·다이얼로그 확인/취소 패턴과 한국어·영어 로케일 포맷, 컬럼 순서, 접근성 라벨 설정.
- [다른 Compose 휠 피커와 비교](docs/guides/comparison.md) — 주요 Compose 휠 피커 라이브러리와의 객관적 기능 비교 및 선택 기준.

## 기여하기

버그 제보, 기능 제안, 문서 및 샘플 개선, Pull Request 모두 환영합니다. PR을 올리기 전에
[CONTRIBUTING.md](CONTRIBUTING.md)에서 로컬 빌드/테스트 방법과 공개 API·바이너리 호환성 규칙을
확인해 주세요. 모든 참여는 [행동 강령(Code of Conduct)](CODE_OF_CONDUCT.md)을 따르며, 보안 취약점은
[SECURITY.md](SECURITY.md) 안내에 따라 비공개로 제보해 주세요.

## 라이선스

```
Copyright 2024 KEZ Lab

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
