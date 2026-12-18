package lhm.model;

public class Insurer {
    private final String insurerId;
    private final String name;
    private final String contact;

    public Insurer(String insurerId, String name, String contact) {
        this.insurerId = insurerId;
        this.name = name;
        this.contact = contact;
    }

    /** Stand-in for a call to the insurer's own system. */
    public boolean verifyPolicy(String policyNumber) {
        return policyNumber.startsWith(insurerId);
    }

    public String getName() { return name; }
    public String getContact() { return contact; }
}
