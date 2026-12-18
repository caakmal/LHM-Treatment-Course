package lhm.model;

import lhm.util.Rules;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class Patient {
    private final String patientId;
    private String name;
    private final LocalDate dateOfBirth;
    private String phone;
    private String email;
    private String address;
    private final MedicalRecord record;
    private final List<InsurancePolicy> policies = new ArrayList<>();

    public Patient(String patientId, String name, LocalDate dateOfBirth,
                   String phone, String email, String address) {
        Rules.require(patientId != null && !patientId.isBlank() && name != null && !name.isBlank(),
                "BR1: patient id and name are required");
        this.patientId = patientId;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.record = new MedicalRecord("MR-" + patientId); // composition
    }

    public String getDetails() {
        return patientId + " " + name + ", born " + dateOfBirth + ", " + address;
    }

    public void updateDetails(String phone, String email, String address) {
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public void addPolicy(InsurancePolicy policy) { policies.add(policy); }
    public String getPatientId() { return patientId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public MedicalRecord getRecord() { return record; }
    public List<InsurancePolicy> getPolicies() { return List.copyOf(policies); }
}
