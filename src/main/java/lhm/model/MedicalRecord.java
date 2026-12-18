package lhm.model;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class MedicalRecord {
    private final String recordId;
    private final List<String> allergies = new ArrayList<>();
    private final List<String> medicalHistory = new ArrayList<>();
    private final List<ClinicalReport> reports = new ArrayList<>();
    private LocalDate lastUpdated = LocalDate.now();

    MedicalRecord(String recordId) { this.recordId = recordId; }

    public void addAllergy(String allergy) {
        allergies.add(allergy);
        lastUpdated = LocalDate.now();
    }

    public void addEntry(String entry) {
        medicalHistory.add(entry);
        lastUpdated = LocalDate.now();
    }

    public void addReport(ClinicalReport report) { reports.add(report); }
    public List<String> getAllergies() { return List.copyOf(allergies); }
    public boolean hasAllergy(String substance) {
        return allergies.stream().anyMatch(a -> a.equalsIgnoreCase(substance));
    }

    public String printHistory() {
        StringBuilder text = new StringBuilder("Record " + recordId + ", updated " + lastUpdated);
        medicalHistory.forEach(e -> text.append("\n - ").append(e));
        reports.forEach(r -> text.append("\n - ").append(r.getReport()));
        return text.toString();
    }
}
