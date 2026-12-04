package dao;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;
import pojo.Goods;
import java.util.List;

@Repository("goodsBeanDao")
@Mapper
public interface GoodsDao {
    public void addGoods(Goods goodsBean);
    public void updateGoods(Goods goodsBean);
    public void deleteGoods(int id);
    public List<Goods> selectAllGoods();
    public Goods selectGoodsById(int id);
}
