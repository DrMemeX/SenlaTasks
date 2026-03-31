package features.users;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getAllUsers_shouldReturnAllUsers() {
        List<User> users = List.of(
                createUser(1L, "ivan_admin", "ivan@mail.ru", "ADMIN"),
                createUser(2L, "anna_user", "anna@mail.ru", "USER")
        );

        when(userRepository.findAllUsers()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("ivan_admin", result.get(0).getUsername());
        assertEquals("anna_user", result.get(1).getUsername());

        verify(userRepository).findAllUsers();
    }

    @Test
    void getAllUsers_shouldReturnEmptyList_whenNoUsersExist() {
        when(userRepository.findAllUsers()).thenReturn(List.of());

        List<User> result = userService.getAllUsers();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userRepository).findAllUsers();
    }

    @Test
    void getUserById_shouldReturnUser_whenUserExists() {
        User user = createUser(1L, "ivan_admin", "ivan@mail.ru", "ADMIN");

        when(userRepository.findUserById(1L)).thenReturn(user);

        User result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("ivan_admin", result.getUsername());
        assertEquals("ivan@mail.ru", result.getEmail());

        verify(userRepository).findUserById(1L);
    }

    @Test
    void getUserById_shouldReturnNull_whenUserDoesNotExist() {
        when(userRepository.findUserById(99L)).thenReturn(null);

        User result = userService.getUserById(99L);

        assertEquals(null, result);

        verify(userRepository).findUserById(99L);
    }

    @Test
    void getUserByUsername_shouldReturnUser_whenUserExists() {
        User user = createUser(1L, "ivan_admin", "ivan@mail.ru", "ADMIN");

        when(userRepository.findUserByUsername("ivan_admin")).thenReturn(user);

        User result = userService.getUserByUsername("ivan_admin");

        assertNotNull(result);
        assertEquals("ivan_admin", result.getUsername());
        assertEquals("ADMIN", result.getRole());

        verify(userRepository).findUserByUsername("ivan_admin");
    }

    @Test
    void getUserByUsername_shouldReturnNull_whenUserDoesNotExist() {
        when(userRepository.findUserByUsername("net_takogo")).thenReturn(null);

        User result = userService.getUserByUsername("net_takogo");

        assertEquals(null, result);

        verify(userRepository).findUserByUsername("net_takogo");
    }

    @Test
    void addUser_shouldCallRepository() {
        User user = createUser(null, "noviy_user", "new@mail.ru", "USER");

        userService.addUser(user);

        verify(userRepository).addUser(user);
    }

    @Test
    void updateUser_shouldCallRepository() {
        User user = createUser(1L, "ivan_admin", "ivan_new@mail.ru", "ADMIN");

        userService.updateUser(user);

        verify(userRepository).updateUser(user);
    }

    @Test
    void deleteUserById_shouldReturnTrue_whenUserDeleted() {
        when(userRepository.deleteUserById(1L)).thenReturn(true);

        boolean result = userService.deleteUserById(1L);

        assertTrue(result);
        verify(userRepository).deleteUserById(1L);
    }

    @Test
    void deleteUserById_shouldReturnFalse_whenUserNotDeleted() {
        when(userRepository.deleteUserById(99L)).thenReturn(false);

        boolean result = userService.deleteUserById(99L);

        assertFalse(result);
        verify(userRepository).deleteUserById(99L);
    }

    private User createUser(Long id, String username, String email, String role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword("пароль123");
        user.setEmail(email);
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.of(2026, 3, 31, 12, 0));
        user.setUpdatedAt(LocalDateTime.of(2026, 3, 31, 12, 0));
        return user;
    }
}