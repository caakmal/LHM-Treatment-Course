package lhm.system;

import lhm.model.Consultation;
import lhm.model.InsurancePolicy;
import lhm.model.Insurer;
import lhm.model.Medicine;
import lhm.model.Operation;
import lhm.model.Patient;
import lhm.model.Practitioner;
import lhm.model.Prescription;
import lhm.model.Service;
import lhm.util.BusinessRuleException;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class LHMSystemTest {
    private final List<String> sent = new ArrayList<>();
    private LHMSystem system;
    private Practitioner doctor;
    private Patient sara;
    private final Service consultation = new Consultation("S1", "Dr Khan", new BigDecimal("80.00"));

    @Before
    public void setUp() {
        system = new LHMSystem((to, text) -> sent.add(to + ": " + text)); // fake sender
        doctor = new Practitioner("D1", "Dr Khan", "General");
        system.addPractitioner(doctor);
        sara = patient("P1");
        sara.getRecord().addAllergy("penicillin");
        Insurer insurer = new Insurer("INS", "Example", "x");
        sara.addPolicy(policy("INS-1", LocalDate.now().plusDays(30), insurer));
        sara.addPolicy(policy("INS-OLD", LocalDate.now().minusDays(1), insurer));
        system.registerPatient(sara);
    }

    private static Patient patient(String id) {
        return new Patient(id, "Name " + id, LocalDate.of(2000, 1, 1), "1", id + "@example.com", "London");
    }

    private static InsurancePolicy policy(String no, LocalDate until, Insurer insurer) {
        return new InsurancePolicy(no, "Partial", new BigDecimal("50.00"), until, insurer);
    }

    private String pendingCourse(String patientId) {
        String id = system.startTreatmentCourse(patientId, "D1").getCourseId();
        system.addService(id, consultation);
        return id;
    }

    private TreatmentCourse course(String id) {
        return system.getTreatmentCourseList().stream()
                .filter(c -> c.getCourseId().equals(id)).findFirst().orElseThrow();
    }

    private static void assertRule(String code, org.junit.function.ThrowingRunnable action) {
        BusinessRuleException e = assertThrows(BusinessRuleException.class, action);
        assertTrue(e.getMessage(), e.getMessage().startsWith(code));
    }

    @Test
    public void agreedCourseBecomesActive() {
        String id = pendingCourse("P1");
        system.estimateCost(id);
        system.confirmCourse(id, true, 7);
        assertEquals(CourseStatus.ACTIVE, course(id).getStatus());
        assertEquals(7, course(id).getDuration());
        assertEquals(1, doctor.getActiveCourses());
        assertEquals(3, course(id).getNotifications().size());
        assertEquals(3, sent.size());
    }

    @Test
    public void refusedCourseIsCancelled() {
        String id = pendingCourse("P1");
        system.confirmCourse(id, false, 7);
        assertEquals(CourseStatus.CANCELLED, course(id).getStatus());
        assertEquals(0, doctor.getActiveCourses());
    }

    @Test
    public void estimateUsesEachServiceFeeAndSurcharge() {
        String id = pendingCourse("P1");
        system.addService(id, new Operation("S2", "Op", new BigDecimal("900.00"), 1));
        system.addService(id, new Prescription("S5", true, new BigDecimal("10.00")));
        system.applyInsurance(id, "INS-1");
        assertEquals(new BigDecimal("1245.00"), system.estimateCost(id));
    }

    @Test
    public void unknownPatientIsRejected() {
        assertRule("BR1", () -> system.startTreatmentCourse("P9", "D1"));
    }

    @Test
    public void unavailablePractitionerIsRejected() {
        doctor.setAvailable(false);
        assertRule("BR2", () -> system.startTreatmentCourse("P1", "D1"));
        assertRule("BR2", () -> system.allocatePractitioner("P1", "General"));
    }

    @Test
    public void sixthActiveCourseIsRejected() {
        for (int n = 0; n < Practitioner.MAX_ACTIVE_COURSES; n++) {
            system.registerPatient(patient("X" + n));
            String id = pendingCourse("X" + n);
            system.estimateCost(id);
            system.confirmCourse(id, true, 1);
        }
        assertRule("BR2", () -> system.startTreatmentCourse("P1", "D1"));
    }

    @Test
    public void emptyCourseCannotBeEstimated() {
        String id = system.startTreatmentCourse("P1", "D1").getCourseId();
        assertRule("BR3", () -> system.estimateCost(id));
    }

    @Test
    public void zeroDurationIsRejected() {
        String id = pendingCourse("P1");
        system.estimateCost(id);
        assertRule("BR4", () -> system.confirmCourse(id, true, 0));
        assertEquals(CourseStatus.PENDING, course(id).getStatus());
    }

    @Test
    public void allergyBlocksMedicineAndWarnsPractitioner() {
        String id = pendingCourse("P1");
        Service drug = new Medicine("S4", "Amoxicillin", "500mg", "penicillin", BigDecimal.TEN);
        assertRule("BR5", () -> system.addService(id, drug));
        assertEquals(1, course(id).getServices().size());
        assertTrue(sent.get(0).startsWith("Dr Khan: Allergy warning"));
    }

    @Test
    public void activeCourseCannotBeConfirmedAgain() {
        String id = pendingCourse("P1");
        system.estimateCost(id);
        system.confirmCourse(id, true, 7);
        assertRule("BR6", () -> system.confirmCourse(id, true, 7));
    }

    @Test
    public void agreementNeedsAnEstimate() {
        String id = pendingCourse("P1");
        assertRule("BR7", () -> system.confirmCourse(id, true, 7));
    }

    @Test
    public void expiredPolicyIsRejected() {
        String id = pendingCourse("P1");
        assertRule("BR8", () -> system.applyInsurance(id, "INS-OLD"));
    }

    @Test
    public void durationOfActiveCourseCanBeChanged() {
        String id = pendingCourse("P1");
        system.estimateCost(id);
        system.confirmCourse(id, true, 7);
        system.changeDuration(id, 21);
        assertEquals(21, course(id).getDuration());
    }

    @Test
    public void durationOfPendingCourseCannotBeChanged() {
        String id = pendingCourse("P1");
        assertRule("BR9", () -> system.changeDuration(id, 21));
    }
}
