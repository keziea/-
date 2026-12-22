package com.zhuri.daybyday.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhuri.daybyday.model.Task
import com.zhuri.daybyday.model.TaskOutcome
import com.zhuri.daybyday.ui.theme.Zhuri

/**
 * 任务行。规格见 docs/03 6.1：20dp 圆角、surface 底 + 1dp 描边、内边距 16/14。
 * 有时间的任务把时间收进右上角的小胶囊，元信息行只留重复说明，扫一眼更快。
 */
@Composable
fun TaskRow(
    task: Task,
    done: Boolean,
    outcome: TaskOutcome? = null,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Zhuri.colors
    val shape = RoundedCornerShape(20.dp)

    // 直接取色：列表里每行少三条动画，滚动与勾选更轻；勾选圆仍保留动效
    val background = if (done) colors.surfaceAlt else colors.surface
    val borderColor = if (done) Color.Transparent else colors.line
    val titleColor = if (done) colors.ink3 else colors.ink

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(start = 6.dp, end = 16.dp),
        verticalAlignment = Alignment.Top
    ) {
        CheckCircle(
            checked = done,
            onToggle = onToggle,
            modifier = Modifier.padding(top = 6.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 14.dp, bottom = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = task.title,
                    style = Zhuri.type.body,
                    color = titleColor,
                    textDecoration = if (done) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!task.time.isNullOrBlank()) {
                    Spacer(Modifier.padding(start = 8.dp))
                    Box(
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (done) colors.surface else colors.accentSoft)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = task.time ?: "",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (done) colors.ink3 else colors.accentInk,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            if (task.note.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = task.note,
                    style = Zhuri.type.bodySm,
                    color = if (done) colors.ink3 else colors.ink2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val repeatText = task.repeatLabel()
            if (repeatText.isNotEmpty()) {
                Spacer(Modifier.height(7.dp))
                Text(
                    text = repeatText,
                    style = Zhuri.type.caption,
                    color = colors.ink3
                )
            }
            if (outcome == TaskOutcome.FAILED) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "未完成 · 点左侧圆圈补记为成功",
                    fontSize = 10.sp,
                    color = colors.accent
                )
            } else if (outcome == TaskOutcome.SUCCESS) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "成功",
                    fontSize = 10.sp,
                    color = colors.ink3
                )
            }
        }
    }
}