public class Main {
    public static void main(String[] args) {
        // Las dependencias se crean aqui y se entregan a OrderService.
        OrderService service = new OrderService(
                new MemoryOrderRepository(),
                new DiscountCalculator(),
                new InvoiceGenerator(),
                new OrderConfirmationNotifier(new EmailNotification()));
        service.processOrder(new Order("A01", 10000, "REGULAR"), new CreditCardPayment());
        service.processOrder(new Order("A02", 20000, "PREMIUM"), new DeferredPayment());
    }
}
