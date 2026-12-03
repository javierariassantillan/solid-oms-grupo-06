public class DeferredPayment implements Payment {
    // Deferred orders collect nothing today; the full amount stays pending.
    public long collectNow(long amountCents) { return 0; }
}
