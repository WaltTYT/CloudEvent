package cn.edu.scau.article.mapper;

import cn.edu.scau.pojo.Article;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 文章数据访问层
 * 提供文章表的增删改查操作
 */
@Mapper
public interface ArticleMapper {
    /**
     * 新增文章
     * @param article 文章实体
     */
    @Insert("insert into article(title,content,cover_img,state,category_id,create_user,create_time,update_time)" +
            "values (#{title},#{content},#{coverImg},#{state},#{categoryId},#{createUser},#{createTime},#{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void add(Article article);

    /**
     * 分页查询当前用户的文章列表（管理端）
     * @param userId 用户ID
     * @param categoryId 分类ID（可选）
     * @param state 文章状态（可选）
     * @return 文章列表
     */
    List<Article> list(Integer userId, Integer categoryId, String state);

    /**
     * 分页查询已发布文章列表（前台）
     * @param categoryId 分类ID（可选）
     * @return 文章列表
     */
    List<Article> listPublished(Integer categoryId);

    /**
     * 根据ID查询文章
     * @param id 文章ID
     * @return 文章实体
     */
    @Select("select * from article where id=#{id}")
    Article findById(Integer id);

    /**
     * 按 ID 列表批量查询文章，返回顺序由 SQL 保证与入参一致
     * @param ids 文章ID列表
     * @return 文章列表
     */
    List<Article> findByIds(@Param("ids") List<Integer> ids);

    /**
     * 更新文章状态（仅限本人创建的文章）
     * @param id 文章ID
     * @param state 目标状态
     * @param userId 当前登录用户 ID
     * @return 受影响行数
     */
    @Update("update article set state=#{state},update_time=now() where id=#{id} and create_user=#{userId}")
    int updateState(@Param("id") Integer id, @Param("state") String state, @Param("userId") Integer userId);

    /**
     * 更新文章内容（仅限本人创建的文章）
     * @param article 文章实体
     * @param userId 当前登录用户 ID
     * @return 受影响行数
     */
    @Update("update article set title=#{article.title},content=#{article.content},cover_img=#{article.coverImg}," +
            "state=#{article.state},category_id=#{article.categoryId},update_time=#{article.updateTime} " +
            "where id=#{article.id} and create_user=#{userId}")
    int update(@Param("article") Article article, @Param("userId") Integer userId);

    /**
     * 统计指定分类下的文章数量，供分类服务删除前校验引用
     * @param categoryId 分类ID
     * @return 文章数量
     */
    @Select("select count(*) from article where category_id=#{categoryId}")
    int countByCategory(Integer categoryId);

    /**
     * 根据ID删除文章（仅限本人创建的文章）
     * @param id 文章ID
     * @param userId 当前登录用户 ID
     * @return 受影响行数
     */
    @Delete("delete from article where id=#{id} and create_user=#{userId}")
    int deleteById(@Param("id") Integer id, @Param("userId") Integer userId);
}
