package works.penguin.floatcard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import java.util.Locale

private val accents = listOf(Color(0xFF6DE3CB), Color(0xFFB5ADFF), Color(0xFFFFBD89))
private val ink = Color(0xFF101626)
private val muted = Color(0xFFB6C2D8)
private val titles = listOf("专注计时", "任务清单", "随手笔记")

@Composable
fun Desk(board: Board) {
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Brush.linearGradient(
            listOf(Color(0xFF193848), Color(0xFF101626), Color(0xFF2D2341))
        )).safeDrawingPadding()
    ) {
        val wide = maxWidth >= 1020.dp && maxHeight >= 540.dp
        Column(Modifier.align(Alignment.Center).widthIn(max = 1400.dp).fillMaxSize()
            .verticalScroll(rememberScrollState()).padding(if (wide) 30.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(32.dp)) {
                    accents.reversed().forEachIndexed { i, color ->
                        drawLine(color, Offset(4.dp.toPx(), (24-i*8).dp.toPx()),
                            Offset(26.dp.toPx(), (24-i*8).dp.toPx()), 5.dp.toPx(), StrokeCap.Round)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text("浮卡空间", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                Spacer(Modifier.width(12.dp))
                Text("FLOATCARD   /   SPACE", color = muted, fontSize = 12.sp, letterSpacing = 2.sp)
            }
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    repeat(3) { Panel(board, it, Modifier.weight(1f).height(490.dp)) }
                }
            } else {
                repeat(3) { Panel(board, it, Modifier.fillMaxWidth().height(480.dp)) }
            }
        }
    }
}

@Composable
fun Panel(board: Board, index: Int, modifier: Modifier, open: ((String) -> Unit)? = null) {
    val tone = accents[index]
    val shape = RoundedCornerShape(32.dp)
    MaterialTheme(colorScheme = darkColorScheme(primary = tone, onPrimary = ink, onSurface = Color.White)) {
        Column(modifier.clip(shape).background(Color(0xFF1C2537))
            .background(Brush.verticalGradient(listOf(tone.copy(alpha = .09f), Color.Transparent)))
            .border(1.dp, tone.copy(alpha = .28f), shape).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("0${index + 1}", color = tone, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(12.dp))
                Text(titles[index], color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(when (index) {
                    0 -> "FOCUS"
                    1 -> "${board.tasks.count { it.done }} / ${board.tasks.size}"
                    else -> "本地保存"
                }, color = tone, fontSize = 13.sp)
            }
            HorizontalDivider(color = Color.White.copy(alpha = .12f))
            when (index) {
                0 -> Timer(board)
                1 -> Tasks(board)
                else -> Notes(board)
            }
            if (open != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    OutlinedButton({ open("tasks") }) { Text("打开任务窗") }
                    OutlinedButton({ open("notes") }) { Text("打开笔记窗") }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.Timer(board: Board) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(board.deadline) {
        do {
            now = System.currentTimeMillis()
            delay(250)
        } while (board.deadline > now)
    }
    val left = board.remaining(now)
    val seconds = (left + 999) / 1000
    val running = board.deadline > now
    val tone = accents.first()
    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.aspectRatio(1f).padding(6.dp)) {
            val ring = Stroke(8.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(tone.copy(alpha = .13f), style = ring)
            drawArc(tone, -90f, 360f * (left / (board.minutes * 60000f)).coerceIn(0f, 1f),
                false, style = ring)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60),
                color = Color.White, fontWeight = FontWeight.Medium, fontSize = 43.sp)
            Text(when {
                left == 0L -> "本轮完成"
                running -> "专注中"
                left < board.minutes * 60000L -> "已暂停"
                else -> "准备就绪"
            }, color = tone, fontSize = 14.sp)
        }
    }
    Text(board.tasks.firstOrNull { !it.done }?.let { "当前  ·  ${it.title}" } ?: "添加任务，开始专注",
        color = muted, modifier = Modifier.align(Alignment.CenterHorizontally),
        maxLines = 1, overflow = TextOverflow.Ellipsis)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        listOf(5, 15, 25).forEach { n ->
            FilterChip(board.minutes == n, { board.reset(n) }, { Text("$n 分") }, enabled = !running)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button({ board.toggle() }, Modifier.weight(1f).height(50.dp)) {
            Text(if (running) "暂停" else if (left == 0L) "再来一轮" else if (left < board.minutes * 60000L) "继续" else "开始专注")
        }
        OutlinedButton({ board.reset() }, Modifier.height(50.dp)) { Text("重置") }
    }
}

@Composable
private fun ColumnScope.Tasks(board: Board) {
    var draft by rememberSaveable { mutableStateOf("") }
    val tasks = board.tasks
    LinearProgressIndicator(progress = { tasks.count { it.done }.toFloat() / tasks.size.coerceAtLeast(1) },
        modifier = Modifier.fillMaxWidth())
    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
        if (tasks.isEmpty()) Text("从一件小事开始。\n首个未完成的任务会出现在计时卡。", color = muted, lineHeight = 26.sp)
        tasks.forEachIndexed { i, task ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(task.done, { checked ->
                    board.update(tasks.toMutableList().apply { set(i, task.copy(done = checked)) })
                })
                Text(task.title, Modifier.weight(1f), color = if (task.done) muted else Color.White,
                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None)
                TextButton({ board.update(tasks.filterIndexed { j, _ -> j != i }) }) { Text("移除") }
            }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(draft, { draft = it.take(100) }, Modifier.weight(1f),
            singleLine = true, placeholder = { Text("新任务") }, shape = RoundedCornerShape(16.dp))
        Button({
            board.update(tasks + Task(draft.trim()))
            draft = ""
        }, enabled = draft.isNotBlank(), modifier = Modifier.height(50.dp)) { Text("添加") }
    }
}

@Composable
private fun ColumnScope.Notes(board: Board) {
    OutlinedTextField(board.note, { board.write(it.take(4000)) }, Modifier.weight(1f).fillMaxWidth(),
        placeholder = { Text("记下此刻的想法…") }, shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = muted.copy(alpha = .35f)))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("${board.note.length} / 4000", Modifier.weight(1f), color = muted)
        val line = board.note.lineSequence().lastOrNull { it.isNotBlank() }?.trim().orEmpty()
        TextButton({
            board.update(board.tasks + Task(line))
        }, enabled = line.isNotEmpty() && board.tasks.none { it.title == line }) {
            Text("末行转任务  ↗")
        }
    }
}
