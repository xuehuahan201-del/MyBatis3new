package service;
import pojo.Order;
import java.util.List;
import java.util.Map;

public interface OrderService {
    void addOrder(Order order);
    void updateOrder(Order order);
    void deleteOrder(int id);
    List<Map<String,Object>> selectAllOrder();
    List<Map<String,Object>> selectOrderByUser(int uid);
}
