package lhm.notification;

/** Bridge concrete implementor. Prints instead of using a real service. */
public class EmailSender implements MessageSender {
    private final String emailServer;

    public EmailSender(String emailServer) { this.emailServer = emailServer; }

    @Override
    public void sendMessage(String address, String text) {
        System.out.println("[EMAIL via " + emailServer + " to " + address + "] " + text);
    }
}
