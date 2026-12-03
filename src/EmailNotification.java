public class EmailNotification implements EmailSender {
    public void sendEmail(String message) { System.out.println("EMAIL: " + message); }
}
