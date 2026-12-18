package lhm.system;

import lhm.model.Patient;
import lhm.model.Staff;

public class Receptionist extends Staff {
    private final int deskNumber;

    public Receptionist(String staffId, String name, int deskNumber) {
        super(staffId, name);
        this.deskNumber = deskNumber;
    }

    public int getDeskNumber() { return deskNumber; }

    public Patient registerPatient(LHMSystem system, Patient details) {
        return system.registerPatient(details);
    }
}
