package com.dhy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import pojo.Goods;
import service.GoodsService;
import java.util.List;

@Controller
@RequestMapping("/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    @RequestMapping("/add")
    public String addGoods(Goods goods){
        goodsService.addGoods(goods);
        return "redirect:/goods/findAll";
    }

    @RequestMapping("/update")
    public String updateGoods(Goods goods){
        goodsService.updateGoods(goods);
        return "redirect:/goods/findAll";
    }

    @RequestMapping("/delete")
    public String deleteGoods(int id){
        goodsService.deleteGoods(id);
        return "redirect:/goods/findAll";
    }

    @RequestMapping("/findAll")
    public String findAll(Model model){
        List<Goods> list = goodsService.selectAllGoods();
        model.addAttribute("goodsList",list);
        return "goodsList";
    }

    @RequestMapping("/findById")
    public String findById(int id,Model model){
        Goods goods = goodsService.selectGoodsById(id);
        model.addAttribute("goods",goods);
        return "goodsInfo";
    }
}
