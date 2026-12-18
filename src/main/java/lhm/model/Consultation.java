package lhm.model;

import java.math.BigDecimal;

public class Consultation extends Service {
    private final String consultantName;

    public Consultation(String id, String consultantName, BigDecimal fee) {
        super(id, "Consultation", fee);
        this.consultantName = consultantName;
    }

    public String getConsultantName() { return consultantName; }

    @Override
    public BigDecimal getFee() { return baseFee(); }
}
