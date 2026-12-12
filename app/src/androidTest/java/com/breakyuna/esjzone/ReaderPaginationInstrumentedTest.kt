package com.breakyuna.esjzone

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.breakyuna.esjzone.domain.reader.ReaderBlock
import com.breakyuna.esjzone.domain.reader.ReaderTextStyle
import com.breakyuna.esjzone.domain.reader.ReaderUnderlines
import com.breakyuna.esjzone.ui.reader.ReaderPageSegment
import com.breakyuna.esjzone.ui.reader.ReaderSettings
import com.breakyuna.esjzone.ui.reader.paginateReaderChapter
import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReaderPaginationInstrumentedTest {
    @Test fun completeParagraphsKeepOffsetsAndSignaturesOnOnePage() {
        val density = Density(1f)
        val measurer = TextMeasurer(createFontFamilyResolver(ApplicationProvider.getApplicationContext()),
            density, LayoutDirection.Ltr, cacheSize = 0)
        val style = TextStyle(fontSize = 16.sp, lineHeight = 24.sp)
        val blocks = listOf(ReaderBlock.Text("原文"), ReaderBlock.Text("第二段"))
        val page = paginateReaderChapter("标题", blocks, ReaderSettings(), style, style,
            measurer, density, 480, 640, { it.replace("原文", "转换结果") }).single()
        val lines = page.segments.filterIsInstance<ReaderPageSegment.TextLine>()
        assertEquals(listOf("转换结果", "第二段"), lines.map { it.text.text })
        assertEquals(blocks.map(ReaderUnderlines::sourceSignature), lines.map { it.sourceSignature })
        assertTrue(lines.all { it.startOffset == 0 && it.maxLines == Int.MAX_VALUE })
    }

    @Test
    fun cancelledPaginationStopsInsideASingleLongParagraph() {
        val density = Density(1f)
        val measurer = TextMeasurer(
            createFontFamilyResolver(ApplicationProvider.getApplicationContext()),
            density, LayoutDirection.Ltr)
        val style = TextStyle(fontSize = 18.sp, lineHeight = 24.sp)
        var checks = 0
        val cancelled = CancellationException("Reader layout changed")
        try {
            paginateReaderChapter("标题", listOf(ReaderBlock.Text("正文内容".repeat(1000))),
                ReaderSettings(), style, style, measurer, density, 200, 100, { it },
                checkCancelled = { if (++checks == 12) throw cancelled })
            fail("Cancelled pagination must not return partial pages")
        } catch (error: CancellationException) {
            assertSame(cancelled, error)
            assertEquals(12, checks)
        }
    }

    @Test
    fun renderedFragmentsFitWithoutLosingTextAcrossPageBreaks() {
        val source = (1..60).joinToString("\n") { "第${it}行：边缘文字 ABC italic，检查分页。" }
        val settings = ReaderSettings(paragraphSpacingDp = 7.5f)
        for (density in listOf(Density(1f), Density(2.625f, 1.3f))) {
            val measurer = TextMeasurer(
                createFontFamilyResolver(ApplicationProvider.getApplicationContext()),
                density, LayoutDirection.Ltr
            )
            val style = TextStyle(
                fontSize = settings.fontSizeSp.sp,
                lineHeight = settings.lineHeightSp.sp,
                letterSpacing = settings.letterSpacingSp.sp,
                lineHeightStyle = LineHeightStyle(
                    LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both
                )
            )
            val width = with(density) { 220.dp.roundToPx() }
            val height = with(density) { 145.dp.roundToPx() }
            val pages = paginateReaderChapter(
                "章节标题", listOf(ReaderBlock.Text(source, setOf(ReaderTextStyle.Italic))),
                settings, style, style, measurer, density, width, height, { it }
            )
            assertTrue(pages.size > 1)
            assertEquals(source, pages.flatMap { it.segments }
                .filterIsInstance<ReaderPageSegment.TextLine>().joinToString("") { it.text.text })
            var nextOffset = 0
            pages.flatMap { it.segments }.filterIsInstance<ReaderPageSegment.TextLine>().forEach { segment ->
                assertEquals(0, segment.blockIndex)
                assertEquals(nextOffset, segment.startOffset)
                assertEquals(source.substring(segment.startOffset, segment.startOffset + segment.text.length), segment.text.text)
                assertEquals(ReaderUnderlines.signature(
                    ReaderBlock.Text(source, setOf(ReaderTextStyle.Italic)), source), segment.signature)
                nextOffset += segment.text.length
            }
            for (page in pages) {
                // Measure the final fragments as separate Text nodes, including their
                // own first/last-line metrics and any trailing hard newline.
                val renderedHeight = page.segments.sumOf { segment ->
                    when (segment) {
                        is ReaderPageSegment.Heading -> measurer.measure(
                            segment.name, style, constraints = Constraints(maxWidth = width)
                        ).size.height + with(density) {
                            (settings.paragraphSpacingDp + 8f).dp.roundToPx()
                        }
                        is ReaderPageSegment.TextLine -> measurer.measure(
                            segment.text, style, maxLines = segment.maxLines,
                            constraints = Constraints(maxWidth = width)
                        ).size.height + with(density) { segment.bottomSpacing.roundToPx() }
                        is ReaderPageSegment.Gap -> with(density) { segment.height.roundToPx() }
                        is ReaderPageSegment.Image -> error("No images in this fixture")
                        is ReaderPageSegment.Divider -> error("No dividers in this fixture")
                    }
                }
                assertTrue("Rendered page height $renderedHeight exceeds $height", renderedHeight <= height)
            }
        }
    }

    @Test
    fun softContinuationKeepsFirstLineIndentAfterTheNextHardBreak() {
        val density = Density(1f)
        val measurer = TextMeasurer(
            createFontFamilyResolver(ApplicationProvider.getApplicationContext()),
            density, LayoutDirection.Ltr)
        val indent = TextIndent(firstLine = 36.sp)
        val style = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, textIndent = indent)
        val first = "甲".repeat(24)
        val source = "$first\n下一行\n另一行"
        val settings = ReaderSettings(firstLineIndentChars = 2, paragraphSpacingDp = 0f)
        val width = 180
        val pages = paginateReaderChapter(
            "标题", listOf(ReaderBlock.Text(source)), settings, style, style.copy(textIndent = TextIndent.None),
            measurer, density, width, 90, { it }
        )
        val fragments = pages.flatMap { it.segments }.filterIsInstance<ReaderPageSegment.TextLine>()
        assertEquals(source, fragments.joinToString("") { it.text.text })
        val continuation = fragments.first { it.startOffset in 1 until first.length }
        val next = fragments.first { it.startOffset == first.length + 1 }
        assertEquals(TextIndent.None, continuation.paragraphStyle?.textIndent)
        assertEquals(first.length + 1, continuation.startOffset + continuation.text.length)
        assertEquals(indent, next.paragraphStyle?.textIndent)
        assertTrue(pages.any { continuation in it.segments && next in it.segments })
        val continuedLayout = measurer.measure(continuation.text, requireNotNull(continuation.paragraphStyle),
            maxLines = continuation.maxLines, constraints = Constraints(maxWidth = width))
        assertTrue(continuedLayout.getLineStart(continuedLayout.lineCount - 1) < continuation.text.length)
    }

    @Test
    fun mixedSourceIndentsUseReaderIndentAcrossPages() {
        val density = Density(1f)
        val measurer = TextMeasurer(
            createFontFamilyResolver(ApplicationProvider.getApplicationContext()),
            density, LayoutDirection.Ltr)
        val style = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, textIndent = TextIndent(firstLine = 36.sp))
        val source = "　　第一行\n第二行\n \t\u00a0第三 行"
        val displayed = "第一行\n第二行\n第三 行"
        val width = 220
        val pages = paginateReaderChapter(
            "标题", listOf(ReaderBlock.Text(source)), ReaderSettings(paragraphSpacingDp = 0f),
            style, style.copy(textIndent = TextIndent.None), measurer, density, width, 60, { it }
        )
        val textPages = pages.map { it.segments.filterIsInstance<ReaderPageSegment.TextLine>() }.filter { it.isNotEmpty() }
        val fragments = textPages.flatten()
        assertTrue(textPages.size > 1)
        assertEquals(displayed, fragments.joinToString("") { it.text.text })

        val lineStarts = fragments.flatMap { segment ->
            val segmentStyle = requireNotNull(segment.paragraphStyle)
            val layout = measurer.measure(segment.text, segmentStyle,
                maxLines = segment.maxLines, constraints = Constraints(maxWidth = width))
            List(layout.lineCount) { line ->
                segment.startOffset + layout.getLineStart(line) to layout.getLineLeft(line).toInt()
            }
        }
        assertEquals(listOf(0 to 36, displayed.indexOf('\n') + 1 to 36,
            displayed.lastIndexOf('\n') + 1 to 36), lineStarts)
    }

    @Test
    fun zeroReaderIndentRemovesSourceIndentsWithoutAddingBlankLinesAcrossPages() {
        val density = Density(1f)
        val measurer = TextMeasurer(
            createFontFamilyResolver(ApplicationProvider.getApplicationContext()),
            density, LayoutDirection.Ltr)
        val style = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, textIndent = TextIndent.None)
        val source = "　　第一行\n　　第二行\n　　第三行"
        val displayed = "第一行\n第二行\n第三行"
        val width = 220
        val pages = paginateReaderChapter(
            "标题", listOf(ReaderBlock.Text(source)), ReaderSettings(paragraphSpacingDp = 0f),
            style, style.copy(textIndent = TextIndent.None), measurer, density, width, 60, { it }
        )
        val textPages = pages.filter { page -> page.segments.any { it is ReaderPageSegment.TextLine } }
        val fragments = textPages.flatMap { it.segments }.filterIsInstance<ReaderPageSegment.TextLine>()
        assertEquals(2, textPages.size)
        assertTrue(textPages.none { it.isOversized })
        assertEquals(displayed, fragments.joinToString("") { it.text.text })

        val lineStarts = fragments.flatMap { segment ->
            val segmentStyle = requireNotNull(segment.paragraphStyle)
            val layout = measurer.measure(segment.text, segmentStyle,
                maxLines = segment.maxLines, constraints = Constraints(maxWidth = width))
            List(layout.lineCount) { line ->
                segment.startOffset + layout.getLineStart(line) to layout.getLineLeft(line).toInt()
            }
        }
        assertEquals(listOf(0 to 0, displayed.indexOf('\n') + 1 to 0,
            displayed.lastIndexOf('\n') + 1 to 0), lineStarts)
    }

    @Test
    fun aSingleOversizedLineIsKeptOnItsOwnPage() {
        val density = Density(1f)
        val measurer = TextMeasurer(
            createFontFamilyResolver(ApplicationProvider.getApplicationContext()),
            density, LayoutDirection.Ltr
        )
        val pages = paginateReaderChapter(
            "标题", listOf(ReaderBlock.Text("大", setOf(ReaderTextStyle.FontSizePx(96)))),
            ReaderSettings(), TextStyle(fontSize = 18.sp), TextStyle(fontSize = 18.sp),
            measurer, density, 200, 50, { it }
        )
        val textPage = pages.single { page -> page.segments.any { it is ReaderPageSegment.TextLine } }
        assertEquals("大",
            (textPage.segments.single() as ReaderPageSegment.TextLine).text.text)
        assertTrue(textPage.isOversized)
    }
}
