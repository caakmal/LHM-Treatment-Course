package lhm.model;

import lhm.util.Rules;
import java.math.BigDecimal;

/** Anything that can be included in a treatment course. */
public abstract class Service {
    private final String serviceId;
    private final String description;
    private final BigDecimal fee;

    protected Service(String serviceId, String description, BigDecimal fee) {
        Rules.require(fee != null && fee.signum() >= 0, "A fee cannot be negative");
        this.serviceId = serviceId;
        this.description = description;
        this.fee = fee;
    }

    public String getServiceId() { return serviceId; }
    public String getDescription() { return description; }
    protected BigDecimal baseFee() { return fee; }

    public abstract BigDecimal getFee();
}
