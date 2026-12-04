package dao;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;
import pojo.Order;
import java.util.List;
import java.util.Map;

@Repository("orderDao")
@Mapper
public interface OrderDao {
    public void addOrder(Order order);
    public void updateOrder(Order order);
    public void deleteOrder(int id);
    public List<Map<String,Object>> selectAllOrder();
    public List<Map<String,Object>> selectOrderByUser(int uid);
}
