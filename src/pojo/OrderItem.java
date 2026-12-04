package pojo;

public class OrderItem {
    private int id;
    private int oid;
    private int gid;
    private int num;
    private String price;   // 下单时的单价，对应 order_item.price

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getOid() {
        return oid;
    }
    public void setOid(int oid) {
        this.oid = oid;
    }
    public int getGid() {
        return gid;
    }
    public void setGid(int gid) {
        this.gid = gid;
    }
    public int getNum() {
        return num;
    }
    public void setNum(int num) {
        this.num = num;
    }
    public String getPrice() {
        return price;
    }
    public void setPrice(String price) {
        this.price = price;
    }
}
