package ru.senla.web.mapper;

import features.customers.Customer;
import ru.senla.web.dto.customer.CustomerDto;
import ru.senla.web.dto.customer.CustomerUpsertDto;

public final class CustomerMapper {
    private CustomerMapper() {
    }

    public static CustomerDto toDto(Customer customer) {
        if (customer == null) return null;
        CustomerDto dto = new CustomerDto();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setPhone(customer.getPhone());
        dto.setEmail(customer.getEmail());
        dto.setAddress(customer.getAddress());
        return dto;
    }

    public static Customer fromUpsert(CustomerUpsertDto dto) {
        if (dto == null) return null;
        return new Customer(
                dto.getName(),
                dto.getPhone(),
                dto.getEmail(),
                dto.getAddress()
        );
    }

    public static Customer fromUpsert(long id, CustomerUpsertDto dto) {
        if (dto == null) return null;
        return new Customer(
                id,
                dto.getName(),
                dto.getPhone(),
                dto.getEmail(),
                dto.getAddress()
        );
    }
}