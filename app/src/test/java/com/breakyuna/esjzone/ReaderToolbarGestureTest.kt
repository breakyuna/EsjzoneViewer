package com.breakyuna.esjzone

import com.breakyuna.esjzone.ui.reader.ReaderDragAxis
import com.breakyuna.esjzone.ui.reader.ReaderTool
import com.breakyuna.esjzone.ui.reader.readerDragAxis
import com.breakyuna.esjzone.ui.reader.readerFadeAlpha
import com.breakyuna.esjzone.ui.reader.readerSidePanelCanStartAt
import com.breakyuna.esjzone.ui.reader.readerSidePanelGesturesEnabled
import com.breakyuna.esjzone.ui.reader.readerSidePanelShouldOpen
import com.breakyuna.esjzone.ui.reader.readerSwipeDirection
import org.junit.Assert.*
import org.junit.Test

class ReaderToolbarGestureTest {
    @Test fun fadeHasOpaqueBackingAndContinuousForegroundInBothDirections() {
        for (step in 0..100) {
            val progress = step / 100f
            val lower = readerFadeAlpha(progress)
            val upper = readerFadeAlpha(progress - 1f)
            assertEquals(progress, upper, 0.0001f)
            assertEquals(1f, upper + lower * (1f - upper), 0.0001f)
        }
        assertEquals(0f, readerFadeAlpha(-1.2f), 0f)
        assertEquals(0f, readerFadeAlpha(1.2f), 0f)
    }

    @Test fun directionLockAndBookmarkGesturesRequireClearDirectionalIntent() {
        assertNull(readerDragAxis(6f, 4f, 8f))
        assertEquals(ReaderDragAxis.HORIZONTAL, readerDragAxis(18f, 4f, 8f))
        assertEquals(ReaderDragAxis.HORIZONTAL, readerDragAxis(-18f, 4f, 8f))
        assertEquals(ReaderDragAxis.VERTICAL, readerDragAxis(20f, 15f, 8f))
        assertEquals(ReaderDragAxis.VERTICAL, readerDragAxis(4f, -18f, 8f))

        assertNull(readerSwipeDirection(0f, 50f, false, 96f))
        assertEquals(false, readerSwipeDirection(40f, 96f, false, 96f))
        assertEquals(true, readerSwipeDirection(45f, -120f, false, 96f))
        assertNull(readerSwipeDirection(100f, 120f, false, 96f))
    }

    @Test fun sidePanelReleaseRequiresDistanceOrADeliberateFling() {
        assertFalse(readerSidePanelShouldOpen(0.2f, false, 24f, 1800f))
        assertTrue(readerSidePanelShouldOpen(0.5f, false, 100f, 0f))
        assertTrue(readerSidePanelShouldOpen(0.2f, false, 48f, 1000f))
        assertFalse(readerSidePanelShouldOpen(0.7f, true, -48f, -1000f))
        assertTrue(readerSidePanelShouldOpen(0.7f, true, -48f, 0f))
        assertFalse(readerSidePanelShouldOpen(0f, false, -48f, 1000f))
    }

    @Test fun sidePanelDragExclusionProtectsTopAndBottomToolbarBands() {
        assertTrue(readerSidePanelCanStartAt(startY = 0f, containerHeight = 1000, topExclusionPx = 0, bottomExclusionPx = 0))
        assertTrue(readerSidePanelCanStartAt(startY = 500f, containerHeight = 1000, topExclusionPx = 120, bottomExclusionPx = 220))
        assertTrue(readerSidePanelCanStartAt(startY = 120f, containerHeight = 1000, topExclusionPx = 120, bottomExclusionPx = 220))
        assertTrue(readerSidePanelCanStartAt(startY = 780f, containerHeight = 1000, topExclusionPx = 120, bottomExclusionPx = 220))
        assertFalse(readerSidePanelCanStartAt(startY = 119f, containerHeight = 1000, topExclusionPx = 120, bottomExclusionPx = 220))
        assertFalse(readerSidePanelCanStartAt(startY = 781f, containerHeight = 1000, topExclusionPx = 120, bottomExclusionPx = 220))
        assertFalse(readerSidePanelCanStartAt(startY = 150f, containerHeight = 300, topExclusionPx = 150, bottomExclusionPx = 150))
        assertFalse(readerSidePanelCanStartAt(startY = 100f, containerHeight = 0, topExclusionPx = 0, bottomExclusionPx = 0))
    }

