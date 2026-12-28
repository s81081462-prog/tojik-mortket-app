package com.tajikmarket.tojikmorket.core.common.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TajikistanPhoneValidatorTest {
    @Test
    fun acceptsValidFormatsAndNormalizes() {
        assertEquals("992900000001", TajikistanPhoneValidator.normalizeDigitsOnly("+992900000001"))
        assertEquals("992900000001", TajikistanPhoneValidator.normalizeDigitsOnly("992 90-000-00-01"))
        assertEquals("992900000001", TajikistanPhoneValidator.normalizeDigitsOnly("900000001"))
        assertEquals("992900000001", TajikistanPhoneValidator.normalizeDigitsOnly("(90) 000-00-01"))
        assertEquals("+992900000001", TajikistanPhoneValidator.normalizeE164("900000001"))
        assertTrue(TajikistanPhoneValidator.isValid("+992 900 000 001"))
    }

    @Test
    fun normalizesPersianAndArabicDigits() {
        assertEquals("+992901234567", TajikistanPhoneValidator.normalizeE164("+۹۹۲۹۰۱۲۳۴۵۶۷"))
        assertEquals("992901234567", TajikistanPhoneValidator.normalizeDigitsOnly("٩٠١٢٣٤٥٦٧"))
    }

    @Test
    fun rejectsInvalidNumbers() {
        assertFalse(TajikistanPhoneValidator.isValid(""))
        assertFalse(TajikistanPhoneValidator.isValid("12345"))
        assertFalse(TajikistanPhoneValidator.isValid("+998901234567"))
        assertFalse(TajikistanPhoneValidator.isValid("+9929012345"))
        assertFalse(TajikistanPhoneValidator.isValid("+9929012345678"))
        assertNull(TajikistanPhoneValidator.normalizeDigitsOnly("abc900000001"))
    }
}
