package team.themoment.axia.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import team.themoment.axia.theme.DossierColors
import team.themoment.axia.theme.DossierType
import team.themoment.axia.ui.dossier.DossierPanel
import team.themoment.axia.ui.dossier.PaperTag
import team.themoment.axia.ui.dossier.TallyProgress
import team.themoment.axia.ui.dossier.WorkingDossier
import kotlin.math.roundToInt

@Composable
fun UpdateNotice(
    state: UpdateState,
    onInstall: (ReleaseInstaller) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        UpdateState.None -> {
            return
        }

        is UpdateState.Available -> {
            NoticeDossier(modifier) {
                NoticeHeadline("새 버전 ${state.installer.version}")
                NoticeBody("업데이트하면 앱이 잠시 종료되었다가 새 버전으로 다시 실행됩니다.")
                NoticeActions(
                    confirmLabel = "업데이트",
                    dismissLabel = "나중에",
                    onConfirm = { onInstall(state.installer) },
                    onDismiss = onDismiss,
                )
            }
        }

        is UpdateState.Downloading -> {
            NoticeDossier(modifier) {
                NoticeHeadline("새 버전 ${state.installer.version} 내려받는 중")
                Spacer(Modifier.height(10.dp))
                TallyProgress(progress = state.progress)
                Text(
                    text = "${(state.progress * 100).roundToInt()}%",
                    modifier = Modifier.align(Alignment.End).padding(top = 4.dp),
                    style = DossierType.number(12.sp),
                    color = DossierColors.inkMuted,
                )
            }
        }

        UpdateState.Installing -> {
            WorkingDossier("업데이트 준비 중", detail = "진행 중인 캠페인을 저장한 뒤 게임을 다시 시작합니다.")
        }

        is UpdateState.Failed -> {
            NoticeDossier(modifier) {
                NoticeHeadline("업데이트 실패", color = DossierColors.stamp)
                NoticeBody(state.reason)
                NoticeActions(
                    confirmLabel = "다시 시도",
                    dismissLabel = "닫기",
                    onConfirm = { onInstall(state.installer) },
                    onDismiss = onDismiss,
                )
            }
        }
    }
}

@Composable
private fun NoticeDossier(
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    DossierPanel("업데이트", modifier = modifier.width(320.dp), content = content)
}

@Composable
private fun NoticeHeadline(
    text: String,
    color: Color = DossierColors.ink,
) {
    Text(text = text, style = DossierType.title(15.sp), color = color)
}

@Composable
private fun NoticeBody(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 6.dp),
        style = DossierType.number(13.sp, weight = FontWeight.Normal),
        color = DossierColors.inkMuted,
    )
}

@Composable
private fun NoticeActions(
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
    ) {
        PaperTag(dismissLabel, onClick = onDismiss)
        PaperTag(confirmLabel, selected = true, onClick = onConfirm)
    }
}
