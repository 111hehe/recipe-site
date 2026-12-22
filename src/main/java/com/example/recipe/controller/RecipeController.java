package com.example.recipe.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.recipe.common.Result;
import com.example.recipe.entity.Recipe;
import com.example.recipe.entity.User;
import com.example.recipe.mapper.RecipeMapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
//菜谱接口控制器
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeMapper recipeMapper;

    public RecipeController(RecipeMapper recipeMapper) {
        this.recipeMapper = recipeMapper;
    }

    private User currentUser(HttpSession session) {
        return (User) session.getAttribute("loginUser");
    }

    // 查询已发布的菜谱，支持关键字和分类搜索
    //搜索菜谱GET /api/recipes?keyword=番茄&category=家常菜
    @GetMapping
    public Result list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String category,
                       HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }

        QueryWrapper<Recipe> qw = new QueryWrapper<>();
        qw.eq("status", 1);

        if (keyword != null && !keyword.trim().isEmpty()) {
            qw.and(w -> w.like("title", keyword.trim())
                    .or().like("summary", keyword.trim())
                    .or().like("ingredients", keyword.trim()));
        }

        if (category != null && !category.trim().isEmpty()) {
            qw.eq("category", category.trim());
        }

        qw.orderByDesc("id");
        return Result.ok(recipeMapper.selectList(qw));
    }

    // 厨师查看自己的全部菜谱（包含待审核的）
    //厨师查看自己发布的菜谱：GET /api/recipes/mine
    @GetMapping("/mine")
    public Result mine(HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }
        if (!"CHEF".equals(user.getRole())) {
            return Result.fail("只有厨师可以查看自己的菜谱");
        }

        QueryWrapper<Recipe> qw = new QueryWrapper<>();
        qw.eq("author_id", user.getId()).orderByDesc("id");
        return Result.ok(recipeMapper.selectList(qw));
    }

    // 管理员查看待审核菜谱
    //管理员查看待审核列表：GET /api/recipes/pending
    @GetMapping("/pending")
    public Result pending(HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }
        if (!"ADMIN".equals(user.getRole())) {
            return Result.fail("只有管理员可以审核菜谱");
        }

        QueryWrapper<Recipe> qw = new QueryWrapper<>();
        qw.eq("status", 0).orderByAsc("id");
        return Result.ok(recipeMapper.selectList(qw));
    }

    // 查看某个菜谱详情
    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id, HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }

        Recipe recipe = recipeMapper.selectById(id);
        if (recipe == null) {
            return Result.fail("菜谱不存在");
        }
        return Result.ok(recipe);
    }

    // 厨师新增菜谱
    //厨师新增菜谱：POST /api/recipes，新增后状态是 0（待审核）
    @PostMapping
    public Result add(@RequestBody Recipe recipe, HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }
        if (!"CHEF".equals(user.getRole())) {
            return Result.fail("只有厨师可以发布菜谱");
        }
        if (recipe.getTitle() == null || recipe.getTitle().trim().isEmpty()) {
            return Result.fail("菜谱标题不能为空");
        }
        if (recipe.getIngredients() == null || recipe.getIngredients().trim().isEmpty()) {
            return Result.fail("食材不能为空");
        }
        if (recipe.getSteps() == null || recipe.getSteps().trim().isEmpty()) {
            return Result.fail("做法不能为空");
        }

        recipe.setId(null);
        recipe.setTitle(recipe.getTitle().trim());
        recipe.setAuthorId(user.getId());
        recipe.setStatus(0);
        recipeMapper.insert(recipe);
        return Result.ok(recipe);
    }

    // 厨师修改自己的菜谱
    //厨师修改 PUT /api/recipes/{id}
    @PutMapping("/{id}")
    public Result update(@PathVariable Long id, @RequestBody Recipe recipe, HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }
        if (!"CHEF".equals(user.getRole())) {
            return Result.fail("只有厨师可以修改菜谱");
        }

        Recipe old = recipeMapper.selectById(id);
        if (old == null) {
            return Result.fail("菜谱不存在");
        }
        if (!old.getAuthorId().equals(user.getId())) {
            return Result.fail("只能修改自己的菜谱");
        }
        if (recipe.getTitle() == null || recipe.getTitle().trim().isEmpty()) {
            return Result.fail("菜谱标题不能为空");
        }

        recipe.setId(id);
        recipe.setTitle(recipe.getTitle().trim());
        recipe.setAuthorId(user.getId());
        recipe.setStatus(old.getStatus());
        recipeMapper.updateById(recipe);
        return Result.ok();
    }

    // 厨师删除自己的菜谱
    //厨师删除菜谱：DELETE /api/recipes/{id}
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }
        if (!"CHEF".equals(user.getRole())) {
            return Result.fail("只有厨师可以删除菜谱");
        }

        Recipe old = recipeMapper.selectById(id);
        if (old == null) {
            return Result.fail("菜谱不存在");
        }
        if (!old.getAuthorId().equals(user.getId())) {
            return Result.fail("只能删除自己的菜谱");
        }

        recipeMapper.deleteById(id);
        return Result.ok();
    }

    // 管理员审核菜谱：1 通过，2 拒绝
    //管理员审核：PUT /api/recipes/{id}/review?status=1（1 通过，2 拒绝）
    @PutMapping("/{id}/review")
    public Result review(@PathVariable Long id,
                         @RequestParam Integer status,
                         HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }
        if (!"ADMIN".equals(user.getRole())) {
            return Result.fail("只有管理员可以审核菜谱");
        }
        if (status == null || (status != 1 && status != 2)) {
            return Result.fail("审核状态只能是 1 或 2");
        }

        Recipe old = recipeMapper.selectById(id);
        if (old == null) {
            return Result.fail("菜谱不存在");
        }

        old.setStatus(status);
        recipeMapper.updateById(old);
        return Result.ok();
    }
}