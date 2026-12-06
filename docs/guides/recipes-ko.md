# 실전 연동 레시피

[English](recipes.md) | [다른 Compose 휠 피커와 비교](comparison.md) | [README](../../README_KO.md)

실제 앱에 Compose-Pickers를 적용할 때 가장 자주 나오는 두 가지 패턴을 바로 복사해 쓸 수 있게 정리했습니다.

1. [바텀 시트와 다이얼로그에서 확인 / 취소 패턴 구현하기](#1-바텀-시트와-다이얼로그-확인--취소-패턴)
2. [로케일에 맞춘 값 포맷, 컬럼 순서, 접근성 라벨 설정하기](#2-로케일-포맷-컬럼-순서-접근성-라벨)

> **버전 안내:** 이 문서의 모든 예제는 `io.github.kez-lab:compose-pickers:0.8.0`
> (`io.github.kezlab.compose.pickers.*`) 기준입니다. `0.7.0`에서 업그레이드 중이라면
> [0.7 → 0.8 마이그레이션 가이드](../migration/0.7-to-0.8.md)에서 패키지 이동 내역을 확인하세요.

아래 예제는 시트와 다이얼로그 컨테이너로 `androidx.compose.material3`를 사용합니다(`compose-material3`는
이미 이 라이브러리의 transitive dependency입니다). 피커 API 자체는 Material 3 컨테이너에 종속되지 않으므로,
커스텀 바텀 시트나 다이얼로그에도 동일한 상태 분리 패턴을 그대로 적용할 수 있습니다.

## 1. 바텀 시트와 다이얼로그: 확인 / 취소 패턴

### 핵심 규칙: 확정 상태(committed)와 임시 상태(draft) 분리

피커는 사용자가 휠을 스크롤할 때마다 자신의 state 객체를 직접 갱신합니다. 만약 앱의 *확정된* 값이 들어 있는
state 객체를 바텀 시트나 다이얼로그에 그대로 넘기면, 사용자가 취소를 누르거나 시트를 쓸어 내려 닫아도
이미 앱 데이터가 바뀌어 버립니다. 대신 상태를 두 개로 나눕니다.

| 상태 | 소유자 | 변경 시점 |
| :--- | :--- | :--- |
| **확정 값 (Committed value)** | 앱 (`rememberSaveable`, `ViewModel` 등) | 사용자가 **확인**을 눌렀을 때만 변경됩니다. |
| **임시 상태 (Draft state)** | 시트/다이얼로그 본문 *안에서* 만든 `remember*State(...)` | 컨테이너가 열려 있는 동안 휠이 멈출 때마다 갱신됩니다. |

이 구조의 생명주기는 단순합니다.

- 임시 상태는 컨테이너가 보일 때만 compose되는 분기(`if (isSheetVisible)` 등) 안에서
  `initialDate = committedDate`(또는 `initialTime`)로 생성합니다. 컨테이너가 닫히면 composition에서
  제거되면서 임시 상태도 함께 사라집니다. 다시 열면 확정 값으로 새로 시작하므로, **취소와 dismiss 시
  별도 롤백 코드 없이 자동으로 원래 값이 유지**됩니다.
- **확인(Confirm)** 버튼 핸들러만 `draftState.selectedDate` / `selectedTime`을 읽어 앱 상태에 반영합니다.
- `remember*State`는 saveable이므로 시트가 열린 채로 화면을 회전해도 편집 중이던 임시 값이 유지됩니다.
  시트 표시 플래그(`isSheetVisible`)도 함께 `rememberSaveable`로 두면 시트와 임시 상태가 같이 복원됩니다.
- `initialDate` / `initialTime`은 최초 composition 기본값입니다. 이 값을 바꿔 임시 상태를 리셋하려 하지 말고,
  아래 예제처럼 컨테이너가 composition을 떠났다가 다시 들어오게 하세요.
- 이 흐름에서는 `onSelectedDateChange` / `onSelectedTimeChange`가 필요하지 않습니다. 이 콜백들은 사용자
  조작을 앱 상태에 즉시 미러링할 때 쓰며, 확인 전까지 앱 상태를 바꾸지 않는 draft 흐름에서는 생략합니다.

### 레시피 A: `ModalBottomSheet`에 `DatePicker` 넣기

```kotlin
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.rememberDatePickerState
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

// LocalDate는 Bundle에 직접 저장되지 않으므로 ISO 문자열로 왕복 변환합니다.
private val LocalDateSaver = Saver<LocalDate, String>(
    save = { it.toString() },
    restore = { LocalDate.parse(it) }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateSheetRecipe() {
    // 확정 값: 앱이 소유하며 확인 버튼을 눌렀을 때만 바뀝니다.
    var committedDate by rememberSaveable(stateSaver = LocalDateSaver) {
        mutableStateOf(LocalDate(2026, 12, 5))
    }
    var isSheetVisible by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("선택된 날짜: $committedDate")
        Button(onClick = { isSheetVisible = true }) { Text("날짜 선택") }
    }

    if (isSheetVisible) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val scope = rememberCoroutineScope()

        // 임시 상태: 시트가 compose된 동안만 존재하며 현재 확정 값으로 시작합니다.
        val draftState = rememberDatePickerState(initialDate = committedDate)

        // 시트를 닫는 애니메이션이 끝난 뒤 composition에서 제거해 임시 상태를 버립니다.
        fun closeSheet() {
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (!sheetState.isVisible) isSheetVisible = false
            }
        }

        ModalBottomSheet(
            // 아래로 스와이프, 배경 탭, 뒤로가기: 임시 상태를 버리고 확정 값은 유지합니다.
            onDismissRequest = { isSheetVisible = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DatePicker(state = draftState)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { closeSheet() }, // 취소: committedDate를 건드리지 않습니다.
                        modifier = Modifier.weight(1f)
                    ) { Text("취소") }

                    Button(
                        onClick = {
                            committedDate = draftState.selectedDate // 확인: 유일한 반영 지점.
                            closeSheet()
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("확인") }
                }
            }
        }
    }
}
```

`DatePicker`는 불가능한 날짜 조합을 스스로 보정합니다(예: 1월 31일에서 월을 2월로 옮기면 2월 28일로 이동).
따라서 확인 버튼을 누르는 시점에 `draftState.selectedDate`는 항상 유효한 날짜입니다. 휠이 아직 굴러가는
도중에 확인을 누르면 이동 중인 중간 값이 아니라 마지막으로 *정지(settled)*된 값이 반영됩니다.

#### 변형: 날짜 범위 제한(`minDate` / `maxDate`)이 있는 경우

선택 가능한 날짜를 `minDate`..`maxDate`로 제한해야 한다면, `items` 객체를 한 번 만들고 **같은 객체**를
state와 피커 양쪽에 전달하세요. `items`를 넘겨 state를 생성하면 최초 composition 전에 `committedDate`를
범위 안으로 보정하므로, 오래된 복원 값이 들어와도 피커가 예외를 던지지 않습니다.

```kotlin
val items = remember {
    PickerDefaults.datePickerItems(
        minDate = LocalDate(2026, 1, 1),
        maxDate = LocalDate(2027, 12, 31)
    )
}
val draftState = rememberDatePickerState(items = items, initialDate = committedDate)

DatePicker(state = draftState, items = items)
```

`PickerDefaults`의 패키지 경로는 `io.github.kezlab.compose.pickers.PickerDefaults`입니다. 만약 시트가
열려 있는 동안 외부 요인으로 `committedDate`가 바뀔 수 있다면 state를 재생성하는 대신
`draftState.selectDate(newDate, items)`를 호출하세요.

### 레시피 B: `AlertDialog`에 `TimePicker` 넣기

다이얼로그에서도 같은 두 값 분리 패턴을 사용합니다. `draftState`를 `if (isDialogVisible)` 분기 안에서
생성하므로 다이얼로그가 열리고 닫힐 때 함께 생성되고 폐기됩니다.

```kotlin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.kezlab.compose.pickers.time.TimeFormat
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import kotlinx.datetime.LocalTime

private val LocalTimeSaver = Saver<LocalTime, String>(
    save = { it.toString() },
    restore = { LocalTime.parse(it) }
)

@Composable
fun TimeDialogRecipe() {
    var committedTime by rememberSaveable(stateSaver = LocalTimeSaver) {
        mutableStateOf(LocalTime(9, 30))
    }
    var isDialogVisible by rememberSaveable { mutableStateOf(false) }

    Button(onClick = { isDialogVisible = true }) {
        Text("알람 시각: $committedTime")
    }

    if (isDialogVisible) {
        // 임시 상태는 여기서 만들어지고 다이얼로그가 닫힐 때 함께 사라집니다.
        val draftState = rememberTimePickerState(
            initialTime = committedTime,
            timeFormat = TimeFormat.HOUR_12
        )

        AlertDialog(
            // 바깥 영역 탭 및 뒤로가기: 임시 상태를 버립니다.
            onDismissRequest = { isDialogVisible = false },
            title = { Text("시각 설정") },
            text = { TimePicker(state = draftState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        committedTime = draftState.selectedTime // 확인: 유일한 반영 지점.
                        isDialogVisible = false
                    }
                ) { Text("확인") }
            },
            dismissButton = {
                TextButton(onClick = { isDialogVisible = false }) { Text("취소") }
            }
        )
    }
}
```

`TimePickerState.selectedTime`은 피커가 12시간제로 표시되든 24시간제로 표시되든 항상 24시간 기준
`LocalTime`을 반환하므로, 확정 값이 표시 형식에 종속되지 않습니다.

시간 범위 제한(`minTime` / `maxTime`)이 필요하다면 날짜 변형과 동일하게
`PickerDefaults.timePickerItems(minTime = ..., maxTime = ...)`으로 하나의 `items` 객체를 만든 뒤
`rememberTimePickerState(items = items, initialTime = committedTime, timeFormat = ...)`와
`TimePicker(state = draftState, items = items)`에 함께 전달하세요.

### 체크리스트

- [ ] 컨테이너가 닫힌 뒤 살아남는 값은 확정 값(committed value)뿐이다.
- [ ] 임시 상태(draft state)는 `if (isVisible)` 분기 안에서 확정 값으로 초기화된다.
- [ ] `draftState.selected*`를 앱 상태에 쓰는 곳은 확인(Confirm) 핸들러뿐이다.
- [ ] 취소(Cancel)와 `onDismissRequest`는 임시 상태를 읽지 않는다.
- [ ] 범위 제한이 있는 피커는 동일한 `items` 객체를 `remember*State`와 피커 컴포저블에 전달한다.

## 2. 로케일 포맷, 컬럼 순서, 접근성 라벨

로케일별 표시와 스크린 리더 출력은 서로 독립된 세 옵션 객체로 제어합니다.

| 역할 | 옵션 객체 | 팩토리 함수 | 제어 대상 |
| :--- | :--- | :--- | :--- |
| 표시 텍스트 | `DatePickerFormat` / `TimePickerFormat` | `PickerDefaults.datePickerFormat(...)` / `timePickerFormat(...)` | 각 휠 항목의 화면 텍스트와(선택) 스크린 리더용 값 설명 |
| 컬럼 순서·너비 | `DatePickerLayout` / `TimePickerLayout` | `PickerDefaults.datePickerLayout(...)` / `timePickerLayout(...)` | 왼쪽→오른쪽 컬럼 배치 순서와 상대 너비(`weight`) |
| 컬럼 라벨·액션 | `DatePickerSemantics` / `TimePickerSemantics` | `PickerDefaults.datePickerSemantics(...)` / `timePickerSemantics(...)` | "연도" / "시" 같은 컬럼 라벨과 이전/다음 접근성 액션 라벨 |

레시피를 적용하기 전에 알아둘 사항:

- 피커는 기기 로케일을 자동으로 읽지 않습니다. 포맷·레이아웃·시맨틱스를 모두 일반 파라미터로 받으므로
  앱이 완전히 제어할 수 있고 Android, iOS, Desktop, Web에서 동일하게 동작합니다.
- 기본 라벨(`"Year"`, `"Month"`, `"Day"`, `"Hour"`, `"Minute"`, `"AM/PM"`, `"Select previous item"`,
  `"Select next item"`)과 기본 오전/오후 텍스트(`AM` / `PM`, enum 이름)는 영어입니다.
- `itemContentDescription`의 기본값은 `itemText`입니다. 화면에 보이는 글자와 TalkBack/VoiceOver가
  읽어야 할 표현이 다를 때만(예: 약어 월 이름, 장식용 쉼표) 별도로 지정하세요.
- 컬럼 순서는 시각적 배치만 바꿉니다. 논리 값, 제약 보정 규칙, 단일 `onSelected*Change` 콜백은
  어느 순서에서도 똑같이 동작합니다.
- 24시간 모드에서는 `PERIOD` 컬럼이 그려지지 않지만, `columnOrder`에는 모든 `TimePickerColumn` 항목을
  한 번씩 포함해야 합니다.

### 레시피 C: 한국어 (`2026년 12월 5일`, `오전` / `오후`)

`YEAR → MONTH → DAY` 순서, 각 숫자 뒤 단위 접미사, 시간 앞 `오전` / `오후` 배치, 한국어 접근성 라벨을
적용한 예제입니다.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.kezlab.compose.pickers.DatePickerColumn
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.TimePickerColumn
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.DatePickerState
import io.github.kezlab.compose.pickers.time.TimePeriod
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.TimePickerState

@Composable
fun KoreanDatePicker(state: DatePickerState, modifier: Modifier = Modifier) {
    DatePicker(
        modifier = modifier,
        state = state,
        // 화면 표시: "2026년 | 12월 | 5일". itemContentDescription을 생략하면 itemText를 그대로 읽습니다.
        format = PickerDefaults.datePickerFormat(
            yearItemText = { "${it}년" },
            monthItemText = { "${it}월" },
            dayItemText = { "${it}일" }
        ),
        layout = PickerDefaults.datePickerLayout(
            columnOrder = listOf(
                DatePickerColumn.YEAR,
                DatePickerColumn.MONTH,
                DatePickerColumn.DAY
            )
        ),
        semantics = PickerDefaults.datePickerSemantics(
            yearPickerLabel = "연도",
            monthPickerLabel = "월",
            dayPickerLabel = "일",
            previousItemActionLabel = "이전 값 선택",
            nextItemActionLabel = "다음 값 선택"
        )
    )
}

@Composable
fun KoreanTimePicker(state: TimePickerState, modifier: Modifier = Modifier) {
    TimePicker(
        modifier = modifier,
        state = state,
        // 화면 표시: "오후 | 3시 | 30분".
        format = PickerDefaults.timePickerFormat(
            hourItemText = { "${it}시" },
            minuteItemText = { "${it.toString().padStart(2, '0')}분" },
            periodItemText = { period ->
                when (period) {
                    TimePeriod.AM -> "오전"
                    TimePeriod.PM -> "오후"
                }
            }
        ),
        layout = PickerDefaults.timePickerLayout(
            columnOrder = listOf(
                TimePickerColumn.PERIOD,
                TimePickerColumn.HOUR,
                TimePickerColumn.MINUTE
            )
        ),
        semantics = PickerDefaults.timePickerSemantics(
            hourPickerLabel = "시",
            minutePickerLabel = "분",
            periodPickerLabel = "오전 오후",
            previousItemActionLabel = "이전 값 선택",
            nextItemActionLabel = "다음 값 선택"
        )
    )
}
```

위 `YEAR → MONTH → DAY`와 `PERIOD → HOUR → MINUTE` 순서는 라이브러리 기본값과도 같지만, 로케일 레시피에
명시해 두면 코드 리뷰에서 의도가 분명하게 드러납니다.

### 레시피 D: 영어 (`Dec 5, 2026`, `AM` / `PM`)

`MONTH → DAY → YEAR` 순서, 화면에는 3글자 약어 월 이름을 보여주고 스크린 리더에는 전체 월 이름을 읽게 하는
설정, 그리고 분 뒤에 `AM` / `PM`을 두는 배치입니다.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.kezlab.compose.pickers.DatePickerColumn
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.TimePickerColumn
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.DatePickerState
import io.github.kezlab.compose.pickers.time.TimePeriod
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.TimePickerState

private val MonthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

@Composable
fun EnglishDatePicker(state: DatePickerState, modifier: Modifier = Modifier) {
    DatePicker(
        modifier = modifier,
        state = state,
        // 화면 표시: "Dec | 5, | 2026". 쉼표는 시각적 장식이므로 일(day) 음성 설명에서는 빼고,
        // 월(month)은 약어 대신 전체 이름을 읽도록 itemContentDescription을 따로 지정합니다.
        format = PickerDefaults.datePickerFormat(
            monthItemText = { MonthNames[it - 1].take(3) },
            monthItemContentDescription = { MonthNames[it - 1] },
            dayItemText = { "$it," },
            dayItemContentDescription = { it.toString() }
        ),
        layout = PickerDefaults.datePickerLayout(
            yearWeight = 1f,
            monthWeight = 1f,
            dayWeight = 0.7f,
            columnOrder = listOf(
                DatePickerColumn.MONTH,
                DatePickerColumn.DAY,
                DatePickerColumn.YEAR
            )
        ),
        semantics = PickerDefaults.datePickerSemantics(
            yearPickerLabel = "Year",
            monthPickerLabel = "Month",
            dayPickerLabel = "Day",
            previousItemActionLabel = "Select previous value",
            nextItemActionLabel = "Select next value"
        )
    )
}

@Composable
fun EnglishTimePicker(state: TimePickerState, modifier: Modifier = Modifier) {
    TimePicker(
        modifier = modifier,
        state = state,
        // 화면 표시: "3 | 30 | PM". periodItemText를 명시해 표시 텍스트가 enum 이름에
        // 암묵적으로 의존하지 않도록 분리합니다.
        format = PickerDefaults.timePickerFormat(
            hourItemText = { it.toString() },
            minuteItemText = { it.toString().padStart(2, '0') },
            periodItemText = { period ->
                when (period) {
                    TimePeriod.AM -> "AM"
                    TimePeriod.PM -> "PM"
                }
            }
        ),
        layout = PickerDefaults.timePickerLayout(
            columnOrder = listOf(
                TimePickerColumn.HOUR,
                TimePickerColumn.MINUTE,
                TimePickerColumn.PERIOD
            )
        ),
        semantics = PickerDefaults.timePickerSemantics(
            hourPickerLabel = "Hour",
            minutePickerLabel = "Minute",
            periodPickerLabel = "AM or PM",
            previousItemActionLabel = "Select previous value",
            nextItemActionLabel = "Select next value"
        )
    )
}
```

### 런타임 로케일에 따라 레시피 선택하기

포맷·레이아웃·시맨틱스는 일반 값 객체이므로 앱이 사용 중인 로케일 소스에 따라 분기해 적용할 수 있습니다.
위 컴포저블들은 state를 파라미터로 받기 때문에 로케일이 바뀌어도 선택 값은 초기화되지 않고 휠의 표시와
라벨만 갱신됩니다.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.intl.Locale
import io.github.kezlab.compose.pickers.date.DatePickerState

@Composable
fun LocalizedDatePicker(state: DatePickerState, modifier: Modifier = Modifier) {
    when (Locale.current.language) {
        "ko" -> KoreanDatePicker(state, modifier)
        else -> EnglishDatePicker(state, modifier)
    }
}
```

### 두 레시피 함께 쓰기

바텀 시트나 다이얼로그 레시피 안의 `DatePicker(state = draftState)`를
`LocalizedDatePicker(state = draftState)`로(또는 `TimePicker(state = draftState)`를
`KoreanTimePicker(state = draftState)`로) 바꾸기만 하면 됩니다. 확정/임시 상태 분리 계약은 그대로 유지됩니다.

## 관련 문서

- [README: 사용법](../../README_KO.md#사용법) 및 [API 레퍼런스](../../README_KO.md#api-레퍼런스)
- [다른 Compose 휠 피커와 비교](comparison.md)
- [Date and time picker contract](../product/date-time-picker-contract.md)
