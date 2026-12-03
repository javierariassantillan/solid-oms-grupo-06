public class InvoiceGenerator {
    public String generate(Order order, long amountCents, long collectedCents) {
        return "INVOICE " + order.getId() + " | total cents=" + amountCents
                + " | collected cents=" + collectedCents;
    }
}
