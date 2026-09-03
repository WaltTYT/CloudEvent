package cn.edu.scau.user.mapper;

import cn.edu.scau.pojo.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 用户数据访问层
 * 提供用户表的增删改查操作
 */
@Mapper
public interface UserMapper {
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    @Select("select * from user where username=#{username}")
    User findByUsername(String username);

    /**
     * 根据 ID 查询用户
     * @param id 用户 ID
     * @return 用户信息
     */
    @Select("select * from user where id=#{id}")
    User findById(Integer id);

    /**
     * 新增用户
     * @param username 用户名
     * @param md5password MD5 加密后的密码
     */
    @Insert("insert into user(username,nickname,email,password,create_time,update_time) " +
            "values (#{username},'', '',#{md5password},now(),now())")
    void add(String username, String md5password);

    /**
     * 更新用户信息
     * @param user 用户信息
     */
    @Update("update user set nickname=#{nickname},email=#{email},update_time=#{updateTime} where id=#{id}")
    void update(User user);

    /**
     * 更新用户头像
     * @param avatarUrl 头像 URL
     * @param id 用户 ID
     */
    @Update("update user set user_pic= #{avatarUrl},update_time=now() where id= #{id}")
    void updateAvatar(String avatarUrl, Integer id);

    /**
     * 更新密码
     * @param md5String MD5 加密后的新密码
     * @param id 用户 ID
     */
    @Update("update user set password= #{md5String},update_time=now() where id= #{id}")
    void updatePwd(String md5String, Integer id);
}
