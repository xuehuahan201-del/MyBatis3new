package com.dhy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import pojo.Goods;
import pojo.OrderItem;
import service.OrderItemService;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/orderItem")
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;

    @RequestMapping("/add")
    public String addOrderItem(OrderItem orderItem){
        orderItemService.addOrderItem(orderItem);
        return "redirect:/orderItem/findAll";
    }

    @RequestMapping("/update")
    public String updateOrderItem(OrderItem orderItem){
        orderItemService.updateOrderItem(orderItem);
        return "redirect:/orderItem/findAll";
    }

    @RequestMapping("/delete")
    public String deleteOrderItem(int id){
        orderItemService.deleteOrderItem(id);
        return "redirect:/orderItem/findAll";
    }

    @RequestMapping("/findAll")
    public String findAll(Model model){
        List<Map<String,Object>> list = orderItemService.selectAllOrderItem();
        model.addAttribute("itemList",list);
        return "orderItemList";
    }

    @RequestMapping("/findByOrder")
    public String findByOrder(int oid,Model model){
        List<Map<String,Object>> list = orderItemService.selectOrderItemByOrder(oid);
        model.addAttribute("itemList",list);
        return "orderItemList";
    }

    @RequestMapping("/findGoodsByOrder")
    public String findGoodsByOrder(int oid,Model model){
        List<Goods> list = orderItemService.selectGoodsByOrder(oid);
        model.addAttribute("goodsList",list);
        return "goodsList";
    }
}