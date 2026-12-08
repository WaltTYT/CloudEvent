package cn.edu.scau.category.service.impl;

import cn.edu.scau.pojo.Category;
import cn.edu.scau.category.mapper.CategoryMapper;
import cn.edu.scau.category.service.CategoryService;
import cn.edu.scau.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 分类业务服务实现类
 * 实现分类的增删改查功能
 */
@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 新增分类，设置创建者、创建时间和更新时间
     */
    @Override
    public void add(Category category) {
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        category.setCreateUser(userId);
        categoryMapper.add(category);
    }

    /**
     * 查询当前用户的分类列表
     */
    @Override
    public List<Category> list() {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        return categoryMapper.list(userId);
    }

    @Override
    public Category findById(Integer id) {
        return categoryMapper.findById(id);
    }

    /**
     * 更新分类信息，以“分类 ID + 当前用户 ID”为条件，防止越权修改
     */
    @Override
    public boolean update(Category category) {
        category.setUpdateTime(LocalDateTime.now());
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        return categoryMapper.update(category, userId) > 0;
    }

    /**
     * 删除分类，以“分类 ID + 当前用户 ID”为条件，防止越权删除
     */
    @Override
    public boolean deleteById(Integer id) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        return categoryMapper.deleteById(id, userId) > 0;
    }
}
