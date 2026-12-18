package lhm.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InsurancePolicy {
    private final String policyNumber;
    private final String coverageType;
    private final BigDecimal surcharge;
    private final LocalDate validTill;
    private final Insurer insurer;

    public InsurancePolicy(String policyNumber, String coverageType, BigDecimal surcharge,
                           LocalDate validTill, Insurer insurer) {
        this.policyNumber = policyNumber;
        this.coverageType = coverageType;
        this.surcharge = surcharge;
        this.validTill = validTill;
        this.insurer = insurer;
    }

    public boolean checkCoverage(LocalDate date) {
        return !date.isAfter(validTill) && insurer.verifyPolicy(policyNumber);
    }

    public String getPolicyNumber() { return policyNumber; }
    public String getCoverageType() { return coverageType; }
    public BigDecimal getSurcharge() { return surcharge; }
}
