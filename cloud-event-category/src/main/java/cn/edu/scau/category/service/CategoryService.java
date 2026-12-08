package cn.edu.scau.category.service;

import cn.edu.scau.pojo.Category;

import java.util.List;

/**
 * 分类业务服务接口
 * 定义分类的增删改查功能
 */
public interface CategoryService {

    /**
     * 新增分类
     * @param category 分类信息
     */
    void add(Category category);

    /**
     * 获取当前用户的分类列表
     * @return 分类列表
     */
    List<Category> list();

    /**
     * 根据 ID 查询分类
     * @param id 分类 ID
     * @return 分类信息
     */
    Category findById(Integer id);

    /**
     * 更新分类信息（仅限本人创建的分类）
     * @param category 分类信息
     * @return 是否更新成功
     */
    boolean update(Category category);

    /**
     * 根据 ID 删除分类（仅限本人创建的分类）
     * @param id 分类 ID
     * @return 是否删除成功
     */
    boolean deleteById(Integer id);
}
