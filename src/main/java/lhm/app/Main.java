package lhm.app;

import lhm.model.Consultant;
import lhm.model.Consultation;
import lhm.model.InsurancePolicy;
import lhm.model.Insurer;
import lhm.model.Medicine;
import lhm.model.Operation;
import lhm.model.Patient;
import lhm.model.Practitioner;
import lhm.model.Prescription;
import lhm.model.Service;
import lhm.model.Surgeon;
import lhm.model.Vaccination;
import lhm.notification.EmailSender;
import lhm.system.LHMSystem;
import lhm.system.TreatmentCourse;
import lhm.util.BusinessRuleException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/** Console demo that follows the A1 sequence diagram. */
public class Main {
    private static final Scanner IN = new Scanner(System.in);

    public static void main(String[] args) {
        LHMSystem system = new LHMSystem(new EmailSender("mail.lhm.example"));
        seed(system);
        List<Service> catalogue = List.of(
                new Consultation("S1", "Dr Khan", new BigDecimal("80.00")),
                new Operation("S2", "Minor operation", new BigDecimal("900.00"), 2),
                new Vaccination("S3", "Flu", new BigDecimal("25.00")),
                new Medicine("S4", "Amoxicillin", "500mg", "penicillin", new BigDecimal("15.00")),
                new Prescription("S5", true, new BigDecimal("10.00")));

        while (true) {
            String id = ask("\nPatient id (P1, P2, a new id, or 0 to exit): ");
            if (id.equals("0") || id.isEmpty()) return;
            try {
                if (system.searchPatient(id).isEmpty()) {
                    System.out.println("Not found. Register the patient.");
                    system.registerPatient(new Patient(id, ask("Name: "), LocalDate.of(2000, 1, 1),
                            ask("Phone: "), ask("Email: "), ask("Address: ")));
                }
                System.out.println(system.searchPatient(id).orElseThrow().getDetails());
                System.out.println("Allergies: " + system.checkMedicalHistory(id));
                System.out.println(system.searchPatient(id).orElseThrow().getRecord().printHistory());

                Practitioner doctor = system.allocatePractitioner(id, "General");
                TreatmentCourse course = system.startTreatmentCourse(id, doctor.getStaffId());
                String courseId = course.getCourseId();
                System.out.println("Pending course " + courseId + " with " + doctor.getName());

                for (int i = 0; i < catalogue.size(); i++) {
                    System.out.println((i + 1) + ". " + catalogue.get(i).getDescription()
                            + " GBP " + catalogue.get(i).getFee());
                }
                for (String pick : ask("Services (e.g. 1,2): ").split(",")) {
                    try {
                        system.addService(courseId, catalogue.get(Integer.parseInt(pick.trim()) - 1));
                    } catch (NumberFormatException | IndexOutOfBoundsException e) {
                        System.out.println("Ignored: " + pick);
                    } catch (BusinessRuleException e) {
                        System.out.println("Not added. " + e.getMessage());
                    }
                }
                String policy = ask("Insurance policy number (Enter to skip): ");
                if (!policy.isEmpty()) {
                    try {
                        system.applyInsurance(courseId, policy);
                    } catch (BusinessRuleException e) {
                        System.out.println(e.getMessage() + ". The patient pays.");
                    }
                }
                system.estimateCost(courseId);
                boolean agreed = ask("Does the patient agree? (y/n): ").equalsIgnoreCase("y");
                system.confirmCourse(courseId, agreed, 7);
                System.out.println("Course status: " + course.getStatus());
            } catch (BusinessRuleException e) {
                System.out.println("Stopped. " + e.getMessage());
            }
        }
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return IN.hasNextLine() ? IN.nextLine().trim() : "";
    }

    /** Seed data for testing. */
    private static void seed(LHMSystem system) {
        system.addPractitioner(new Practitioner("D1", "Dr Khan", "General"));
        system.addPractitioner(new Surgeon("D2", "Mr Lee", List.of("Minor operation")));
        system.addPractitioner(new Consultant("D3", "Dr Noor", "Cardiology"));
        Patient sara = new Patient("P1", "Sara Ali", LocalDate.of(1998, 3, 4),
                "0700000001", "sara@example.com", "London");
        sara.getRecord().addAllergy("penicillin");
        sara.getRecord().addEntry("Asthma review, 2025");
        sara.addPolicy(new InsurancePolicy("INS-100", "Partial", new BigDecimal("50.00"),
                LocalDate.of(2030, 1, 1), new Insurer("INS", "Example Insurer", "020 0000 0000")));
        system.registerPatient(sara);
        system.registerPatient(new Patient("P2", "John Smith", LocalDate.of(1980, 7, 9),
                "0700000002", "john@example.com", "London"));
    }
}
