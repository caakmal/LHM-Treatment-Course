package lhm.app;

import lhm.model.Consultation;
import lhm.model.InsurancePolicy;
import lhm.model.Insurer;
import lhm.model.Medicine;
import lhm.model.Patient;
import lhm.model.Practitioner;
import lhm.system.LHMSystem;
import lhm.util.BusinessRuleException;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Breaks each business rule once, to show that it is enforced. */
public class OclDemo {
    public static void main(String[] args) {
        LHMSystem system = new LHMSystem((to, text) -> { });
        Practitioner doctor = new Practitioner("D1", "Dr Khan", "General");
        system.addPractitioner(doctor);
        Patient sara = new Patient("P1", "Sara Ali", LocalDate.of(1998, 3, 4), "1", "s@example.com", "London");
        sara.getRecord().addAllergy("penicillin");
        sara.addPolicy(new InsurancePolicy("INS-OLD", "Partial", BigDecimal.TEN,
                LocalDate.of(2020, 1, 1), new Insurer("INS", "Example", "x")));
        system.registerPatient(sara);

        check("BR1", () -> system.startTreatmentCourse("P9", "D1"));
        doctor.setAvailable(false);
        check("BR2", () -> system.startTreatmentCourse("P1", "D1"));
        doctor.setAvailable(true);
        String id = system.startTreatmentCourse("P1", "D1").getCourseId();
        check("BR3", () -> system.estimateCost(id));
        check("BR5", () -> system.addService(id,
                new Medicine("S4", "Amoxicillin", "500mg", "penicillin", BigDecimal.TEN)));
        system.addService(id, new Consultation("S1", "Dr Khan", new BigDecimal("80.00")));
        check("BR7", () -> system.confirmCourse(id, true, 7));
        check("BR8", () -> system.applyInsurance(id, "INS-OLD"));
        check("BR9", () -> system.changeDuration(id, 10));
        system.estimateCost(id);
        check("BR4", () -> system.confirmCourse(id, true, 0));
        system.confirmCourse(id, true, 7);
        check("BR6", () -> system.confirmCourse(id, true, 7));
    }

    private static void check(String rule, Runnable action) {
        try {
            action.run();
            System.out.println(rule + " NOT enforced");
        } catch (BusinessRuleException e) {
            System.out.println("Blocked -> " + e.getMessage());
        }
    }
}
