package lhm.system;

import lhm.model.InsurancePolicy;
import lhm.model.Patient;
import lhm.model.Practitioner;
import lhm.model.Service;
import lhm.notification.Notification;
import lhm.util.Rules;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class TreatmentCourse {
    private final String courseId;
    private final Patient patient;
    private final Practitioner contactPractitioner;
    private final List<Practitioner> practitioners = new ArrayList<>();
    private final List<Service> services = new ArrayList<>();
    private final List<Notification> notifications = new ArrayList<>();
    private InsurancePolicy policy;
    private LocalDate startDate;
    private LocalDate endDate;
    private int duration;
    private BigDecimal estimatedCost;
    private BigDecimal finalCost;
    private CourseStatus status = CourseStatus.PENDING;

    TreatmentCourse(String courseId, Patient patient, Practitioner contact) {
        this.courseId = courseId;
        this.patient = patient;
        this.contactPractitioner = contact;
        practitioners.add(contact); // involves 1..*
    }

    void addService(Service service) {
        services.add(service);
        estimatedCost = null; // the old estimate is no longer correct
    }

    public void setDuration(int days) {
        Rules.require(days >= 1, "BR4: duration must be at least 1 day");
        duration = days;
    }

    void activate() {
        status = CourseStatus.ACTIVE;
        startDate = LocalDate.now();
        contactPractitioner.addActiveCourse();
    }

    public void suspend() {
        Rules.require(status == CourseStatus.ACTIVE, "Only an active course can be suspended");
        status = CourseStatus.SUSPENDED;
        contactPractitioner.removeActiveCourse();
    }

    public void cancel() {
        if (status == CourseStatus.ACTIVE) contactPractitioner.removeActiveCourse();
        status = CourseStatus.CANCELLED;
    }

    /** Restarting adds a fee, and the client must agree again. */
    public void restart(BigDecimal restartFee) {
        Rules.require(status == CourseStatus.SUSPENDED || status == CourseStatus.CANCELLED,
                "Only a stopped course can be restarted");
        if (estimatedCost != null) estimatedCost = estimatedCost.add(restartFee);
        status = CourseStatus.PENDING;
    }

    public void recordFinalCost(BigDecimal cost) {
        Rules.require(status == CourseStatus.ACTIVE, "Only an active course has a final cost");
        finalCost = cost;
        endDate = LocalDate.now();
    }

    void setEstimatedCost(BigDecimal cost) { estimatedCost = cost; }
    void setPolicy(InsurancePolicy policy) { this.policy = policy; estimatedCost = null; }
    void addNotification(Notification n) { notifications.add(n); }

    public String getCourseId() { return courseId; }
    public Patient getPatient() { return patient; }
    public Practitioner getContactPractitioner() { return contactPractitioner; }
    public List<Practitioner> getPractitioners() { return List.copyOf(practitioners); }
    public List<Service> getServices() { return List.copyOf(services); }
    public List<Notification> getNotifications() { return List.copyOf(notifications); }
    public InsurancePolicy getPolicy() { return policy; }
    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public BigDecimal getFinalCost() { return finalCost; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public int getDuration() { return duration; }
    public CourseStatus getStatus() { return status; }
}
