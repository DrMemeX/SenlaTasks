package features.customers;

import exceptions.domain.CustomerNotFoundException;
import exceptions.domain.DomainException;
import features.orders.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository repo;

    @Mock
    private OrderRepository orderRepo;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void getAllCustomers_shouldReturnAllCustomers() {
        List<Customer> customers = List.of(
                createCustomer(1L, "Иван Петров", "+79990000001", "ivan@mail.ru", "Москва"),
                createCustomer(2L, "Анна Смирнова", "+79990000002", "anna@mail.ru", "Санкт-Петербург")
        );

        when(repo.findAllCustomers()).thenReturn(customers);

        List<Customer> result = customerService.getAllCustomers();

        assertEquals(2, result.size());
        assertEquals("Иван Петров", result.get(0).getName());
        assertEquals("Анна Смирнова", result.get(1).getName());
        verify(repo).findAllCustomers();
    }

    @Test
    void getAllCustomers_shouldReturnEmptyList_whenNoCustomersExist() {
        when(repo.findAllCustomers()).thenReturn(List.of());

        List<Customer> result = customerService.getAllCustomers();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repo).findAllCustomers();
    }

    @Test
    void getCustomerById_shouldReturnCustomer_whenCustomerExists() {
        Customer customer = createCustomer(1L, "Иван Петров", "+79990000001", "ivan@mail.ru", "Москва");

        when(repo.findCustomerById(1L)).thenReturn(customer);

        Customer result = customerService.getCustomerById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Иван Петров", result.getName());
        verify(repo).findCustomerById(1L);
    }

    @Test
    void getCustomerById_shouldThrowCustomerNotFoundException_whenCustomerDoesNotExist() {
        when(repo.findCustomerById(99L)).thenReturn(null);

        assertThrows(CustomerNotFoundException.class, () -> customerService.getCustomerById(99L));

        verify(repo).findCustomerById(99L);
    }

    @Test
    void getCustomerByEmail_shouldReturnCustomer_whenCustomerExists() {
        Customer customer = createCustomer(1L, "Иван Петров", "+79990000001", "ivan@mail.ru", "Москва");

        when(repo.findCustomerByEmail("ivan@mail.ru")).thenReturn(customer);

        Customer result = customerService.getCustomerByEmail("ivan@mail.ru");

        assertNotNull(result);
        assertEquals("Иван Петров", result.getName());
        assertEquals("ivan@mail.ru", result.getEmail());
        verify(repo).findCustomerByEmail("ivan@mail.ru");
    }

    @Test
    void getCustomerByEmail_shouldThrowDomainException_whenEmailIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.getCustomerByEmail(null)
        );

        assertEquals("Email клиента обязателен.", ex.getMessage());
        verify(repo, never()).findCustomerByEmail(any());
    }

    @Test
    void getCustomerByEmail_shouldThrowDomainException_whenEmailIsBlank() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.getCustomerByEmail("   ")
        );

        assertEquals("Email клиента обязателен.", ex.getMessage());
        verify(repo, never()).findCustomerByEmail(any());
    }

    @Test
    void getCustomerByEmail_shouldThrowDomainException_whenCustomerDoesNotExist() {
        when(repo.findCustomerByEmail("net@mail.ru")).thenReturn(null);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.getCustomerByEmail("net@mail.ru")
        );

        assertEquals("Клиент с email \"net@mail.ru\" не найден.", ex.getMessage());
        verify(repo).findCustomerByEmail("net@mail.ru");
    }

    @Test
    void addCustomer_shouldAddCustomer_whenCustomerIsValid() {
        Customer customer = createCustomer(0L, "Иван Петров", "+79990000001", "ivan@mail.ru", "Москва");

        assertDoesNotThrow(() -> customerService.addCustomer(customer));

        verify(repo).addCustomer(customer);
    }

    @Test
    void addCustomer_shouldThrowDomainException_whenCustomerIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.addCustomer(null)
        );

        assertEquals("Ошибка: customer=null", ex.getMessage());
        verify(repo, never()).addCustomer(any());
    }

    @Test
    void addCustomer_shouldThrowDomainException_whenEmailIsNull() {
        Customer customer = createCustomer(0L, "Иван Петров", "+79990000001", null, "Москва");

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.addCustomer(customer)
        );

        assertEquals("Email клиента обязателен.", ex.getMessage());
        verify(repo, never()).addCustomer(any());
    }

    @Test
    void addCustomer_shouldThrowDomainException_whenEmailIsBlank() {
        Customer customer = createCustomer(0L, "Иван Петров", "+79990000001", "   ", "Москва");

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.addCustomer(customer)
        );

        assertEquals("Email клиента обязателен.", ex.getMessage());
        verify(repo, never()).addCustomer(any());
    }

    @Test
    void addCustomer_shouldThrowDomainException_whenNameIsNull() {
        Customer customer = createCustomer(0L, null, "+79990000001", "ivan@mail.ru", "Москва");

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.addCustomer(customer)
        );

        assertEquals("Имя клиента обязательно.", ex.getMessage());
        verify(repo, never()).addCustomer(any());
    }

    @Test
    void addCustomer_shouldThrowDomainException_whenNameIsBlank() {
        Customer customer = createCustomer(0L, "   ", "+79990000001", "ivan@mail.ru", "Москва");

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.addCustomer(customer)
        );

        assertEquals("Имя клиента обязательно.", ex.getMessage());
        verify(repo, never()).addCustomer(any());
    }

    @Test
    void updateCustomer_shouldUpdateExistingCustomer() {
        Customer existing = createCustomer(1L, "Старое имя", "+79990000000", "old@mail.ru", "Старый адрес");
        Customer incoming = createCustomer(1L, "Иван Петров", "+79990000001", "ivan@mail.ru", "Москва");

        when(repo.findCustomerById(1L)).thenReturn(existing);

        assertDoesNotThrow(() -> customerService.updateCustomer(incoming));

        assertEquals("Иван Петров", existing.getName());
        assertEquals("+79990000001", existing.getPhone());
        assertEquals("ivan@mail.ru", existing.getEmail());
        assertEquals("Москва", existing.getAddress());

        verify(repo).findCustomerById(1L);
        verify(repo).updateCustomer(existing);
    }

    @Test
    void updateCustomer_shouldThrowDomainException_whenCustomerIsNull() {
        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.updateCustomer(null)
        );

        assertEquals("Ошибка: customer=null", ex.getMessage());
        verify(repo, never()).findCustomerById(anyLong());
        verify(repo, never()).updateCustomer(any());
    }

    @Test
    void updateCustomer_shouldThrowDomainException_whenCustomerIdIsZero() {
        Customer customer = createCustomer(0L, "Иван Петров", "+79990000001", "ivan@mail.ru", "Москва");

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.updateCustomer(customer)
        );

        assertEquals("Ошибка: нельзя обновить клиента без id", ex.getMessage());
        verify(repo, never()).findCustomerById(anyLong());
        verify(repo, never()).updateCustomer(any());
    }

    @Test
    void updateCustomer_shouldThrowCustomerNotFoundException_whenCustomerDoesNotExist() {
        Customer incoming = createCustomer(10L, "Иван Петров", "+79990000001", "ivan@mail.ru", "Москва");

        when(repo.findCustomerById(10L)).thenReturn(null);

        assertThrows(CustomerNotFoundException.class, () -> customerService.updateCustomer(incoming));

        verify(repo).findCustomerById(10L);
        verify(repo, never()).updateCustomer(any());
    }

    @Test
    void updateCustomer_shouldThrowDomainException_whenEmailIsNull() {
        Customer existing = createCustomer(1L, "Старое имя", "+79990000000", "old@mail.ru", "Старый адрес");
        Customer incoming = createCustomer(1L, "Иван Петров", "+79990000001", null, "Москва");

        when(repo.findCustomerById(1L)).thenReturn(existing);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.updateCustomer(incoming)
        );

        assertEquals("Email клиента обязателен.", ex.getMessage());
        verify(repo).findCustomerById(1L);
        verify(repo, never()).updateCustomer(any());
    }

    @Test
    void updateCustomer_shouldThrowDomainException_whenEmailIsBlank() {
        Customer existing = createCustomer(1L, "Старое имя", "+79990000000", "old@mail.ru", "Старый адрес");
        Customer incoming = createCustomer(1L, "Иван Петров", "+79990000001", "   ", "Москва");

        when(repo.findCustomerById(1L)).thenReturn(existing);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.updateCustomer(incoming)
        );

        assertEquals("Email клиента обязателен.", ex.getMessage());
        verify(repo).findCustomerById(1L);
        verify(repo, never()).updateCustomer(any());
    }

    @Test
    void updateCustomer_shouldThrowDomainException_whenNameIsNull() {
        Customer existing = createCustomer(1L, "Старое имя", "+79990000000", "old@mail.ru", "Старый адрес");
        Customer incoming = createCustomer(1L, null, "+79990000001", "ivan@mail.ru", "Москва");

        when(repo.findCustomerById(1L)).thenReturn(existing);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.updateCustomer(incoming)
        );

        assertEquals("Имя клиента обязательно.", ex.getMessage());
        verify(repo).findCustomerById(1L);
        verify(repo, never()).updateCustomer(any());
    }

    @Test
    void updateCustomer_shouldThrowDomainException_whenNameIsBlank() {
        Customer existing = createCustomer(1L, "Старое имя", "+79990000000", "old@mail.ru", "Старый адрес");
        Customer incoming = createCustomer(1L, "   ", "+79990000001", "ivan@mail.ru", "Москва");

        when(repo.findCustomerById(1L)).thenReturn(existing);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.updateCustomer(incoming)
        );

        assertEquals("Имя клиента обязательно.", ex.getMessage());
        verify(repo).findCustomerById(1L);
        verify(repo, never()).updateCustomer(any());
    }

    @Test
    void deleteCustomer_shouldDeleteCustomer_whenCustomerExistsAndHasNoOrders() {
        Customer existing = createCustomer(1L, "Иван Петров", "+79990000001", "ivan@mail.ru", "Москва");

        when(repo.findCustomerById(1L)).thenReturn(existing);
        when(orderRepo.hasOrdersForCustomer(1L)).thenReturn(false);
        when(repo.deleteCustomerById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> customerService.deleteCustomer(1L));

        verify(repo).findCustomerById(1L);
        verify(orderRepo).hasOrdersForCustomer(1L);
        verify(repo).deleteCustomerById(1L);
    }

    @Test
    void deleteCustomer_shouldThrowCustomerNotFoundException_whenCustomerDoesNotExistBeforeDelete() {
        when(repo.findCustomerById(99L)).thenReturn(null);

        assertThrows(CustomerNotFoundException.class, () -> customerService.deleteCustomer(99L));

        verify(repo).findCustomerById(99L);
        verify(orderRepo, never()).hasOrdersForCustomer(anyLong());
        verify(repo, never()).deleteCustomerById(anyLong());
    }

    @Test
    void deleteCustomer_shouldThrowDomainException_whenCustomerHasOrders() {
        Customer existing = createCustomer(1L, "Иван Петров", "+79990000001", "ivan@mail.ru", "Москва");

        when(repo.findCustomerById(1L)).thenReturn(existing);
        when(orderRepo.hasOrdersForCustomer(1L)).thenReturn(true);

        DomainException ex = assertThrows(
                DomainException.class,
                () -> customerService.deleteCustomer(1L)
        );

        assertEquals("Нельзя удалить клиента ID=1: у него есть заказы.", ex.getMessage());
        verify(repo).findCustomerById(1L);
        verify(orderRepo).hasOrdersForCustomer(1L);
        verify(repo, never()).deleteCustomerById(anyLong());
    }

    @Test
    void deleteCustomer_shouldThrowCustomerNotFoundException_whenDeleteReturnedFalse() {
        Customer existing = createCustomer(1L, "Иван Петров", "+79990000001", "ivan@mail.ru", "Москва");

        when(repo.findCustomerById(1L)).thenReturn(existing);
        when(orderRepo.hasOrdersForCustomer(1L)).thenReturn(false);
        when(repo.deleteCustomerById(1L)).thenReturn(false);

        assertThrows(CustomerNotFoundException.class, () -> customerService.deleteCustomer(1L));

        verify(repo).findCustomerById(1L);
        verify(orderRepo).hasOrdersForCustomer(1L);
        verify(repo).deleteCustomerById(1L);
    }

    private Customer createCustomer(long id, String name, String phone, String email, String address) {
        return new Customer(id, name, phone, email, address);
    }
}