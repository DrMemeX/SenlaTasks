package features.customers;

import cvs.applier.CustomerCsvDtoApplier;
import cvs.exporter.CustomerCsvExporter;
import cvs.importer.CustomerCsvImporter;
import exceptions.domain.CustomerNotFoundException;
import exceptions.domain.DomainException;
import features.orders.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository repo;
    private final OrderRepository orderRepo;
    public CustomerService(CustomerRepository repo, OrderRepository orderRepo) {
        this.repo = repo;
        this.orderRepo = orderRepo;
    }

    public CustomerRepository getRepo() {
        return repo;
    }

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return repo.findAllCustomers();
    }

    @Transactional(readOnly = true)
    public Customer getCustomerById(long id) {
        Customer customer = repo.findCustomerById(id);
        if (customer == null) {
            throw new CustomerNotFoundException(id);
        }
        return customer;
    }

    @Transactional(readOnly = true)
    public Customer getCustomerByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new DomainException("Email клиента обязателен.");
        }

        Customer customer = repo.findCustomerByEmail(email);
        if (customer == null) {
            throw new DomainException(
                    "Клиент с email \"" + email + "\" не найден."
            );
        }
        return customer;
    }

    @Transactional
    public void addCustomer(Customer customer) {
        if (customer == null) {
            throw new DomainException("Ошибка: customer=null");
        }
        if (customer.getEmail() == null || customer.getEmail().isBlank()) {
            throw new DomainException("Email клиента обязателен.");
        }
        if (customer.getName() == null || customer.getName().isBlank()) {
            throw new DomainException("Имя клиента обязательно.");
        }

        repo.addCustomer(customer);
    }

    @Transactional
    public void updateCustomer(Customer incoming) {
        if (incoming == null) {
            throw new DomainException("Ошибка: customer=null");
        }
        if (incoming.getId() == 0) {
            throw new DomainException("Ошибка: нельзя обновить клиента без id");
        }

        Customer existing = repo.findCustomerById(incoming.getId());
        if (existing == null) {
            throw new CustomerNotFoundException(incoming.getId());
        }

        if (incoming.getEmail() == null || incoming.getEmail().isBlank()) {
            throw new DomainException("Email клиента обязателен.");
        }
        if (incoming.getName() == null || incoming.getName().isBlank()) {
            throw new DomainException("Имя клиента обязательно.");
        }

        existing.setName(incoming.getName());
        existing.setPhone(incoming.getPhone());
        existing.setEmail(incoming.getEmail());
        existing.setAddress(incoming.getAddress());

        repo.updateCustomer(existing);
    }

    @Transactional
    public void deleteCustomer(long id) {
        Customer existing = repo.findCustomerById(id);
        if (existing == null) {
            throw new CustomerNotFoundException(id);
        }
        if (orderRepo.hasOrdersForCustomer(id)) {
            throw new DomainException("Нельзя удалить клиента ID=" + id + ": у него есть заказы.");
        }
        boolean removed = repo.deleteCustomerById(id);
        if (!removed) {
            throw new CustomerNotFoundException(id);
        }
    }


        public void importCustomersFromCsv(String filePath,
                                       CustomerCsvImporter importer,
                                       CustomerCsvDtoApplier applier) {
        List<CustomerCsvDto> dtos = importer.importFrom(filePath);
        for (CustomerCsvDto dto : dtos) {
            applier.apply(dto);
        }
    }

    public void exportCustomersToCsv(String filePath,
                                     CustomerCsvExporter exporter) {
        exporter.exportTo(filePath, repo.findAllCustomers());
    }
}
