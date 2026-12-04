package com.dhy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import pojo.User;
import service.UserService;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @RequestMapping("/add")
    public String addUser(User user){
        userService.addUser(user);
        return "redirect:/user/findAll";
    }

    @RequestMapping("/update")
    public String updateUser(User user){
        userService.updateUser(user);
        return "redirect:/user/findAll";
    }

    @RequestMapping("/delete")
    public String deleteUser(int id){
        userService.deleteUser(id);
        return "redirect:/user/findAll";
    }

    @RequestMapping("/findAll")
    public String findAll(Model model){
        List<User> list = userService.selectAllUser();
        model.addAttribute("userList",list);
        return "userList";
    }

    @RequestMapping("/findById")
    public String findById(int id,Model model){
        User user = userService.selectUserById(id);
        model.addAttribute("user",user);
        return "userInfo";
    }

    @RequestMapping("/findByName")
    public String findByName(String username,Model model){
        List<User> list = userService.selectUserByName(username);
        model.addAttribute("userList",list);
        return "userList";
    }

    // ========== 新增登录方法 ==========
    @RequestMapping("/login")
    public String login(String username, String password, Model model, HttpSession session){
        // 根据用户名查询用户
        User user = userService.selectUserByNameOne(username);
        if(user != null && user.getPassword().equals(password)){
            // 登录成功，把用户存入session，跳转到商品列表
            session.setAttribute("user", user);
            return "redirect:/goods/findAll";
        }else{
            // 登录失败，带回提示，返回登录页面
            model.addAttribute("msg","用户名或密码错误");
            return "login";
        }
    }
}
