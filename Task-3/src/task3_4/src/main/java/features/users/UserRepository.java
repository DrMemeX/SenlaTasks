package features.users;

import dao.jpa.impl.UserJpaDao;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserRepository {

    private final UserJpaDao dao;

    public UserRepository(UserJpaDao dao) {
        this.dao = dao;
    }

    public List<User> findAllUsers() {
        return dao.findAll();
    }

    public User findUserById(long id) {
        return dao.findById(id).orElse(null);
    }

    public User findUserByUsername(String username) {
        return dao.findByUsername(username).orElse(null);
    }

    public void addUser(User user) {
        dao.create(user);
    }

    public void updateUser(User user) {
        dao.update(user);
    }

    public boolean deleteUserById(long id) {
        return dao.deleteById(id);
    }

    public void restoreState(List<User> userState) {
    }
}