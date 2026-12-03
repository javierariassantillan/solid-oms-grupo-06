import java.util.ArrayList;
import java.util.List;

public class DiscountCalculator {
    private final List<DiscountPolicy> policies;

    public DiscountCalculator() { this(DiscountPolicies.defaults()); }

    public DiscountCalculator(List<DiscountPolicy> policies) {
        this.policies = new ArrayList<>(policies);
    }

    public long finalAmount(Order order) {
        for (DiscountPolicy policy : policies) {
            if (policy.appliesTo(order)) {
                return policy.apply(order.getTotalCents());
            }
        }
        return order.getTotalCents();
    }
}
