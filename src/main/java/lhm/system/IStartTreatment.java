package lhm.system;

import lhm.model.Patient;
import lhm.model.Practitioner;
import java.util.List;
import java.util.Optional;

/** Provided interface of the TreatmentManagement component (A1 Task 5). */
public interface IStartTreatment {
    Optional<Patient> searchPatient(String patientId);
    Patient registerPatient(Patient details);
    List<String> checkMedicalHistory(String patientId);
    Practitioner allocatePractitioner(String patientId, String speciality);
    TreatmentCourse startTreatmentCourse(String patientId, String practitionerId);
    java.math.BigDecimal estimateCost(String courseId);
    void applyInsurance(String courseId, String policyNo);
    void sendNotification(String courseId, String message);
    List<TreatmentCourse> getTreatmentCourseList();
}
