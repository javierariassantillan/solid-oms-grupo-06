// Contrato comun de todas las modalidades de pago:
// recibe un monto positivo en centavos y devuelve lo que se cobra ahora,
// un valor entre 0 y ese monto. Lo que no se cobra ahora queda pendiente.
public interface Payment {
    long collectNow(long amountCents);
}
