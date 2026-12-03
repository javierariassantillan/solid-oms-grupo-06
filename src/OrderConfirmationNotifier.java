public class OrderConfirmationNotifier {
    private final EmailSender emailSender;

    public OrderConfirmationNotifier() { this(new EmailNotification()); }

    public OrderConfirmationNotifier(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    public void notifyConfirmed(Order order) {
        emailSender.sendEmail("Order confirmed: " + order.getId());
    }
}
