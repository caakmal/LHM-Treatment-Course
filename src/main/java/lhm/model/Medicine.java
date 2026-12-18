package lhm.model;

import java.math.BigDecimal;

public class Medicine extends Service {
    private final String medicineName;
    private final String dose;
    private final String ingredient;

    public Medicine(String id, String medicineName, String dose, String ingredient, BigDecimal fee) {
        super(id, medicineName, fee);
        this.medicineName = medicineName;
        this.dose = dose;
        this.ingredient = ingredient;
    }

    public String getMedicineName() { return medicineName; }
    public String getDose() { return dose; }
    public String getIngredient() { return ingredient; }

    @Override
    public BigDecimal getFee() { return baseFee(); }
}
