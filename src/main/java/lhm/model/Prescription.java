package lhm.model;

import java.math.BigDecimal;

public class Prescription extends Service {
    public static final BigDecimal REPEAT_FEE = new BigDecimal("5.00");
    private final boolean repeat;
    private String state = "ACTIVE";

    public Prescription(String prescriptionId, boolean repeat, BigDecimal fee) {
        super(prescriptionId, "Prescription", fee);
        this.repeat = repeat;
    }

    @Override
    public BigDecimal getFee() { return repeat ? baseFee().add(REPEAT_FEE) : baseFee(); }

    public void suspend() { state = "SUSPENDED"; }
    public void cancel() { state = "CANCELLED"; }
    public String getState() { return state; }
}
