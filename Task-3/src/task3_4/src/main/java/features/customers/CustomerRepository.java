package features.customers;

import dao.jpa.impl.CustomerJpaDao;
import di.annotation.Component;
import di.annotation.Inject;
import di.annotation.Singleton;

import java.util.List;

@Component
@Singleton
public class CustomerRepository {

    @Inject
    private CustomerJpaDao dao;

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

    public boolean deleteCustomerById(long id) {
        return dao.deleteById(id);
    }

    public void restoreState(List<Customer> customerState) {
    }

    public void updateCustomer(Customer customer) {
        dao.update(customer);
    }
}
