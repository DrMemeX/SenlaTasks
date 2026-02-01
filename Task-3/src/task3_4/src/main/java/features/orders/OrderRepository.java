package features.orders;

import dao.jpa.impl.OrderJpaDao;
import di.annotation.Component;
import di.annotation.Inject;
import di.annotation.Singleton;
import jakarta.persistence.EntityManager;

import java.util.List;

@Component
@Singleton
public class OrderRepository {

    @Inject
    private OrderJpaDao dao;

    public List<Order> findAllOrders() {
        return dao.findAll();
    }

    public Order findOrderById(long id) {
        return dao.findById(id).orElse(null);
    }

    public Order findOrderById(EntityManager em, long id) {
        return dao.findById(em, id).orElse(null);
    }

    public void addOrder(Order order) {
        dao.create(order);
    }

    public void addOrder(EntityManager em, Order order) {
        dao.create(em, order);
    }

    public void updateOrder(Order order) {
        dao.update(order);
    }

    public void updateOrder(EntityManager em, Order order) {
        dao.update(em, order);
    }

    public boolean deleteOrderById(long id) {
        return dao.deleteById(id);
    }

    public boolean deleteOrderById(EntityManager em, long id) {
        return dao.deleteById(em, id);
    }

    public void restoreState(List<Order> orderState) {
    }
}
