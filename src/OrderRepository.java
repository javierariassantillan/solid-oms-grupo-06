public interface OrderRepository {
    void save(Order order);
    Order find(String id);
}
