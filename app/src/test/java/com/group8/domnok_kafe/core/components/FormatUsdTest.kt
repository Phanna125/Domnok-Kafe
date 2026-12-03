package com.group8.domnok_kafe.core.components

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUsdTest {

    @Test
    fun formatUsd_formatsStandardPrices() {
        assertEquals("$2.50", formatUsd(2.5))
        assertEquals("$0.00", formatUsd(0.0))
        assertEquals("$10.00", formatUsd(10.0))
        assertEquals("$1,234.50", formatUsd(1234.5))
    }
}
