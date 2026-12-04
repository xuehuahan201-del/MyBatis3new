package service;
import dao.OrderItemDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pojo.Goods;
import pojo.OrderItem;
import service.OrderItemService;
import java.util.List;
import java.util.Map;

@Service
public class OrderItemServiceImpl implements OrderItemService {

    @Autowired
    private OrderItemDao orderItemDao;

    @Override
    public void addOrderItem(OrderItem orderItem) {
        orderItemDao.addOrderItem(orderItem);
    }

    @Override
    public void updateOrderItem(OrderItem orderItem) {
        orderItemDao.updateOrderItem(orderItem);
    }

    @Override
    public void deleteOrderItem(int id) {
        orderItemDao.deleteOrderItem(id);
    }

    @Override
    public List<Map<String, Object>> selectAllOrderItem() {
        return orderItemDao.selectAllOrderItem();
    }

    @Override
    public List<Map<String, Object>> selectOrderItemByOrder(int oid) {
        return orderItemDao.selectOrderItemByOrder(oid);
    }

    @Override
    public List<Goods> selectGoodsByOrder(int oid) {
        return orderItemDao.selectGoodsByOrder(oid);
    }
}
