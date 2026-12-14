package com.alsaif.mushaf.ui.screens

import com.alsaif.mushaf.tr
import com.alsaif.mushaf.num

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alsaif.mushaf.MushafViewModel
import com.alsaif.mushaf.audio.PlayState
import com.alsaif.mushaf.data.Arabic
import com.alsaif.mushaf.data.Ayah
import com.alsaif.mushaf.data.QuranData
import com.alsaif.mushaf.ui.theme.AppFonts
import com.alsaif.mushaf.ui.theme.Black
import com.alsaif.mushaf.ui.theme.Gold
import com.alsaif.mushaf.ui.theme.ReaderTheme
import com.alsaif.mushaf.ui.theme.isDark
import com.alsaif.mushaf.ui.theme.tajweedColor

private const val BASMALA = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"

/** تكبير وتصغير الخط بإصبعين بدون ما يتعارض مع التمرير */
private fun Modifier.pinchToZoom(onZoom: (Float) -> Unit, onEnd: () -> Unit): Modifier =
    pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var zoomed = false
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.changes.count { it.pressed } >= 2) {
                    val zoom = event.calculateZoom()
                    if (zoom != 1f) {
                        onZoom(zoom)
                        zoomed = true
                    }
                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                }
            } while (event.changes.any { it.pressed })
            if (zoomed) onEnd()
        }
    }

