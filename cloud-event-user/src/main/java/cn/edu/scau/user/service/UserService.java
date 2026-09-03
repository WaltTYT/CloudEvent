package cn.edu.scau.user.service;

import cn.edu.scau.pojo.User;

/**
 * 用户业务服务接口
 * 定义用户相关的注册、登录、信息修改等功能
 */
public interface UserService {

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    User findByUsername(String username);

    /**
     * 根据 ID 查询用户
     * @param id 用户 ID
     * @return 用户信息
     */
    User findById(Integer id);

    /**
     * 用户注册
     * @param username 用户名
     * @param password 明文密码（内部会进行 MD5 加密）
     */
    void register(String username, String password);

    /**
     * 更新用户信息
     * @param user 用户信息
     */
    void update(User user);

    /**
     * 更新用户头像
     * @param avatarUrl 头像 URL
     */
    void updateAvatar(String avatarUrl);

    /**
     * 修改密码
     * @param newPwd 新密码（明文）
     */
    void updatePwd(String newPwd);
}
