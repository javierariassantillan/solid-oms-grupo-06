public class OrderConfirmationNotifier {
    private final EmailSender emailSender;

    public OrderConfirmationNotifier(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    public void notifyConfirmed(Order order) {
        emailSender.sendEmail("Order confirmed: " + order.getId());
    }
}
