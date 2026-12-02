package dev.utaa.cutlog.extension.pref;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PrefsTest {
    @Test
    public void tapCyclesPresetsAndReturnsCustomValuesToDefault() {
        assertEquals(3, Prefs.nextRecordSeconds(2));
        assertEquals(2, Prefs.nextRecordSeconds(60));
        assertEquals(2, Prefs.nextRecordSeconds(75));
    }

    @Test
    public void customDurationMustBePositive() {
        assertTrue(Prefs.isValidRecordSeconds(61));
        assertTrue(Prefs.isValidRecordSeconds(Integer.MAX_VALUE));
        assertFalse(Prefs.isValidRecordSeconds(0));
        assertFalse(Prefs.isValidRecordSeconds(-1));
    }
}
