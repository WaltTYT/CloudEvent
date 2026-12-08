package cn.edu.scau.category.mapper;

import cn.edu.scau.pojo.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 分类数据访问层
 * 提供分类表的增删改查操作
 */
@Mapper
public interface CategoryMapper {
    /**
     * 新增分类
     * @param category 分类信息
     */
    @Insert("insert into category(category_name,category_alias,create_user,create_time,update_time)" +
            " values(#{categoryName},#{categoryAlias},#{createUser},#{createTime},#{updateTime})")
    void add(Category category);

    /**
     * 查询指定用户的分类列表
     * @param userId 用户 ID
     * @return 分类列表
     */
    @Select("select * from category where create_user=#{userId}")
    List<Category> list(Integer userId);

    /**
     * 根据 ID 查询分类
     * @param id 分类 ID
     * @return 分类信息
     */
    @Select("select * from category where id=#{id}")
    Category findById(Integer id);

    /**
     * 更新分类信息（仅限本人创建的分类）
     * @param category 分类信息
     * @param userId 当前登录用户 ID
     * @return 受影响行数
     */
    @Update("update category set category_name=#{category.categoryName},category_alias=#{category.categoryAlias}," +
            "update_time=#{category.updateTime} where id =#{category.id} and create_user=#{userId}")
    int update(@Param("category") Category category, @Param("userId") Integer userId);

    /**
     * 根据 ID 删除分类（仅限本人创建的分类）
     * @param id 分类 ID
     * @param userId 当前登录用户 ID
     * @return 受影响行数
     */
    @Delete("delete from category where id = #{id} and create_user = #{userId}")
    int deleteById(@Param("id") Integer id, @Param("userId") Integer userId);
}
