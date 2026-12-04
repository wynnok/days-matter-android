package top.zwtx.daysmatter.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdvanceDaysTest {
  @Test
  fun typedWholeDaysInsideTheSharedWindowAreAccepted() {
    assertEquals(listOf(0), parseAdvanceDays("0"))
    assertEquals(listOf(7), parseAdvanceDays("7"))
    assertEquals(listOf(30), parseAdvanceDays("30"))
    assertEquals(listOf(365), parseAdvanceDays("365"))
    assertEquals(listOf(12), parseAdvanceDays(" 12 "))
  }

  @Test
  fun acceptsBothCommaStylesAndNormalizesWithoutDuplicateReminders() {
    assertEquals(listOf(7, 3, 0), parseAdvanceDays(" 0, 7，3,7 "))
    assertNull(parseAdvanceDays("7,"))
    assertNull(parseAdvanceDays("7,,3"))
    assertNull(parseAdvanceDays("7,366,0"))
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
    assertEquals("当天", advanceDaysLabel(listOf(0)))
    assertEquals("提前 7 天", advanceDaysLabel(listOf(7)))
    assertEquals("提前 7、3 天、当天", advanceDaysLabel(listOf(7, 3, 0)))
  }
}