@Composable
fun ReaderScreen(
    vm: MushafViewModel,
    data: QuranData,
    startPage: Int,
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val pager = rememberPagerState(initialPage = startPage - 1) { data.pageCount }
    val list = rememberLazyListState(initialFirstVisibleItemIndex = startPage - 1)
    val listPage by remember { derivedStateOf { list.firstVisibleItemIndex + 1 } }
    val play by vm.audio.state.collectAsState()
    val continuous = vm.continuous
    val page = if (continuous) listPage else pager.currentPage + 1
    val first = data.firstAyahOnPage(page)
    val theme = vm.readerTheme
    val zoom = Modifier.pinchToZoom(
        onZoom = { z -> vm.changeFontSize(vm.fontSize * z, persist = false) },
        onEnd = { vm.saveFontSize() },
    )

    // قائمة اختيار السورة أو الجزء: 0 = مقفلة، 1 = السور، 2 = الأجزاء
    var picker by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val goToPage: (Int) -> Unit = { target ->
        picker = 0
        scope.launch {
            if (continuous) list.scrollToItem(target - 1) else pager.scrollToPage(target - 1)
        }
    }

    // حفظ آخر صفحة مقروءة
    LaunchedEffect(page) { vm.saveLastPage(page) }

    // تتبّع الآية المتلوّة والانتقال لصفحتها تلقائياً
    LaunchedEffect(play.surah, play.ayah) {
        if (play.surah > 0 && play.playing) {
            val target = data.pageOf(play.surah, play.ayah)
            if (continuous) {
                if (list.layoutInfo.visibleItemsInfo.none { it.index == target - 1 }) list.animateScrollToItem(target - 1)
            } else if (target != pager.currentPage + 1) {
                pager.animateScrollToPage(target - 1)
            }
        }
    }

    Column(Modifier.fillMaxSize().background(Black)) {
        ReaderHeader(
            surah = tr("${Arabic.digits(first.surah)} سُورَةُ ${data.surah(first.surah).name}", "${num(first.surah)} · সূরা ${data.surah(first.surah).name}"),
            juz = tr("الجُزْءُ ${Arabic.digits(first.juz)}", "পারা ${num(first.juz)}"),
            page = num(page),
            theme = theme,
            marked = page in vm.bookmarks,
            onBack = onBack,
            onOpenSettings = onOpenSettings,
            onBookmark = { vm.toggleBookmark(page) },
            onSurahClick = { picker = 1 },
            onJuzClick = { picker = 2 },
        )

        if (picker == 1) {
            JumpPicker(
                title = tr("اختر السورة", "সূরা নির্বাচন করুন"),
                items = data.surahs.map { s ->
                    JumpItem(
                        number = s.number,
                        name = "سُورَةُ ${s.name}",
                        info = tr("${s.revelation} · ${num(s.ayahCount)} آية · صفحة ${num(s.startPage)}", "${s.revelation} · ${num(s.ayahCount)} আয়াত · পৃষ্ঠা ${num(s.startPage)}"),
                        page = s.startPage,
                    )
                },
                selected = first.surah,
                theme = theme,
                onPick = goToPage,
                onDismiss = { picker = 0 },
            )
        }
        if (picker == 2) {
            JumpPicker(
                title = tr("اختر الجزء", "পারা নির্বাচন করুন"),
                items = (1..30).map { j ->
                    val pg = data.juzStartPage(j)
                    val a = data.firstAyahOnPage(pg)
                    JumpItem(
                        number = j,
                        name = tr("الجُزْءُ ${Arabic.digits(j)}", "পারা ${num(j)}"),
                        info = tr("يبدأ من سورة ${data.surah(a.surah).name} · صفحة ${num(pg)}", "সূরা ${data.surah(a.surah).name} থেকে শুরু · পৃষ্ঠা ${num(pg)}"),
                        page = pg,
                    )
                },
                selected = first.juz,
                theme = theme,
                onPick = goToPage,
                onDismiss = { picker = 0 },
            )
        }

        val onTap: (Ayah) -> Unit = { a -> vm.selectAyah(a.surah, a.numberInSurah) }
        val selected = vm.selectedAyah

        if (continuous) {
            // صفحات متتالية: تمرير للأسفل وصفحة بعد صفحة
            LazyColumn(state = list, modifier = Modifier.weight(1f).background(theme.page).then(zoom)) {
                items(count = data.pageCount, key = { it }) { index ->
                    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
                        PageContent(
                            ayahs = data.byPage[index + 1].orEmpty(),
                            data = data, pageNumber = index + 1, play = play, theme = theme,
                            fontSize = vm.fontSize, tajweed = vm.tajweedOn, onAyahTap = onTap, selected = selected,
                    onSurahClick = { picker = 1 },
                        )
                        PageSeparator(index + 1, theme)
                    }
                }
            }
        } else {
            // صفحة صفحة بالسحب من اليمين لليسار
            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f).background(theme.screen).then(zoom),
                beyondViewportPageCount = 1,
            ) { index ->
                MushafPage(
                    ayahs = data.byPage[index + 1].orEmpty(),
                    data = data, pageNumber = index + 1, play = play, theme = theme,
                    fontSize = vm.fontSize, tajweed = vm.tajweedOn, onAyahTap = onTap, selected = selected,
                    onSurahClick = { picker = 1 },
                )
            }
        }

        MiniPlayer(
            state = play,
            data = data,
            reciterName = vm.reciter.name,
            onToggle = { vm.togglePlay(page) },
            onOpen = onOpenPlayer,
            hint = when {
                selected != null && !play.playing -> tr("اضغط ▶ للتشغيل من الآية ${num(selected.second)}", "আয়াত ${num(selected.second)} থেকে শুরু করতে ▶ চাপুন")
                play.surah == 0 -> vm.reciter.name
                else -> null
            },
        )
    }
}

/** فاصل بين الصفحات مع رقم الصفحة */
@Composable
private fun PageSeparator(pageNumber: Int, theme: ReaderTheme) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(theme.lines.takeIf { it.alpha > 0f } ?: theme.accent.copy(alpha = 0.45f)))
        Text(pageNumber.toString(), color = theme.text, fontSize = 26.sp, fontFamily = FontFamily.Serif)
        Box(Modifier.weight(1f).height(1.dp).background(theme.lines.takeIf { it.alpha > 0f } ?: theme.accent.copy(alpha = 0.45f)))
    }
}

