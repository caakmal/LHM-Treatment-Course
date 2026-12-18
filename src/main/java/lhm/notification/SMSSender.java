package lhm.notification;

/** Bridge concrete implementor. Prints instead of using a real service. */
public class SMSSender implements MessageSender {
    private final String smsGateway;

    public SMSSender(String smsGateway) { this.smsGateway = smsGateway; }

    @Override
    public void sendMessage(String address, String text) {
        System.out.println("[SMS via " + smsGateway + " to " + address + "] " + text);
    }
}
