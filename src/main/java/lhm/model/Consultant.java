package lhm.model;

public class Consultant extends Practitioner {
    private final String consultationArea;

    public Consultant(String staffId, String name, String consultationArea) {
        super(staffId, name, consultationArea);
        this.consultationArea = consultationArea;
    }

    public String doConsultation() { return getName() + " consults on " + consultationArea; }
}