/** صفحة بإطار مزدوج (لوضع صفحة صفحة والمعاينة) */
@Composable
fun MushafPage(
    ayahs: List<Ayah>,
    data: QuranData,
    pageNumber: Int,
    play: PlayState,
    theme: ReaderTheme,
    fontSize: Float,
    tajweed: Boolean,
    onAyahTap: (Ayah) -> Unit,
    onSurahClick: (() -> Unit)? = null,
    selected: Pair<Int, Int>? = null,
) {
    Box(Modifier.fillMaxSize().background(theme.page)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PageContent(ayahs, data, pageNumber, play, theme, fontSize, tajweed, onAyahTap, onSurahClick, selected)
            Spacer(Modifier.height(10.dp))
            Text(pageNumber.toString(), color = theme.text, fontSize = 30.sp, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(10.dp))
        }
    }
}

/** محتوى الصفحة: ترويسات السور والبسملة والآيات */
@Composable
fun PageContent(
    ayahs: List<Ayah>,
    data: QuranData,
    pageNumber: Int,
    play: PlayState,
    theme: ReaderTheme,
    fontSize: Float,
    tajweed: Boolean,
    onAyahTap: (Ayah) -> Unit,
    onSurahClick: (() -> Unit)? = null,
    selected: Pair<Int, Int>? = null,
) {
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // نقسّم الصفحة إلى مقاطع: عند بداية كل سورة نضع ترويستها والبسملة
        val blocks = ArrayList<List<Ayah>>()
        var current = ArrayList<Ayah>()
        for (a in ayahs) {
            if (a.numberInSurah == 1 && current.isNotEmpty()) {
                blocks += current; current = ArrayList()
            }
            current += a
        }
        if (current.isNotEmpty()) blocks += current

        for (block in blocks) {
            val head = block.first()
            if (head.numberInSurah == 1) {
                SurahHeader(data.surah(head.surah).name, theme, onSurahClick)
                if (head.surah != 1 && head.surah != 9) {
                    Text(BASMALA, fontFamily = AppFonts.quran, fontSize = fontSize.sp, color = theme.text, textAlign = TextAlign.Center)
                }
            }
            key(head.surah, head.numberInSurah) {
                var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
                Text(
                    text = ayahText(block, play, theme, tajweed, onAyahTap, selected),
                    fontFamily = AppFonts.quran,
                    fontSize = fontSize.sp,
                    lineHeight = (fontSize * 2f).sp,
                    color = theme.text,
                    textAlign = if (pageNumber <= 2) TextAlign.Center else TextAlign.Justify,
                    onTextLayout = { layout = it },
                    modifier = Modifier.fillMaxWidth().drawBehind {
                        // خط رفيع تحت كل سطر مثل صفحات المصحف
                        val l = layout ?: return@drawBehind
                        if (theme.lines.alpha == 0f) return@drawBehind
                        for (i in 0 until l.lineCount) {
                            val y = l.getLineBottom(i)
                            drawLine(theme.lines, Offset(-10.dp.toPx(), y), Offset(size.width + 10.dp.toPx(), y), strokeWidth = 1.5.dp.toPx())
                        }
                    },
                )
            }
        }
    }
}

private fun ayahText(
    block: List<Ayah>,
    play: PlayState,
    theme: ReaderTheme,
    tajweed: Boolean,
    onAyahTap: (Ayah) -> Unit,
    selected: Pair<Int, Int>? = null,
): AnnotatedString = buildAnnotatedString {
    val dark = theme.isDark
    for (a in block) {
        val active = (play.surah == a.surah && play.ayah == a.numberInSurah) ||
            selected == (a.surah to a.numberInSurah)
        withLink(LinkAnnotation.Clickable(tag = "${a.surah}:${a.numberInSurah}") { onAyahTap(a) }) {
            withStyle(SpanStyle(background = if (active) theme.highlight else Color.Transparent)) {
                if (tajweed && a.tajweed.isNotEmpty()) {
                    // تلوين أحكام التجويد
                    var pos = 0
                    for (span in a.tajweed) {
                        if (span.start < pos || span.end > a.display.length) continue
                        append(a.display.substring(pos, span.start))
                        val color = tajweedColor(span.code, dark)
                        if (color != null) {
                            withStyle(SpanStyle(color = color)) { append(a.display.substring(span.start, span.end)) }
                        } else {
                            append(a.display.substring(span.start, span.end))
                        }
                        pos = span.end
                    }
                    append(a.display.substring(pos))
                } else {
                    append(a.display)
                }
                // رقم الآية داخل دائرة (علامة نهاية الآية ۝)
                withStyle(SpanStyle(color = theme.accent)) { append(" \u06DD${Arabic.digits(a.numberInSurah)} ") }
            }
        }
    }
}

