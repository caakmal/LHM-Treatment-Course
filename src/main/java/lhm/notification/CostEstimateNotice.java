package lhm.notification;

import java.math.BigDecimal;

public class CostEstimateNotice extends Notification {
    private final BigDecimal estimatedCost;

    public CostEstimateNotice(MessageSender sender, BigDecimal estimatedCost) {
        super(sender);
        this.estimatedCost = estimatedCost;
    }

    @Override
    protected String buildMessage() { return "Estimated cost: GBP " + estimatedCost; }
}
