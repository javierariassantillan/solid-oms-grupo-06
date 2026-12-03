import java.util.Arrays;
import java.util.List;

// Catalogo de descuentos vigentes. Un descuento nuevo se registra aqui,
// sin tocar la logica de DiscountCalculator.
public final class DiscountPolicies {
    private DiscountPolicies() { }

    public static List<DiscountPolicy> defaults() {
        return Arrays.<DiscountPolicy>asList(
                new CustomerTypeDiscount("REGULAR", 5),
                new CustomerTypeDiscount("PREMIUM", 10),
                new CustomerTypeDiscount("VIP", 20));
    }
}
