package ru.senla.web.controller.admin;

import features.customers.Customer;
import features.customers.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.senla.web.dto.customer.CustomerDto;
import ru.senla.web.dto.customer.CustomerUpsertDto;
import ru.senla.web.mapper.CustomerMapper;

import java.util.List;
@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

    private final CustomerService customerService;

    public AdminCustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<CustomerDto>> getAll() {
        List<CustomerDto> customers = customerService.getAllCustomers().stream()
                .map(CustomerMapper::toDto)
                .toList();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDto> getById(@PathVariable long id) {
        Customer customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(CustomerMapper.toDto(customer));
    }

    @GetMapping("/by-email")
    public ResponseEntity<CustomerDto> getByEmail(@RequestParam String email) {
        Customer customer = customerService.getCustomerByEmail(email);
        return ResponseEntity.ok(CustomerMapper.toDto(customer));
    }

    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody CustomerUpsertDto dto) {
        Customer customer = CustomerMapper.fromUpsert(dto);
        customerService.addCustomer(customer);
        return ResponseEntity.status(201).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable long id,
                                       @Valid @RequestBody CustomerUpsertDto dto) {
        Customer customer = CustomerMapper.fromUpsert(id, dto);
        customerService.updateCustomer(customer);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}