    @Test fun sidePanelGesturesStayAvailableWhileChapterLoadsAndBlockModals() {
        assertTrue(
            readerSidePanelGesturesEnabled(
                pagedMode = false,
                entryCoverVisible = false,
                readerResumed = true,
                showReaderSettings = false,
                showReaderContents = false,
                readerDialogVisible = false,
                scrollSideGesturesEnabled = true
            )
        )
        assertFalse(
            readerSidePanelGesturesEnabled(
                pagedMode = true,
                entryCoverVisible = false,
                readerResumed = true,
                showReaderSettings = false,
                showReaderContents = false,
                readerDialogVisible = false,
                scrollSideGesturesEnabled = true
            )
        )
        assertFalse(
            readerSidePanelGesturesEnabled(
                pagedMode = false,
                entryCoverVisible = true,
                readerResumed = true,
                showReaderSettings = false,
                showReaderContents = false,
                readerDialogVisible = false,
                scrollSideGesturesEnabled = true
            )
        )
        assertFalse(
            readerSidePanelGesturesEnabled(
                pagedMode = false,
                entryCoverVisible = false,
                readerResumed = false,
                showReaderSettings = false,
                showReaderContents = false,
                readerDialogVisible = false,
                scrollSideGesturesEnabled = true
            )
        )
        assertFalse(
            readerSidePanelGesturesEnabled(
                pagedMode = false,
                entryCoverVisible = false,
                readerResumed = true,
                showReaderSettings = true,
                showReaderContents = false,
                readerDialogVisible = false,
                scrollSideGesturesEnabled = true
            )
        )
        assertFalse(
            readerSidePanelGesturesEnabled(
                pagedMode = false,
                entryCoverVisible = false,
                readerResumed = true,
                showReaderSettings = false,
                showReaderContents = true,
                readerDialogVisible = false,
                scrollSideGesturesEnabled = true
            )
        )
        assertFalse(
            readerSidePanelGesturesEnabled(
                pagedMode = false,
                entryCoverVisible = false,
                readerResumed = true,
                showReaderSettings = false,
                showReaderContents = false,
                readerDialogVisible = true,
                scrollSideGesturesEnabled = true
            )
        )
        assertFalse(
            readerSidePanelGesturesEnabled(
                pagedMode = false,
                entryCoverVisible = false,
                readerResumed = true,
                showReaderSettings = false,
                showReaderContents = false,
                readerDialogVisible = false,
                scrollSideGesturesEnabled = false
            )
        )
    }

    @Test fun toolbarRestoresOrderIgnoresRemovedToolsAndAllowsEmptySelection() {
        assertEquals(ReaderTool.defaults, ReaderTool.decode(null))
        assertEquals(emptyList<ReaderTool>(), ReaderTool.decode(""))
        assertEquals(listOf(ReaderTool.BRIGHTNESS, ReaderTool.CONTENTS),
            ReaderTool.decode("SCRIPT,BRIGHTNESS,LAYOUT,CONTENTS,BRIGHTNESS,UNKNOWN"))
        assertEquals(ReaderTool.entries.take(ReaderTool.MAX_VISIBLE),
            ReaderTool.decode(ReaderTool.entries.joinToString(",") { it.name }))
    }

    @Test fun fullToolbarOrderRestoresHiddenPositionsAndMigratesExistingSelection() {
        val selected = listOf(ReaderTool.DARK_MODE, ReaderTool.CONTENTS)
        val migrated = ReaderTool.decodeOrder(null, selected)
        assertEquals(selected, migrated.take(2))
        assertEquals(ReaderTool.entries.toSet(), migrated.toSet())
        val restored = ReaderTool.decodeOrder("BRIGHTNESS,SCRIPT,CONTENTS,BRIGHTNESS,UNKNOWN")
        assertEquals(listOf(ReaderTool.BRIGHTNESS, ReaderTool.CONTENTS), restored.take(2))
        assertEquals(ReaderTool.entries.size, restored.size)
    }
}
