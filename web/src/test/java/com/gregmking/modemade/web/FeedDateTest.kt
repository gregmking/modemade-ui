package com.gregmking.modemade.web

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FeedDateTest {
    @Test fun `dates are read as feeds write them`() {
        val expected = 1_772_719_620_000L
        for (date in listOf(
            "Thu, 05 Mar 2026 14:07:00 +0000",
            "Thu, 5 Mar 2026 14:07:00 GMT",
            "thu, 5 mar 2026 14:07 UT",
            "5 Mar 2026 14:07:00 +0000",
            "Thurs, 05 Mar 2026 14:07:00 +0000",
            "2026-03-05T14:07:00Z",
            "2026-03-05T09:07:00-05:00",
            "Thu, 05 Mar 2026 06:07:00 PST",
        )) assertEquals(date, expected, FeedDate.parse(date))
        assertNull(FeedDate.parse("sometime soon"))
        assertNull(FeedDate.parse(""))
    }
}
