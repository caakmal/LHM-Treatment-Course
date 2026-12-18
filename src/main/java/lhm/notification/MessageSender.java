package lhm.notification;

/** Bridge implementor: how a message is delivered. */
public interface MessageSender {
    void sendMessage(String address, String text);
}
