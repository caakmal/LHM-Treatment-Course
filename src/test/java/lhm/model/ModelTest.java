package lhm.model;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.Test;

public class ModelTest {
    @Test
    public void eachServiceCalculatesItsOwnFee() {
        BigDecimal ten = new BigDecimal("10.00");
        assertEquals(new BigDecimal("210.00"), new Operation("S1", "Op", ten, 1).getFee());
        assertEquals(new BigDecimal("15.00"), new Prescription("S2", true, ten).getFee());
        assertEquals(ten, new Prescription("S3", false, ten).getFee());
        assertEquals(ten, new Vaccination("S4", "Flu", ten).getFee());
    }

    @Test
    public void allergyCheckIgnoresLetterCase() {
        Patient patient = new Patient("P1", "Sara", LocalDate.of(2000, 1, 1), "1", "a@b.com", "London");
        patient.getRecord().addAllergy("Penicillin");
        assertTrue(patient.getRecord().hasAllergy("penicillin"));
        assertFalse(patient.getRecord().hasAllergy("aspirin"));
    }
}
