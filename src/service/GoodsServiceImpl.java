package service;
import dao.GoodsDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pojo.Goods;
import service.GoodsService;
import java.util.List;

@Service
public class GoodsServiceImpl implements GoodsService {

    @Autowired
    private GoodsDao goodsDao;

    @Override
    public void addGoods(Goods goods) {
        goodsDao.addGoods(goods);
    }

    @Override
    public void updateGoods(Goods goods) {
        goodsDao.updateGoods(goods);
    }

    @Override
    public void deleteGoods(int id) {
        goodsDao.deleteGoods(id);
    }

    @Override
    public List<Goods> selectAllGoods() {
        return goodsDao.selectAllGoods();
    }

    @Override
    public Goods selectGoodsById(int id) {
        return goodsDao.selectGoodsById(id);
    }
}
