package service;
import pojo.Goods;
import java.util.List;

public interface GoodsService {
    void addGoods(Goods goods);
    void updateGoods(Goods goods);
    void deleteGoods(int id);
    List<Goods> selectAllGoods();
    Goods selectGoodsById(int id);
}
