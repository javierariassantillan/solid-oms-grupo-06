public class CreditCardPayment implements Payment {
    // Immediate payment collects the full amount now.
    public long collectNow(long amountCents) { return amountCents; }
}
