public class OrderConfirmationNotifier {
    private final NotificationService notifications = new EmailNotification();

    public void notifyConfirmed(Order order) {
        notifications.sendEmail("Order confirmed: " + order.getId());
    }
}
