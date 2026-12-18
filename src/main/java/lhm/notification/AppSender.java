package lhm.notification;

/** Bridge concrete implementor. Prints instead of using a real service. */
public class AppSender implements MessageSender {
    private final String appServiceUrl;

    public AppSender(String appServiceUrl) { this.appServiceUrl = appServiceUrl; }

    @Override
    public void sendMessage(String address, String text) {
        System.out.println("[APP via " + appServiceUrl + " to " + address + "] " + text);
    }
}
