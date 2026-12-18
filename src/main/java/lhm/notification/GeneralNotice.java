package lhm.notification;

/** Carries free text for sendNotification(courseId, message). */
public class GeneralNotice extends Notification {
    private final String text;

    public GeneralNotice(MessageSender sender, String text) {
        super(sender);
        this.text = text;
    }

    @Override
    protected String buildMessage() { return text; }
}
