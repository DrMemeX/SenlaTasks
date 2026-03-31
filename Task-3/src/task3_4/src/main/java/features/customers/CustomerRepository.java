package features.customers;

import dao.jpa.impl.CustomerJpaDao;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public class CustomerRepository {

    private final CustomerJpaDao dao;
    public CustomerRepository(CustomerJpaDao dao) {
        this.dao = dao;
    }

    public List<Customer> findAllCustomers() {
        return dao.findAll();
    }

    public Customer findCustomerById(long id) {
        return dao.findById(id).orElse(null);
    }

    public Customer findCustomerByEmail(String email) {
        return dao.findByEmail(email).orElse(null);
    }

    public void addCustomer(Customer customer) {
        dao.create(customer);
    }

    public void updateCustomer(Customer customer) {
        dao.update(customer);
    }

    public boolean deleteCustomerById(long id) {
        return dao.deleteById(id);
    }

    public void restoreState(List<Customer> customerState) {
    }
}
