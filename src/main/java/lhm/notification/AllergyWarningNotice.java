package lhm.notification;

public class AllergyWarningNotice extends Notification {
    private final String allergyDetails;

    public AllergyWarningNotice(MessageSender sender, String allergyDetails) {
        super(sender);
        this.allergyDetails = allergyDetails;
    }

    @Override
    protected String buildMessage() { return "Allergy warning: " + allergyDetails; }
}
