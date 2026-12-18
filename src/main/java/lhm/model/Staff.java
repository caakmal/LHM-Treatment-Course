package lhm.model;

public abstract class Staff {
    private final String staffId;
    private final String name;

    protected Staff(String staffId, String name) {
        this.staffId = staffId;
        this.name = name;
    }

    public String getStaffId() { return staffId; }
    public String getName() { return name; }
}
