package service;
import pojo.User;
import java.util.List;
import java.util.Map;

public interface UserService {
    void addUser(User user);
    void updateUser(User user);
    void deleteUser(int id);
    List<User> selectAllUser();
    User selectUserById(int id);
    List<User> selectUserByName(String username);
    User selectUserByNameOne(String username);

}
