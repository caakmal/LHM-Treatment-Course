package lhm.notification;

import java.time.LocalDate;

public class StartConfirmationNotice extends Notification {
    private final LocalDate courseStartDate;

    public StartConfirmationNotice(MessageSender sender, LocalDate courseStartDate) {
        super(sender);
        this.courseStartDate = courseStartDate;
    }

    @Override
    protected String buildMessage() { return "Treatment course started on " + courseStartDate; }
}
