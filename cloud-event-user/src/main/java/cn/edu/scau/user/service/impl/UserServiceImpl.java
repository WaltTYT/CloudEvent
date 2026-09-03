package cn.edu.scau.user.service.impl;

import cn.edu.scau.pojo.User;
import cn.edu.scau.user.mapper.UserMapper;
import cn.edu.scau.user.service.UserService;
import cn.edu.scau.utils.Md5Util;
import cn.edu.scau.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户业务服务实现类
 * 实现用户注册、信息查询和修改等功能
 */
@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public User findById(Integer id) {
        return userMapper.findById(id);
    }

    /**
     * 注册用户，对密码进行 MD5 加密后存入数据库
     */
    @Override
    public void register(String username, String password) {
        String md5password = Md5Util.getMD5String(password);
        userMapper.add(username, md5password);
    }

    /**
     * 更新用户信息，设置更新时间
     */
    @Override
    public void update(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
    }

    /**
     * 更新当前登录用户的头像
     */
    @Override
    public void updateAvatar(String avatarUrl) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer id = (Integer) map.get("id");
        userMapper.updateAvatar(avatarUrl, id);
    }

    /**
     * 修改当前登录用户的密码
     */
    @Override
    public void updatePwd(String new_pwd) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer id = (Integer) map.get("id");
        userMapper.updatePwd(Md5Util.getMD5String(new_pwd), id);
    }
}
