package features.orders;

import dao.jpa.impl.OrderJpaDao;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public class OrderRepository {

    private final OrderJpaDao dao;

    public OrderRepository(OrderJpaDao dao) {
        this.dao = dao;
    }

    public List<Order> findAllOrders() {
        return dao.findAll();
    }

    public Order findOrderById(long id) {
        return dao.findById(id).orElse(null);
    }

    public List<Order> findOrdersByCustomerId(long customerId) {
        return dao.findByCustomerId(customerId);
    }

    public List<Order> findOrdersByUserId(long userId) {
        return dao.findByUserId(userId);
    }

    public void addOrder(Order order) {
        dao.create(order);
    }

    public void updateOrder(Order order) {
        dao.update(order);
    }

    public boolean deleteOrderById(long id) {
        return dao.deleteById(id);
    }

    public boolean hasOrdersForCustomer(long customerId) {
        return dao.existsByCustomerId(customerId);
    }

    public void restoreState(List<Order> orderState) {
    }
}
