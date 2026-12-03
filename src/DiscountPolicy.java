public interface DiscountPolicy {
    boolean appliesTo(Order order);
    long apply(long totalCents);
}
