package com.yimgao.springbootvue.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CikUtilsTest {
    @Test
    void normalizePadsToTenDigits() {
        assertEquals("0000320193", CikUtils.normalize("320193"));
    }

    @Test
    void normalizeRejectsNonDigits() {
        assertThrows(IllegalArgumentException.class, () -> CikUtils.normalize("AAPL"));
    }
}