@Composable
private fun SurahHeader(name: String, theme: ReaderTheme, onClick: (() -> Unit)? = null) {
    Box(
        Modifier.fillMaxWidth().height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .background(theme.header, RoundedCornerShape(26.dp))
            .border(1.5.dp, theme.headerText.copy(alpha = 0.6f), RoundedCornerShape(26.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text("سُورَةُ $name", fontFamily = AppFonts.quran, fontSize = 22.sp, color = theme.headerText)
    }
}

/** شريط أعلى صفحة المصحف: اسم السورة · رقم الصفحة · الجزء */
@Composable
private fun ReaderHeader(
    surah: String,
    juz: String,
    page: String,
    theme: ReaderTheme,
    marked: Boolean,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onBookmark: () -> Unit,
    onSurahClick: () -> Unit,
    onJuzClick: () -> Unit,
) {
    val ink = theme.headerText
    Row(
        Modifier.fillMaxWidth().background(theme.bar).padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HeaderPill(surah, theme, Modifier.weight(1f), onSurahClick)
        Text(page, color = ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        HeaderPill(juz, theme, Modifier.weight(1f), onJuzClick)
        IconButton(onClick = onBookmark, modifier = Modifier.size(36.dp)) {
            Icon(
                if (marked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                if (marked) tr("إزالة العلامة", "বুকমার্ক সরান") else tr("حفظ علامة", "বুকমার্ক করুন"),
                tint = ink,
            )
        }
        // زر الألوان مع كتابة واضحة
        Column(
            Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenSettings).padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Filled.Palette, null, tint = ink, modifier = Modifier.size(22.dp))
            Text(tr("الألوان", "রং"), color = ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Filled.KeyboardArrowLeft, tr("رجوع", "ফিরে যান"), tint = ink, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun HeaderPill(text: String, theme: ReaderTheme, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .background(theme.header, RoundedCornerShape(10.dp))
            .border(1.dp, theme.headerText.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = theme.headerText, fontFamily = AppFonts.quran, fontSize = 15.sp, maxLines = 1)
    }
}


data class JumpItem(val number: Int, val name: String, val info: String, val page: Int)

/** قائمة اختيار السورة أو الجزء والانتقال لها (بنفس شكل قائمة القرّاء) */
@Composable
private fun JumpPicker(
    title: String,
    items: List<JumpItem>,
    selected: Int,
    theme: ReaderTheme,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = (selected - 3).coerceAtLeast(0))
        Column(
            Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(24.dp))
                .background(theme.page)
                .border(1.5.dp, theme.accent.copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
        ) {
            Row(
                Modifier.fillMaxWidth().background(theme.bar).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, color = theme.headerText, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    tr("إغلاق", "বন্ধ করুন"), color = theme.headerText, fontSize = 14.sp,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onDismiss).padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                itemsIndexed(items, key = { _, it -> it.number }) { _, item ->
                    val isSel = item.number == selected
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(if (isSel) theme.highlight else Color.Transparent)
                            .clickable { onPick(item.page) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape)
                                .then(
                                    if (isSel) Modifier.background(theme.header)
                                    else Modifier.border(1.dp, theme.accent.copy(alpha = 0.6f), CircleShape),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                num(item.number),
                                color = if (isSel) theme.headerText else theme.accent,
                                fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(item.name, fontFamily = AppFonts.quran, fontSize = 19.sp, color = theme.text)
                            Text(item.info, fontSize = 12.sp, color = theme.text.copy(alpha = 0.6f))
                        }
                        if (isSel) Text(tr("أنت هنا", "আপনি এখানে"), color = theme.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
