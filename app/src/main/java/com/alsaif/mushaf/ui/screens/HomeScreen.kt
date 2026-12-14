package com.alsaif.mushaf.ui.screens

import com.alsaif.mushaf.tr
import com.alsaif.mushaf.num

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alsaif.mushaf.MushafViewModel
import com.alsaif.mushaf.Screen
import com.alsaif.mushaf.Tab
import com.alsaif.mushaf.data.Arabic
import com.alsaif.mushaf.data.QuranData
import com.alsaif.mushaf.ui.theme.AppFonts
import com.alsaif.mushaf.ui.theme.Black
import com.alsaif.mushaf.ui.theme.Gold
import com.alsaif.mushaf.ui.theme.GoldBorder
import com.alsaif.mushaf.ui.theme.GoldDivider
import com.alsaif.mushaf.ui.theme.GoldGradient
import com.alsaif.mushaf.ui.theme.GoldLight
import com.alsaif.mushaf.ui.theme.HeaderGradient
import com.alsaif.mushaf.ui.theme.HeaderGreen
import com.alsaif.mushaf.ui.theme.OnAccent
import com.alsaif.mushaf.ui.theme.Ink
import com.alsaif.mushaf.ui.theme.Line
import com.alsaif.mushaf.ui.theme.Muted
import com.alsaif.mushaf.ui.theme.MushafLogo
import com.alsaif.mushaf.ui.theme.Surface
import com.alsaif.mushaf.ui.theme.Surface2
import java.time.LocalDate

@Composable
fun HomeScreen(vm: MushafViewModel, data: QuranData, open: (Screen) -> Unit, onTab: (Tab) -> Unit) {
    val last = data.firstAyahOnPage(vm.lastPage)
    // آية اليوم: تتغيّر يومياً
    val daily = remember(data) {
        val day = LocalDate.now().toEpochDay()
        data.ayahs[(day * 7919 % data.ayahs.size).toInt()]
    }

    Column(Modifier.fillMaxSize().background(Black)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            // الترويسة
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)).background(HeaderGradient)
                    .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.fillMaxWidth()) {
                    MushafLogo(Modifier.size(120.dp).align(Alignment.Center))
                    // زر الألوان مع كتابة واضحة
                    Row(
                        Modifier.align(Alignment.TopStart).clip(RoundedCornerShape(20.dp))
                            .background(OnAccent.copy(alpha = 0.15f))
                            .border(1.dp, OnAccent.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                            .clickable { open(Screen.Settings) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.Palette, null, tint = OnAccent, modifier = Modifier.size(20.dp))
                        Text(tr("الألوان", "রং"), color = OnAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", fontFamily = AppFonts.quran, color = OnAccent, fontSize = 22.sp)
                Spacer(Modifier.height(2.dp))
                Row(
                    Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(25.dp)).background(OnAccent)
                        .clickable { open(Screen.Search) }.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Filled.Search, null, tint = Gold)
                    Text(tr("ابحث عن سورة أو آية", "সূরা বা আয়াত খুঁজুন"), color = Muted, fontSize = 15.sp)
                }
            }

            // متابعة القراءة
            Column(
                Modifier.padding(horizontal = 20.dp, vertical = 8.dp).fillMaxWidth()
                    .luxCard().clickable { open(Screen.Reader(vm.lastPage)) }.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tr("متابعة القراءة", "পড়া চালিয়ে যান"), color = Gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(tr("صفحة ${num(vm.lastPage)} من ${num(data.pageCount)}", "পৃষ্ঠা ${num(vm.lastPage)} / ${num(data.pageCount)}"), color = Muted, fontSize = 12.sp)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("سورة ", "সূরা ") + data.surah(last.surah).name, fontFamily = AppFonts.quran, fontSize = 24.sp, color = Ink)
                        Text(tr("الآية ${num(last.numberInSurah)} · الجزء ${num(last.juz)}", "আয়াত ${num(last.numberInSurah)} · পারা ${num(last.juz)}"), fontSize = 13.sp, color = Muted)
                    }
                    Box(
                        Modifier.clip(RoundedCornerShape(14.dp)).background(GoldGradient)
                            .padding(horizontal = 22.dp, vertical = 12.dp),
                    ) { Text(tr("متابعة", "চালিয়ে যান"), color = OnAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                }
                Bar(vm.lastPage / data.pageCount.toFloat())
            }

            // اختصارات
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                QuickAction(Icons.AutoMirrored.Filled.List, tr("الفهرس", "সূচি")) { onTab(Tab.Index) }
                QuickAction(Icons.Filled.Headphones, tr("الاستماع", "শুনুন")) { onTab(Tab.Player) }
                QuickAction(Icons.Filled.Bookmark, tr("العلامات", "বুকমার্ক")) { onTab(Tab.Bookmarks) }
                QuickAction(Icons.AutoMirrored.Filled.MenuBook, tr("الأجزاء", "পারা")) { open(Screen.Index(1)) }
            }

            // آية اليوم
            Column(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().luxCard(24).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(tr("✦  آية اليوم  ✦", "✦  আজকের আয়াত  ✦"), color = Gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    daily.text, fontFamily = AppFonts.quran, fontSize = 23.sp, lineHeight = 46.sp,
                    color = Ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
                GoldDivider(Modifier.fillMaxWidth().height(10.dp).padding(horizontal = 50.dp))
                Text(
                    tr("سورة ${data.surah(daily.surah).name} · الآية ${num(daily.numberInSurah)}", "সূরা ${data.surah(daily.surah).name} · আয়াত ${num(daily.numberInSurah)}"),
                    color = Muted, fontSize = 12.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        Modifier.clip(RoundedCornerShape(20.dp)).background(GoldGradient)
                            .clickable { vm.playSingle(daily.surah, daily.numberInSurah) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.PlayArrow, null, tint = OnAccent, modifier = Modifier.size(18.dp))
                        Text(tr("استمع", "শুনুন"), color = OnAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        Modifier.clip(RoundedCornerShape(20.dp)).border(1.dp, Gold, RoundedCornerShape(20.dp))
                            .clickable { open(Screen.Reader(daily.page)) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) { Text(tr("افتح الصفحة", "পৃষ্ঠা খুলুন"), color = Gold, fontSize = 13.sp) }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        BottomNav(Tab.Home, onTab)
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier.size(62.dp).clip(CircleShape).background(Surface)
                .border(1.dp, GoldBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(26.dp))
        }
        Text(label, fontSize = 13.sp, color = Ink)
    }
}
