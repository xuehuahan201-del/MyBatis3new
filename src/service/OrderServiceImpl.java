package service;
import dao.OrderDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pojo.Order;
import service.OrderService;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderDao orderDao;

    @Override
    public void addOrder(Order order) {
        orderDao.addOrder(order);
    }

    @Override
    public void updateOrder(Order order) {
        orderDao.updateOrder(order);
    }

    @Override
    public void deleteOrder(int id) {
        orderDao.deleteOrder(id);
    }

    @Override
    public List<Map<String, Object>> selectAllOrder() {
        return orderDao.selectAllOrder();
    }

    @Override
    public List<Map<String, Object>> selectOrderByUser(int uid) {
        return orderDao.selectOrderByUser(uid);
    }
}
