package pojo;

import org.hibernate.validator.constraints.NotBlank;

public class Goods {
    private int id;
    @NotBlank(message = "商品名称不能为空")
    private String name;
    private String price;
    private String count;

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getPrice() {
        return price;
    }
    public void setPrice(String price) {
        this.price = price;
    }
    public String getCount() {
        return count;
    }
    public void setCount(String count) {
        this.count = count;
    }
}
