package lhm.model;

import lhm.util.Rules;
import java.math.BigDecimal;
import java.util.List;

public class Practitioner extends Staff {
    public static final int MAX_ACTIVE_COURSES = 5;
    private final String speciality;
    private boolean available = true;
    private int activeCourses;

    public Practitioner(String staffId, String name, String speciality) {
        super(staffId, name);
        this.speciality = speciality;
    }

    public String getSpeciality() { return speciality; }
    public boolean isAvailable() { return available && activeCourses < MAX_ACTIVE_COURSES; }
    public void setAvailable(boolean available) { this.available = available; }
    public int getActiveCourses() { return activeCourses; }

    /** The estimate is the sum of the service fees (polymorphism). */
    public BigDecimal giveCostEstimate(List<Service> services) {
        return services.stream()
                .map(Service::getFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void addActiveCourse() {
        Rules.require(activeCourses < MAX_ACTIVE_COURSES, "BR2: practitioner is full");
        activeCourses++;
    }
    public void removeActiveCourse() {
        Rules.require(activeCourses > 0, "No active course to remove");
        activeCourses--;
    }
}
