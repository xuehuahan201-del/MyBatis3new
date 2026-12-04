package com.dhy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pojo.Goods;
import pojo.Order;
import pojo.OrderItem;
import pojo.User;
import service.GoodsService;
import service.OrderItemService;
import service.OrderService;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private OrderItemService orderItemService;

    @RequestMapping("/add")
    public String addOrder(Order order){
        orderService.addOrder(order);
        return "redirect:/order/findAll";
    }

    @RequestMapping("/update")
    public String updateOrder(Order order){
        orderService.updateOrder(order);
        return "redirect:/order/findAll";
    }

    @RequestMapping("/delete")
    public String deleteOrder(int id){
        orderService.deleteOrder(id);
        return "redirect:/order/findAll";
    }

    @RequestMapping("/findAll")
    public String findAll(Model model){
        List<Map<String,Object>> list = orderService.selectAllOrder();
        model.addAttribute("orderList",list);
        return "orderList";
    }

    @RequestMapping("/findByUser")
    public String findByUser(int uid,Model model){
        List<Map<String,Object>> list = orderService.selectOrderByUser(uid);
        model.addAttribute("orderList",list);
        return "orderList";
    }

    /**
     * 购买：一单可购买多个商品。
     * 表单参数形如 nums[商品id]=数量，数量为 0 的商品视为不购买。
     */
    @RequestMapping("/buy")
    public String buy(@RequestParam Map<String,String> params, HttpSession session){
        User user = (User) session.getAttribute("user");
        if (user == null){
            return "redirect:/login.jsp";
        }

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        for (Map.Entry<String,String> e : params.entrySet()){
            String key = e.getKey();
            if (!key.startsWith("nums[")){
                continue;
            }
            int gid = Integer.parseInt(key.substring(5, key.length() - 1));
            int num = Integer.parseInt(e.getValue());
            if (num <= 0){
                continue;
            }
            Goods goods = goodsService.selectGoodsById(gid);
            // 用 BigDecimal 从字符串算，避免 double 累加出现 8.700000000000001 这类精度尾巴
            total = total.add(new BigDecimal(goods.getPrice()).multiply(new BigDecimal(num)));
            OrderItem item = new OrderItem();
            item.setGid(gid);
            item.setNum(num);
            item.setPrice(goods.getPrice());   // 记录下单时的单价
            items.add(item);
        }
        // 一件商品都没选，直接回商品列表
        if (items.isEmpty()){
            return "redirect:/goods/findAll";
        }

        Order order = new Order();
        order.setUid(user.getId());
        order.setOrdertime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        order.setTotal(total.toPlainString());
        orderService.addOrder(order);

        // 依赖 addOrder 的 useGeneratedKeys 回填，此处才能拿到新订单id
        for (OrderItem item : items){
            item.setOid(order.getId());
            orderItemService.addOrderItem(item);
        }
        return "redirect:/order/findAll";
    }
}