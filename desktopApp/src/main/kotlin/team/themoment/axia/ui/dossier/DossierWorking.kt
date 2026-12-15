package team.themoment.axia.ui.dossier

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import team.themoment.axia.theme.DossierColors
import team.themoment.axia.theme.DossierType
import kotlin.math.floor

private const val TALLY_CYCLE_MILLIS = 3200
private const val TALLY_HOLD = 0.25f
private val MarkSpacing = 5.dp
private val GroupGap = 12.dp
private val MarkHeight = 16.dp
private val Overhang = 3.dp

/** 끝날 때까지 닫을 수 없는 작업 서류. 타자기로 친 작업명 아래에 장부식 집계 표시가 그어진다. */
@Composable
internal fun WorkingDossier(
    label: String,
    detail: String? = null,
) {
    Dialog(
        onDismissRequest = {},
        properties =
            DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
                scrimColor = DossierColors.desk.copy(alpha = 0.72f),
            ),
    ) {
        DossierPanel("처리 중", modifier = Modifier.width(360.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(label, style = DossierType.title(17.sp), color = DossierColors.ink)
                TypewriterCaret()
            }
            if (detail != null) {
                Text(
                    detail,
                    modifier = Modifier.padding(top = 6.dp),
                    style = DossierType.number(13.sp, weight = FontWeight.Normal),
                    color = DossierColors.inkMuted,
                )
            }
            Spacer(Modifier.height(14.dp))
            TallyProgress(progress = null)
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun TypewriterCaret() {
    val blink by rememberInfiniteTransition().animateFloat(0f, 1f, infiniteRepeatable(tween(1000, easing = LinearEasing)))
    Text(
        "_",
        modifier = Modifier.padding(start = 2.dp).alpha(if (blink < 0.55f) 1f else 0f),
        style = DossierType.title(17.sp),
        color = DossierColors.ink,
    )
}

/**
 * 다섯 획마다 사선으로 묶는 집계 표시. 주어진 너비를 묶음으로 채운다.
 * [progress]가 있으면 그만큼 긋고, null이면 한 획씩 끝까지 그은 뒤 잠시 두었다가 새 칸에서 다시 센다.
 */
@Composable
internal fun TallyProgress(
    progress: Float?,
    modifier: Modifier = Modifier,
) {
    val share =
        if (progress != null) {
            progress.coerceIn(0f, 1f)
        } else {
            val tick by rememberInfiniteTransition().animateFloat(
                0f,
                1f + TALLY_HOLD,
                infiniteRepeatable(tween(TALLY_CYCLE_MILLIS, easing = LinearEasing)),
            )
            tick.coerceAtMost(1f)
        }
    Canvas(modifier.fillMaxWidth().height(MarkHeight + 6.dp)) {
        val ruleY = size.height - 1.dp.toPx()
        drawLine(DossierColors.blueInk.copy(alpha = 0.35f), Offset(0f, ruleY), Offset(size.width, ruleY), 1.dp.toPx())
        val groupWidth = MarkSpacing.toPx() * 3
        val groups = floor((size.width - Overhang.toPx() * 2 + GroupGap.toPx()) / (groupWidth + GroupGap.toPx())).toInt().coerceAtLeast(1)
        val marks = groups * 5
        val drawn = share * marks
        val full = floor(drawn).toInt()
        for (mark in 0 until minOf(full + 1, marks)) {
            val fraction = if (mark < full) 1f else drawn - full
            if (fraction > 0f) drawMark(mark, fraction, groupWidth)
        }
    }
}

/** 손으로 그은 듯 획마다 조금씩 어긋나게 둔다. 어긋남은 획 번호로 정해서 다시 그려도 같다. */
private fun DrawScope.drawMark(
    mark: Int,
    fraction: Float,
    groupWidth: Float,
) {
    val group = mark / 5
    val stroke = mark % 5
    val left = Overhang.toPx() + group * (groupWidth + GroupGap.toPx())
    val top = 2.dp.toPx() + ((mark * 53) % 5 - 2) * 0.3f.dp.toPx()
    val bottom = top + MarkHeight.toPx()
    val jitter = ((mark * 37) % 7 - 3) * 0.25f.dp.toPx()
    val (start, end) =
        if (stroke < 4) {
            val x = left + stroke * MarkSpacing.toPx() + jitter
            Offset(x + jitter * 0.6f, top) to Offset(x, bottom)
        } else {
            Offset(left - Overhang.toPx(), bottom - 3.dp.toPx()) to Offset(left + groupWidth + Overhang.toPx(), top + 3.dp.toPx() + jitter)
        }
    drawLine(
        color = DossierColors.ink.copy(alpha = 0.86f),
        start = start,
        end = start + (end - start) * fraction,
        strokeWidth = 1.7f.dp.toPx(),
        cap = StrokeCap.Round,
    )
}
