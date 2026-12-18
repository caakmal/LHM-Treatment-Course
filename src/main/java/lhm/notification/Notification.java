package lhm.notification;

import java.time.LocalDate;
import java.util.UUID;

/** Bridge abstraction: what is said. */
public abstract class Notification {
    private final String notificationId = UUID.randomUUID().toString();
    private String message;
    private LocalDate dateSent;
    private MessageSender sender;

    protected Notification(MessageSender sender) { this.sender = sender; }

    public void setSender(MessageSender sender) { this.sender = sender; }

    public void send(String address) {
        message = buildMessage();
        sender.sendMessage(address, message);
        dateSent = LocalDate.now();
    }

    protected abstract String buildMessage();

    public String getNotificationId() { return notificationId; }
    public String getMessage() { return message; }
    public LocalDate getDateSent() { return dateSent; }
}
