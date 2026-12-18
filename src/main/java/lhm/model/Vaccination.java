package lhm.model;

import java.math.BigDecimal;

public class Vaccination extends Service {
    private final String vaccineName;

    public Vaccination(String id, String vaccineName, BigDecimal fee) {
        super(id, "Vaccination: " + vaccineName, fee);
        this.vaccineName = vaccineName;
    }

    public String getVaccineName() { return vaccineName; }

    @Override
    public BigDecimal getFee() { return baseFee(); }
}
