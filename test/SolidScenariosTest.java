import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

// Escenarios adicionales a las 8 pruebas de regresion originales.
public class SolidScenariosTest {
    private static int passed;

    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        passed++;
        System.out.println("PASS: " + name);
    }

    // Ejecuta la accion y devuelve lo que imprimio en consola.
    private static String captureOutput(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString().trim();
    }

    public static void main(String[] args) {
        // SRP: la factura y la notificacion salen de clases propias y conservan el formato
        Order order = new Order("S1", 10000, "REGULAR");
        check("Invoice format",
                new InvoiceGenerator().generate(order, 9500, 9500)
                        .equals("INVOICE S1 | total cents=9500 | collected cents=9500"));
        String email = captureOutput(() -> new OrderConfirmationNotifier(new EmailNotification()).notifyConfirmed(order));
        check("Email confirmation", email.equals("EMAIL: Order confirmed: S1"));
        // OCP: el descuento VIP se agrego como una politica nueva
        DiscountCalculator calculator = new DiscountCalculator();
        check("VIP discount 20%", calculator.finalAmount(new Order("S2", 10000, "VIP")) == 8000);
        check("Existing discounts unchanged",
                calculator.finalAmount(new Order("S3", 10000, "REGULAR")) == 9500
                        && calculator.finalAmount(new Order("S4", 10000, "PREMIUM")) == 9000);
        // LSP: las dos modalidades cumplen el mismo contrato, sin casos especiales
        Payment[] payments = { new CreditCardPayment(), new DeferredPayment() };
        for (Payment payment : payments) {
            long collected = payment.collectNow(9500);
            check("Payment contract " + payment.getClass().getSimpleName(),
                    collected >= 0 && collected <= 9500);
        }
        check("Immediate collects in full", new CreditCardPayment().collectNow(9500) == 9500);
        check("Deferred collects nothing now", new DeferredPayment().collectNow(18000) == 0);
        // ISP: un emisor de prueba solo implementa el metodo que se usa
        final StringBuilder sent = new StringBuilder();
        EmailSender recorder = new EmailSender() {
            public void sendEmail(String message) { sent.append(message); }
        };
        new OrderConfirmationNotifier(recorder).notifyConfirmed(new Order("S5", 10000, "REGULAR"));
        check("Notifier uses only EmailSender", sent.toString().equals("Order confirmed: S5"));
        // DIP: el mismo OrderService funciona con otro repositorio, sin cambiar su logica
        OrderService listService = new OrderService(new ListOrderRepository(),
                new DiscountCalculator(), new InvoiceGenerator(),
                new OrderConfirmationNotifier(new EmailNotification()));
        Order regular = new Order("L1", 10000, "REGULAR");
        Order premium = new Order("L2", 20000, "PREMIUM");
        check("Alt repo immediate payment", listService.processOrder(regular, new CreditCardPayment()) == 9500);
        check("Alt repo deferred payment", listService.processOrder(premium, new DeferredPayment()) == 0);
        check("Alt repo stored regular order", listService.findOrder("L1") == regular);
        check("Alt repo stored deferred order", listService.findOrder("L2") == premium);
        check("Alt repo unknown order", listService.findOrder("missing") == null);
//SCENARIOS
        System.out.println("Passed: " + passed);
    }
}
