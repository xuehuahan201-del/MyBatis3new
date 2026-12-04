package dao;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;
import pojo.OrderItem;
import pojo.Goods;
import java.util.List;
import java.util.Map;

@Repository("orderItemDao")
@Mapper
public interface OrderItemDao {
    public void addOrderItem(OrderItem orderItem);
    public void updateOrderItem(OrderItem orderItem);
    public void deleteOrderItem(int id);
    public List<Map<String,Object>> selectAllOrderItem();
    public List<Map<String,Object>> selectOrderItemByOrder(int oid);
    public List<Goods> selectGoodsByOrder(int oid);
}
