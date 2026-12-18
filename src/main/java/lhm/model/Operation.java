package lhm.model;

import java.math.BigDecimal;

public class Operation extends Service {
    public static final BigDecimal THEATRE_FEE = new BigDecimal("200.00");
    private final int theatreNumber;

    public Operation(String id, String description, BigDecimal fee, int theatreNumber) {
        super(id, description, fee);
        this.theatreNumber = theatreNumber;
    }

    public int getTheatreNumber() { return theatreNumber; }

    @Override
    public BigDecimal getFee() { return baseFee().add(THEATRE_FEE); }
}
