public class CustomerTypeDiscount implements DiscountPolicy {
    private final String customerType;
    private final int percentage;

    public CustomerTypeDiscount(String customerType, int percentage) {
        if (customerType == null || percentage < 0 || percentage > 100)
            throw new IllegalArgumentException("Invalid discount");
        this.customerType = customerType;
        this.percentage = percentage;
    }

    public boolean appliesTo(Order order) { return customerType.equals(order.getCustomerType()); }

    public long apply(long totalCents) { return totalCents - totalCents * percentage / 100; }
}
