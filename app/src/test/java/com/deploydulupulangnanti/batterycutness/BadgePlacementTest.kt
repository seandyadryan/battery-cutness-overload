package com.deploydulupulangnanti.batterycutness

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BadgePlacementTest {
    @Test fun sitsAtTopWithoutCutout() {
        assertEquals(BadgePlacement(112, 48, 0, 0), placeBadge(720, 48, 2f, emptyList()))
    }

    @Test fun movesBesideCenterCameraWithFourDpClearance() {
        assertEquals(BadgePlacement(168, 78, 132, 15), placeBadge(1080, 108, 3f, listOf(504 until 576)))
    }

    @Test fun leavesCornerCameraAlone() {
        assertEquals(0, placeBadge(720, 72, 2f, listOf(30 until 86))?.offsetX)
    }

    @Test fun choosesOppositeGapIfSecondCutoutBlocksFirst() {
        assertEquals(-84, placeBadge(720, 72, 2f, listOf(340 until 380, 420 until 480))?.offsetX)
    }

    @Test fun fallsBackOnWideNotchNarrowScreenOrShortRow() {
        assertNull(placeBadge(720, 72, 2f, listOf(200 until 520)))
        assertNull(placeBadge(450, 48, 2f, emptyList()))
        assertNull(placeBadge(720, 32, 2f, emptyList()))
    }
}
