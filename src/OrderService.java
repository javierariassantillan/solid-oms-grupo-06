import java.util.Objects;

public class OrderService {
    private final OrderRepository repository;
    private final DiscountCalculator discounts;
    private final InvoiceGenerator invoices;
    private final OrderConfirmationNotifier notifier;

    public OrderService(OrderRepository repository, DiscountCalculator discounts,
                        InvoiceGenerator invoices, OrderConfirmationNotifier notifier) {
        this.repository = Objects.requireNonNull(repository);
        this.discounts = Objects.requireNonNull(discounts);
        this.invoices = Objects.requireNonNull(invoices);
        this.notifier = Objects.requireNonNull(notifier);
    }

    public long processOrder(Order order, Payment payment) {
        long amount = discounts.finalAmount(order);
        long collected = payment.collectNow(amount);
        repository.save(order);
        System.out.println(invoices.generate(order, amount, collected));
        notifier.notifyConfirmed(order);
        return collected;
    }

    public Order findOrder(String id) { return repository.find(id); }
}
