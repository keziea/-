package com.zhuri.daybyday.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhuri.daybyday.model.DiaryEntry
import com.zhuri.daybyday.model.Task
import com.zhuri.daybyday.model.compareTasks
import com.zhuri.daybyday.ui.components.DayMark
import com.zhuri.daybyday.ui.components.EmptyState
import com.zhuri.daybyday.ui.components.IconChevron
import com.zhuri.daybyday.ui.components.MonthGrid
import com.zhuri.daybyday.ui.components.SectionLabel
import com.zhuri.daybyday.ui.components.TaskRow
import com.zhuri.daybyday.ui.components.TextAction
import com.zhuri.daybyday.ui.components.WeekHeader
import com.zhuri.daybyday.ui.theme.Zhuri
import com.zhuri.daybyday.ui.theme.noteTint
import com.zhuri.daybyday.util.dateShort
import com.zhuri.daybyday.util.dayLabel
import com.zhuri.daybyday.util.doneKey
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val TIME_FMT = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun CalendarScreen(
    tasks: List<Task>,
    done: Set<String>,
    entries: List<DiaryEntry>,
    categories: List<String>,
    selected: LocalDate,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit,
    onToggle: (Task) -> Unit,
    onOpenTask: (Task) -> Unit,
    onOpenDiary: (DiaryEntry) -> Unit,
    onAdd: () -> Unit,
    onAddDiary: (LocalDate) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = Zhuri.colors
    var cursor by remember { mutableStateOf(YearMonth.from(today)) }
    val switchMonth = remember { mutableStateOf(0) }

    val marks: Map<LocalDate, DayMark> = remember(tasks, done, cursor) {
        val year = cursor.year
        val month = cursor.monthValue
        val firstOfMonth = LocalDate.of(year, month, 1)
        val gridStart = firstOfMonth.minusDays((firstOfMonth.dayOfWeek.value - 1).toLong())
        val map = HashMap<LocalDate, DayMark>(48)
        for (i in 0 until 42) {
            val d = gridStart.plusDays(i.toLong())
            val list = tasks.filter { it.occursOn(d) }
            map[d] = if (list.isEmpty()) {
                DayMark()
            } else {
                DayMark(
                    count = list.size,
                    allDone = list.all { doneKey(it.id, d) in done }
                )
            }
        }
        map
    }
    val markFor = remember(marks) {
        { d: LocalDate -> marks[d] ?: DayMark() }
    }

    // 选中日清单：待办在前、已完成在后，与今日页同一套排序
    val dayTasks = remember(tasks, done, selected) {
        tasks.filter { it.occursOn(selected) }
            .sortedWith(
                Comparator { a, b ->
                    compareTasks(
                        a,
                        b,
                        doneKey(a.id, selected) in done,
                        doneKey(b.id, selected) in done
                    )
                }
            )
    }
    val doneCount = remember(dayTasks, done, selected) {
        dayTasks.count { doneKey(it.id, selected) in done }
    }
    val dayNotes = remember(entries, selected) {
        entries.filter { it.date == selected }.sortedByDescending { it.createdAt }
    }
    val showToday = YearMonth.from(selected) != YearMonth.from(today) || selected != today
    val monthTitle = "${cursor.year}年${cursor.monthValue}月"

    fun shiftMonth(delta: Long) {
        switchMonth.value = delta.toInt()
        cursor = cursor.plusMonths(delta)
    }

    fun goToday() {
        val todayMonth = YearMonth.from(today)
        if (cursor != todayMonth) {
            switchMonth.value = if (cursor < todayMonth) 1 else -1
            cursor = todayMonth
        }
        onSelect(today)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            item(key = "cal_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .padding(top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { goToday() }
                            )
                    ) {
                        Text(
                            text = "月历",
                            style = Zhuri.type.label,
                            color = colors.ink3
                        )
                        Spacer(Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = monthTitle,
                                style = Zhuri.type.h1,
                                color = colors.ink,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showToday,
                            enter = fadeIn(tween(160)),
                            exit = fadeOut(tween(120))
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.accentSoft)
                                    .clickable(onClick = { goToday() })
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "回到今天",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.accentInk,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    MonthNavButton(
                        pointsLeft = true,
                        onClick = { shiftMonth(-1) }
                    )
                    Spacer(Modifier.width(8.dp))
                    MonthNavButton(
                        pointsLeft = false,
                        onClick = { shiftMonth(1) }
                    )
                }
            }

            item(key = "cal_grid") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    WeekHeader(modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp))
                    AnimatedContent(
                        targetState = cursor,
                        transitionSpec = {
                            val dir = if (switchMonth.value >= 0) 1 else -1
                            (fadeIn(tween(180)) + slideInHorizontally(
                                animationSpec = tween(220),
                                initialOffsetX = { it / 14 * dir }
                            )) togetherWith (fadeOut(tween(120)) + slideOutHorizontally(
                                animationSpec = tween(160),
                                targetOffsetX = { -it / 14 * dir }
                            ))
                        },
                        label = "month"
                    ) { ym ->
                        MonthGrid(
                            year = ym.year,
                            month = ym.monthValue,
                            selected = selected,
                            today = today,
                            markFor = markFor,
                            onSelect = onSelect
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp)
                            .height(1.dp)
                            .background(colors.line)
                    )
                }
            }

            item(key = "cal_day_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .padding(top = 18.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dateShort(selected),
                            style = Zhuri.type.body,
                            color = colors.ink
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${dayLabel(selected, today)} · ${dayTasks.size} 件日程 · ${dayNotes.size} 篇笔记",
                            fontSize = 11.sp,
                            color = colors.ink3
                        )
                    }
                    TextAction(
                        text = "添加日程",
                        onClick = onAdd,
                        color = colors.accentInk
                    )
                }
            }

            if (dayTasks.isEmpty() && dayNotes.isEmpty()) {
                item(key = "cal_empty") {
                    EmptyState(
                        title = "${dateShort(selected)}还没有记录",
                        subtitle = "安排一件事，或者给这一天留一段文字",
                        actionText = "添加日程",
                        onAction = onAdd,
                        modifier = Modifier.padding(top = 30.dp, bottom = 20.dp)
                    )
                }
            }

            // ---- 日程：直接铺开，不再折叠 ----
            if (dayTasks.isNotEmpty()) {
                item(key = "cal_tasks_header") {
                    SectionLabel(
                        text = "日程",
                        dotColor = colors.accent,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "完成 $doneCount / ${dayTasks.size}",
                            fontSize = 11.sp,
                            color = if (doneCount == dayTasks.size) colors.accentInk else colors.ink3,
                            fontWeight = if (doneCount == dayTasks.size) FontWeight.Medium else FontWeight.Normal
                        )
                    }
                }
                items(dayTasks.size, key = { "cal_task_${dayTasks[it].id}" }) { index ->
                    val task = dayTasks[index]
                    TaskRow(
                        task = task,
                        done = doneKey(task.id, selected) in done,
                        onClick = { onOpenTask(task) },
                        onToggle = { onToggle(task) },
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp)
                    )
                }
            }

            // ---- 笔记：直接铺开，不再折叠 ----
            if (dayNotes.isNotEmpty()) {
                item(key = "cal_notes_header") {
                    SectionLabel(
                        text = "笔记",
                        dotColor = colors.note,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "${dayNotes.size} 篇",
                            fontSize = 11.sp,
                            color = colors.ink3
                        )
                        Spacer(Modifier.width(10.dp))
                        TextAction(
                            text = "写一条",
                            onClick = { onAddDiary(selected) },
                            color = colors.note
                        )
                    }
                }
                items(dayNotes.size, key = { "cal_note_${dayNotes[it].id}" }) { index ->
                    DayNoteCard(
                        entry = dayNotes[index],
                        onClick = { onOpenDiary(dayNotes[index]) },
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthNavButton(
    pointsLeft: Boolean,
    onClick: () -> Unit
) {
    val colors = Zhuri.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 700f),
        label = "navBtn"
    )
    Box(
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(colors.surface)
            .border(1.dp, colors.line, CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        IconChevron(
            color = colors.ink2,
            direction = if (pointsLeft) -1 else 1,
            modifier = Modifier.size(12.dp),
            stroke = 1.8.dp
        )
    }
}

/** 日历选中日里的单条笔记卡：分类色点 + 标题 + 摘要 + 时间字数。点开即编辑。 */
@Composable
private fun DayNoteCard(
    entry: DiaryEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Zhuri.colors
    val shape = RoundedCornerShape(20.dp)
    val tint = noteTint(entry.category)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.line, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(tint)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = entry.category,
                fontSize = 11.sp,
                color = colors.ink2
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${entry.createdAt.asTime()} · ${entry.wordCount} 字",
                style = Zhuri.type.caption,
                color = colors.ink3
            )
        }
        if (entry.title.isNotBlank()) {
            Spacer(Modifier.height(7.dp))
            Text(
                text = entry.title,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                fontSize = 17.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = entry.content,
                style = Zhuri.type.bodySm,
                color = colors.ink2,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Spacer(Modifier.height(7.dp))
            Text(
                text = entry.content,
                style = Zhuri.type.reading,
                color = colors.ink,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun Long.asTime(): String =
    java.time.Instant.ofEpochMilli(this)
        .atZone(java.time.ZoneId.systemDefault())
        .format(TIME_FMT)