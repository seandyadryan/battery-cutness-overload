package com.deploydulupulangnanti.batterycutness

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BadgePlacementTest {
    @Test fun rightAnchorDoesNotDriftWithDisplayWidth() {
        for (width in listOf(720, 1080, 1440, 2560)) {
            assertEquals(BadgePlacement(104, 48, 216, 0), placeBadge(width, 48, 2f, emptyList()))
        }
    }

    @Test fun leavesTheCameraInTheMiddle() {
        assertEquals(BadgePlacement(156, 72, 324, 18), placeBadge(1080, 108, 3f, listOf(504 until 576)))
    }

    @Test fun closestSettingStillReservesPrivacyChipAndCameraSpace() {
        val blocked = listOf(580 until 720, 524 until 566)
        assertEquals(BadgePlacement(104, 48, 204, 0), placeBadge(720, 48, 2f, blocked, 0))
    }

    @Test fun respectsRightSideNavigationAndUserSpacing() {
        assertEquals(128, placeBadge(1440, 48, 2f, emptyList(), 20, 80)?.rightGap)
        assertEquals(88, placeBadge(1440, 48, 2f, emptyList(), -20, 80)?.rightGap)
    }

    @Test fun fallsBelowRightCornerInsteadOfCenterForCrowdedRows() {
        assertEquals(BadgePlacement(104, 48, 8, 72), placeBadge(720, 72, 2f, listOf(200 until 520)))
        assertEquals(BadgePlacement(104, 48, 8, 48), placeBadge(450, 48, 2f, emptyList()))
        assertEquals(BadgePlacement(104, 48, 8, 32), placeBadge(720, 32, 2f, emptyList()))
        assertNull(placeBadge(100, 48, 2f, emptyList()))
    }

    @Test fun staysInRightHalfAtAllSliderStops() {
        for (width in 280..800 step 8) for (spacing in 0..MaxRightGapDp step 4) {
            val badge = requireNotNull(placeBadge(width, 24, 1f, listOf(width - 84 until width), spacing))
            check(width - badge.rightGap - badge.width > width / 2)
            check(badge.offsetY >= 24 || badge.rightGap >= 88)
        }
    }
}
