package ir.unofficial.eitaaplus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EitaaDigestReaderScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    showBack: Boolean,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onUpdate: (CoreSnapshot) -> Unit,
) {
    val sepiaOn = snapshot.prefs.readingSepia
    val readerBg = if (sepiaOn) Color(0xFFF3EBD9) else palette.bg
    val cardBg = if (sepiaOn) Color(0xFFFBF6EA) else palette.surface
    val ink = if (sepiaOn) Color(0xFF2B2118) else palette.textPrimary
    val muted = if (sepiaOn) Color(0xFF726150) else palette.textMuted

    val keywords = snapshot.privacy.mutedKeywords
    val allChannelPosts = remember(snapshot.dialogs) {
        snapshot.dialogs.filter { it.category == "channel" }.flatMap { d -> d.messages.map { m -> d to m } }
    }
    val visiblePosts = remember(allChannelPosts, keywords) {
        allChannelPosts.filter { (_, m) -> keywords.none { kw -> m.text.contains(kw, ignoreCase = true) } }
    }
    val filteredOut = allChannelPosts.size - visiblePosts.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(readerBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBg)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = ink)
                }
            }
            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = palette.accent)
            Column(modifier = Modifier.weight(1f)) {
                Text("خبرخوان و جمع‌بندی کانال‌ها", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = ink)
                Text(
                    if (filteredOut > 0) "$filteredOut تبلیغ توسط کلیدواژه‌ها مخفی شد" else "مطالعه آرام بدون شلوغی",
                    fontSize = 11.5.sp,
                    color = muted,
                )
            }
            Surface(
                color = if (sepiaOn) palette.accent else palette.surfaceElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.clickable {
                    onUpdate(NativeBridge.setPrefExt("reading_sepia", (!sepiaOn).toString()))
                },
            ) {
                Text(
                    text = if (sepiaOn) "کاغذی ✓" else "حالت مطالعه",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (sepiaOn) Color.White else ink,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.border)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (visiblePosts.isEmpty()) {
                item {
                    Text("هنوز پستی در کانال‌های ایتا بارگذاری نشده است.", color = muted, fontSize = 13.5.sp)
                }
            }
            items(visiblePosts, key = { "${it.first.id}-${it.second.id}" }) { (dlg, msg) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .border(0.6.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(dlg.title, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = palette.accent, modifier = Modifier.weight(1f))
                        if (dlg.verified) Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.accent, modifier = Modifier.size(15.dp))
                        Text(msg.time, fontSize = 11.sp, color = muted)
                    }
                    Text(
                        msg.text,
                        fontSize = (15f * snapshot.prefs.fontScale).sp,
                        color = ink,
                        lineHeight = (24f * snapshot.prefs.fontScale).sp,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { onOpenChat(dlg.id) }, shape = RoundedCornerShape(10.dp)) {
                            Text("ادامه در کانال", fontSize = 11.5.sp, color = ink)
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { onUpdate(NativeBridge.toggleBookmark(dlg.id, msg.id)) }) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = "نشانک", tint = if (msg.bookmarked) palette.warning else muted)
                        }
                    }
                }
            }
        }
    }
}
