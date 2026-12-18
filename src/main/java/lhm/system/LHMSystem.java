package lhm.system;

import lhm.model.InsurancePolicy;
import lhm.model.Medicine;
import lhm.model.Patient;
import lhm.model.Practitioner;
import lhm.model.Service;
import lhm.notification.AllergyWarningNotice;
import lhm.notification.CostEstimateNotice;
import lhm.notification.GeneralNotice;
import lhm.notification.MessageSender;
import lhm.notification.Notification;
import lhm.notification.StartConfirmationNotice;
import lhm.util.BusinessRuleException;
import lhm.util.Rules;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Optional;

/** The system class. The receptionist only talks to this class. */
public class LHMSystem implements IStartTreatment {
    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private final Map<String, Practitioner> practitioners = new LinkedHashMap<>();
    private final Map<String, TreatmentCourse> courses = new LinkedHashMap<>();
    private final MessageSender sender;

    public LHMSystem(MessageSender sender) { this.sender = sender; }

    public void addPractitioner(Practitioner p) { practitioners.put(p.getStaffId(), p); }

    @Override
    public Optional<Patient> searchPatient(String patientId) {
        return Optional.ofNullable(patients.get(patientId));
    }

    @Override
    public Patient registerPatient(Patient details) {
        Rules.require(!patients.containsKey(details.getPatientId()), "BR1: patient id already used");
        patients.put(details.getPatientId(), details);
        return details;
    }

    @Override
    public List<String> checkMedicalHistory(String patientId) {
        return patient(patientId).getRecord().getAllergies();
    }

    @Override
    public Practitioner allocatePractitioner(String patientId, String speciality) {
        patient(patientId);
        Optional<Practitioner> free = practitioners.values().stream()
                .filter(p -> p.getSpeciality().equalsIgnoreCase(speciality) && p.isAvailable())
                .findFirst();
        Rules.require(free.isPresent(), "BR2: no practitioner is free for " + speciality);
        return free.get();
    }

    @Override
    public TreatmentCourse startTreatmentCourse(String patientId, String practitionerId) {
        Patient patient = patient(patientId);
        Practitioner contact = practitioners.get(practitionerId);
        Rules.require(contact != null && contact.isAvailable(), "BR2: practitioner is not available");
        String id = "C" + (courses.size() + 1);
        TreatmentCourse course = new TreatmentCourse(id, patient, contact);
        courses.put(id, course);
        Rules.ensure(course.getStatus() == CourseStatus.PENDING, "new course is pending");
        return course;
    }

    public void addService(String courseId, Service service) {
        TreatmentCourse course = pending(courseId);
        if (service instanceof Medicine m
                && course.getPatient().getRecord().hasAllergy(m.getIngredient())) {
            String text = course.getPatient().getName() + " is allergic to " + m.getIngredient();
            notify(course, new AllergyWarningNotice(sender, text),
                    course.getContactPractitioner().getName());
            throw new BusinessRuleException("BR5: " + text);
        }
        course.addService(service);
    }

    @Override
    public BigDecimal estimateCost(String courseId) {
        TreatmentCourse course = pending(courseId);
        Rules.require(!course.getServices().isEmpty(), "BR3: add at least one service first");
        BigDecimal cost = course.getContactPractitioner().giveCostEstimate(course.getServices());
        if (course.getPolicy() != null) cost = cost.add(course.getPolicy().getSurcharge());
        course.setEstimatedCost(cost);
        notify(course, new CostEstimateNotice(sender, cost), course.getPatient().getEmail());
        return cost;
    }

    @Override
    public void applyInsurance(String courseId, String policyNo) {
        TreatmentCourse course = pending(courseId);
        Optional<InsurancePolicy> policy = course.getPatient().getPolicies().stream()
                .filter(p -> p.getPolicyNumber().equals(policyNo))
                .findFirst();
        Rules.require(policy.isPresent() && policy.get().checkCoverage(LocalDate.now()),
                "BR8: policy is missing, expired or not verified");
        course.setPolicy(policy.get());
    }

    /** The patient agrees or refuses (the "alt" in the sequence diagram). */
    public void confirmCourse(String courseId, boolean agreed, int durationDays) {
        TreatmentCourse course = pending(courseId);
        if (!agreed) {
            course.cancel();
            return;
        }
        Rules.require(course.getEstimatedCost() != null, "BR7: estimate the cost before agreement");
        Practitioner contact = course.getContactPractitioner();
        Rules.require(contact.isAvailable(), "BR2: practitioner is not available");
        course.setDuration(durationDays);
        int before = contact.getActiveCourses();
        course.activate();
        Rules.ensure(course.getStatus() == CourseStatus.ACTIVE, "course is active");
        Rules.ensure(contact.getActiveCourses() == before + 1, "workload increased by 1");
        notify(course, new StartConfirmationNotice(sender, course.getStartDate()),
                course.getPatient().getEmail());
        notify(course, new StartConfirmationNotice(sender, course.getStartDate()),
                contact.getName());
    }

    /** The case study allows the duration to change during treatment. */
    public void changeDuration(String courseId, int days) {
        TreatmentCourse course = course(courseId);
        Rules.require(course.getStatus() == CourseStatus.ACTIVE,
                "BR9: only an active course can change duration");
        course.setDuration(days);
    }

    @Override
    public void sendNotification(String courseId, String message) {
        TreatmentCourse course = course(courseId);
        notify(course, new GeneralNotice(sender, message), course.getPatient().getEmail());
    }

    @Override
    public List<TreatmentCourse> getTreatmentCourseList() { return List.copyOf(courses.values()); }

    private void notify(TreatmentCourse course, Notification notice, String address) {
        notice.send(address);
        course.addNotification(notice);
    }

    private Patient patient(String id) {
        Rules.require(patients.containsKey(id), "BR1: patient is not registered");
        return patients.get(id);
    }

    private TreatmentCourse course(String id) {
        Rules.require(courses.containsKey(id), "Course not found: " + id);
        return courses.get(id);
    }

    private TreatmentCourse pending(String id) {
        TreatmentCourse course = course(id);
        Rules.require(course.getStatus() == CourseStatus.PENDING, "BR6: course is not pending");
        return course;
    }
}
