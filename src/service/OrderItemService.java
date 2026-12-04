package service;
import pojo.Goods;
import pojo.OrderItem;
import java.util.List;
import java.util.Map;

public interface OrderItemService {
    void addOrderItem(OrderItem orderItem);
    void updateOrderItem(OrderItem orderItem);
    void deleteOrderItem(int id);
    List<Map<String,Object>> selectAllOrderItem();
    List<Map<String,Object>> selectOrderItemByOrder(int oid);
    List<Goods> selectGoodsByOrder(int oid);
}

