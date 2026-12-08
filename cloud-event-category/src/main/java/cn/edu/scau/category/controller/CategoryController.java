package cn.edu.scau.category.controller;

import cn.edu.scau.pojo.Category;
import cn.edu.scau.pojo.Result;
import cn.edu.scau.category.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类管理控制器
 * 提供分类的增删改查功能
 */
@RestController
@RequestMapping("/category")
public class CategoryController {
    @Autowired
    private CategoryService categoryService;

    /**
     * 新增分类
     * @param category 分类信息
     * @return 操作结果
     */
    @PostMapping
    public Result add(@RequestBody @Validated(Category.Add.class) Category category) {
        categoryService.add(category);
        return Result.success();
    }

    /**
     * 获取当前用户的分类列表
     * @return 分类列表
     */
    @GetMapping
    public Result<List<Category>> list() {
        List<Category> cs = categoryService.list();
        return Result.success(cs);
    }

    /**
     * 根据 ID 查询分类详情
     * @param id 分类 ID
     * @return 分类信息
     */
    @GetMapping("/detail")
    public Result<Category> detail(Integer id) {
        return Result.success(categoryService.findById(id));
    }

    /**
     * 更新分类信息
     * @param category 分类信息
     * @return 操作结果
     */
    @PutMapping
    public Result update(@RequestBody @Validated(Category.Update.class) Category category) {
        return categoryService.update(category)
                ? Result.success()
                : Result.error("分类不存在或无权限修改");
    }

    /**
     * 根据 ID 删除分类
     * @param id 分类 ID
     * @return 操作结果
     */
    @DeleteMapping
    public Result delete(Integer id) {
        return categoryService.deleteById(id)
                ? Result.success()
                : Result.error("分类不存在或无权限删除");
    }
}
