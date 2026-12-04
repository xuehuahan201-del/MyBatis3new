package dao;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import pojo.User;
import java.util.List;

@Repository("userDao")
@Mapper
public interface UserDao {
    public void addUser(User userBean);
    public void updateUser(User userBean);
    public void deleteUser(int id);
    public List<User> selectAllUser();
    public User selectUserById(int id);
    public List<User> selectUserByName(@Param("username") String username);
    User selectUserByNameOne(String username);

}
