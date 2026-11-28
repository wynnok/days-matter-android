package top.zwtx.daysmatter.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdvanceDaysTest {
  @Test
  fun typedWholeDaysInsideTheSharedWindowAreAccepted() {
    assertEquals(0, parseAdvanceDays("0"))
    assertEquals(7, parseAdvanceDays("7"))
    assertEquals(30, parseAdvanceDays("30"))
    assertEquals(365, parseAdvanceDays("365"))
    assertEquals(12, parseAdvanceDays(" 12 "))
  }

  @Test
  fun daysAboveTheSharedWindowAreRejected() {
    assertNull(parseAdvanceDays("366"))
    assertNull(parseAdvanceDays("1000"))
    assertNull(parseAdvanceDays("-1"))
  }

  @Test
  fun textWithoutAWholeDayCountIsRejected() {
    assertNull(parseAdvanceDays(""))
    assertNull(parseAdvanceDays("   "))
    assertNull(parseAdvanceDays("7.5"))
    assertNull(parseAdvanceDays("七天"))
    assertNull(parseAdvanceDays("1e3"))
    assertNull(parseAdvanceDays("+7"))
  }

  @Test
  fun rowLabelKeepsTheDayUnitForEveryAllowedValue() {
    assertEquals("0 天", advanceDaysLabel(0))
    assertEquals("7 天", advanceDaysLabel(7))
    assertEquals("365 天", advanceDaysLabel(365))
  }
}
