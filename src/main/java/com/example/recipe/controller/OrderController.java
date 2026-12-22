package com.example.recipe.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.recipe.common.Result;
import com.example.recipe.entity.Notification;
import com.example.recipe.entity.Recipe;
import com.example.recipe.entity.RecipeOrder;
import com.example.recipe.entity.User;
import com.example.recipe.mapper.NotificationMapper;
import com.example.recipe.mapper.RecipeMapper;
import com.example.recipe.mapper.RecipeOrderMapper;
import com.example.recipe.mapper.UserMapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
//订单控制器
//实现核心的“买家下单、厨师收消息”
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final RecipeMapper recipeMapper;
    private final RecipeOrderMapper orderMapper;
    private final UserMapper userMapper;
    private final NotificationMapper notificationMapper;

    public OrderController(RecipeMapper recipeMapper,
                           RecipeOrderMapper orderMapper,
                           UserMapper userMapper,
                           NotificationMapper notificationMapper) {
        this.recipeMapper = recipeMapper;
        this.orderMapper = orderMapper;
        this.userMapper = userMapper;
        this.notificationMapper = notificationMapper;
    }

    private User currentUser(HttpSession session) {
        return (User) session.getAttribute("loginUser");
    }

    // 买家下单，同时给厨师发一条消息
    //POST /api/orders
    //系统会查询菜谱、校验菜谱已发布，然后生成订单，同时给厨师插入一条“新订单提醒”通知。
    @PostMapping
    public Result create(@RequestBody RecipeOrder body, HttpSession session) {
        User buyer = currentUser(session);
        if (buyer == null) {
            return Result.fail("请先登录");
        }
        if (!"USER".equals(buyer.getRole())) {
            return Result.fail("只有普通用户可以下单");
        }
        if (body.getRecipeId() == null) {
            return Result.fail("请选择菜谱");
        }

        Recipe recipe = recipeMapper.selectById(body.getRecipeId());
        if (recipe == null) {
            return Result.fail("菜谱不存在");
        }
        if (recipe.getStatus() == null || recipe.getStatus() != 1) {
            return Result.fail("菜谱未通过审核，不能下单");
        }

        User chef = userMapper.selectById(recipe.getAuthorId());
        if (chef == null) {
            return Result.fail("厨师不存在");
        }

        RecipeOrder order = new RecipeOrder();
        order.setRecipeId(recipe.getId());
        order.setRecipeTitle(recipe.getTitle());
        order.setBuyerId(buyer.getId());
        order.setBuyerName(buyer.getNickname());
        order.setChefId(chef.getId());
        order.setChefName(chef.getNickname());
        order.setRemark(body.getRemark());
        order.setStatus(0);
        orderMapper.insert(order);

        Notification notification = new Notification();
        notification.setUserId(chef.getId());
        notification.setTitle("新订单提醒");
        notification.setContent("用户 " + buyer.getNickname() + " 预约了你的菜谱《" + recipe.getTitle() + "》");
        notification.setIsRead(0);
        notificationMapper.insert(notification);

        return Result.ok(order);
    }

    // 买家查看自己的订单
    //买家查看自己的订单：GET /api/orders/my
    @GetMapping("/my")
    public Result myOrders(HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }
        if (!"USER".equals(user.getRole())) {
            return Result.fail("只有普通用户可以查看我的订单");
        }

        QueryWrapper<RecipeOrder> qw = new QueryWrapper<>();
        qw.eq("buyer_id", user.getId()).orderByDesc("id");
        return Result.ok(orderMapper.selectList(qw));
    }

    // 厨师查看收到的订单
    //厨师查看订单：GET /api/orders/chef
    @GetMapping("/chef")
    public Result chefOrders(HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }
        if (!"CHEF".equals(user.getRole())) {
            return Result.fail("只有厨师可以查看收到的订单");
        }

        QueryWrapper<RecipeOrder> qw = new QueryWrapper<>();
        qw.eq("chef_id", user.getId()).orderByDesc("id");
        return Result.ok(orderMapper.selectList(qw));
    }

    // 厨师处理订单：1 接单，2 完成，3 拒绝
    //厨师接单、完成或拒绝：PUT /api/orders/{id}/status?status=1
    //每次状态变化都会给买家插入一条状态通知。
    @PutMapping("/{id}/status")
    public Result updateStatus(@PathVariable Long id,
                               @RequestParam Integer status,
                               HttpSession session) {
        User chef = currentUser(session);
        if (chef == null) {
            return Result.fail("请先登录");
        }
        if (!"CHEF".equals(chef.getRole())) {
            return Result.fail("只有厨师可以处理订单");
        }
        if (status == null) {
            return Result.fail("订单状态不能为空");
        }

        RecipeOrder order = orderMapper.selectById(id);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (!order.getChefId().equals(chef.getId())) {
            return Result.fail("只能处理自己的订单");
        }

        int current = order.getStatus() == null ? 0 : order.getStatus();
        boolean allowed = false;
        if (current == 0 && (status == 1 || status == 3)) {
            allowed = true;
        }
        if (current == 1 && status == 2) {
            allowed = true;
        }
        if (!allowed) {
            return Result.fail("订单状态不允许这样修改");
        }

        order.setStatus(status);
        orderMapper.updateById(order);

        String statusText;
        if (status == 1) {
            statusText = "已接单";
        } else if (status == 2) {
            statusText = "已完成";
        } else {
            statusText = "已拒绝";
        }

        Notification notification = new Notification();
        notification.setUserId(order.getBuyerId());
        notification.setTitle("订单状态更新");
        notification.setContent("你的订单《" + order.getRecipeTitle() + "》状态已更新为：" + statusText);
        notification.setIsRead(0);
        notificationMapper.insert(notification);

        return Result.ok();
    }
}