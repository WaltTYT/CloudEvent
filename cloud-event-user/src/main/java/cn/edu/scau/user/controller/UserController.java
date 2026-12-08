package cn.edu.scau.user.controller;

import cn.edu.scau.pojo.Result;
import cn.edu.scau.pojo.User;
import cn.edu.scau.user.service.UserMessageService;
import cn.edu.scau.user.service.UserService;
import cn.edu.scau.utils.JwtUtil;
import cn.edu.scau.utils.Md5Util;
import cn.edu.scau.utils.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 用户管理控制器
 * 提供用户注册、登录、信息查询和修改等功能
 */
@Validated
@RestController
@RequestMapping("/user")
public class UserController {
    private static final int MAX_FAIL_PER_USER = 5;
    private static final int MAX_FAIL_PER_IP = 20;
    private static final long FAIL_WINDOW_SECONDS = 300L;
    private static final String FAIL_USER_KEY = "login:fail:user:";
    private static final String FAIL_IP_KEY = "login:fail:ip:";

    @Autowired
    private UserService userService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private UserMessageService userMessageService;

    /**
     * 用户注册
     * @param username 用户名（5-16位非空字符）
     * @param password 密码（5-16位非空字符）
     * @return 操作结果
     */
    @PostMapping("/register")
    public Result register(@Pattern(regexp = "^\\S{5,16}$") String username,
                           @Pattern(regexp = "^\\S{5,16}$") String password) {
        User u = userService.findByUsername(username);
        if (u == null) {
            userService.register(username, password);
            // 异步发送用户注册日志消息
            User user = userService.findByUsername(username);
            userMessageService.sendUserLog(user, "register");
            return Result.success();
        } else {
            return Result.error("用户已存在");
        }
    }

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return JWT Token
     */
    /**
     * 用户登录
     * 按账号与来源 IP 两个维度限制失败次数，失败文案统一，避免暴露账号是否存在
     * @param username 用户名
     * @param password 密码
     * @param request 用于获取来源 IP
     * @return JWT Token
     */
    @PostMapping("/login")
    public Result<String> login(@Pattern(regexp = "^\\S{5,16}$") String username,
                                @Pattern(regexp = "^\\S{5,16}$") String password,
                                HttpServletRequest request) {
        String clientIp = resolveClientIp(request);
        if (isLoginBlocked(username, clientIp)) {
            return Result.error("尝试次数过多，请稍后重试");
        }
        User u = userService.findByUsername(username);
        if (u == null) {
            recordLoginFailure(username, clientIp);
            return Result.error("用户名或密码错误");
        }
        if (Md5Util.getMD5String(password).equals(u.getPassword())) {
            clearUserFailures(username);
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", u.getId());
            claims.put("username", u.getUsername());
            String token = JwtUtil.getToken(claims);
            stringRedisTemplate.opsForValue().set(token, token, 1, TimeUnit.HOURS);
            // 异步发送用户登录日志消息
            userMessageService.sendUserLog(u, "login");
            return Result.success(token);
        }
        recordLoginFailure(username, clientIp);
        return Result.error("用户名或密码错误");
    }

    /**
     * 解析客户端 IP：优先取 Nginx 传入的 X-Real-IP，其次 X-Forwarded-For 首段
     * 服务端口不应直接对外暴露，否则该请求头可被伪造
     */
    private static String resolveClientIp(HttpServletRequest request) {
        String realIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(realIp)) {
            return realIp.trim();
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    /**
     * 账号或来源 IP 任一维度达到失败上限即拒绝登录
     */
    private boolean isLoginBlocked(String username, String clientIp) {
        return readFailCount(FAIL_USER_KEY + username) >= MAX_FAIL_PER_USER
                || readFailCount(FAIL_IP_KEY + clientIp) >= MAX_FAIL_PER_IP;
    }

    private long readFailCount(String key) {
        try {
            String value = stringRedisTemplate.opsForValue().get(key);
            return value == null ? 0L : Long.parseLong(value);
        } catch (Exception e) {
            // Redis 异常时不提前拦截，后续写 Token 会返回明确错误
            return 0L;
        }
    }

    /**
     * 记录一次登录失败，账号与 IP 两个计数同时累加
     */
    private void recordLoginFailure(String username, String clientIp) {
        increaseFailCount(FAIL_USER_KEY + username);
        increaseFailCount(FAIL_IP_KEY + clientIp);
    }

    /**
     * 累加失败次数，首次失败时设置窗口过期时间
     */
    private void increaseFailCount(String key) {
        try {
            Long count = stringRedisTemplate.opsForValue().increment(key);
            if (count != null && count == 1L) {
                stringRedisTemplate.expire(key, FAIL_WINDOW_SECONDS, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            // 计数失败不影响登录主流程
        }
    }

    /**
     * 登录成功后清零该账号的失败计数；IP 计数按窗口自然过期
     */
    private void clearUserFailures(String username) {
        try {
            stringRedisTemplate.delete(FAIL_USER_KEY + username);
        } catch (Exception e) {
            // 清理失败时计数随窗口过期
        }
    }

    /**
     * 获取当前登录用户信息
     * @return 用户信息
     */
    @GetMapping("/userInfo")
    public Result<User> userinfo() {
        Map<String, Object> map = ThreadLocalUtil.get();
        String username = (String) map.get("username");
        User user = userService.findByUsername(username);
        return Result.success(user);
    }

    /**
     * 更新用户信息
     * @param user 用户信息（昵称、邮箱等）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result update(@RequestBody @Validated User user) {
        // 以登录上下文中的用户 ID 为准，客户端传入的 ID 不得决定更新目标
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        user.setId(userId);
        userService.update(user);
        return Result.success();
    }

    /**
     * 更新用户头像
     * @param avatarUrl 头像地址，允许服务生成的 /repo/ 相对路径或 http(s) 绝对 URL
     * @return 操作结果
     */
    @PatchMapping("/updateAvatar")
    public Result updateAvatar(@RequestParam
            @Pattern(regexp = "^(/repo/[\\w.\\-]+|https?://[\\w\\-.]+(:\\d+)?(/[\\w\\-.]*)*/?.*)$",
                    message = "头像地址不合法") String avatarUrl) {
        userService.updateAvatar(avatarUrl);
        return Result.success();
    }

    /**
     * 根据 ID 查询用户（供文章服务远程补充作者名称）
     * 该接口不校验登录以便服务间调用，因此只返回补名称所需字段，
     * 不返回邮箱、头像、密码等个人信息
     * @param id 用户 ID
     * @return 用户信息
     */
    @GetMapping("/findById")
    public Result<User> findById(@RequestParam("id") Integer id) {
        User user = userService.findById(id);
        if (user != null) {
            user.setPassword(null);
            user.setEmail(null);
            user.setUserPic(null);
            user.setCreateTime(null);
            user.setUpdateTime(null);
        }
        return Result.success(user);
    }

    /**
     * 修改密码
     * @param params 包含 old_pwd, new_pwd, re_pwd 的参数
     * @param token 请求头中的 Authorization Token
     * @return 操作结果
     */
    @PatchMapping("/updatePwd")
    public Result updatePwd(@RequestBody Map<String, String> params,
                            @RequestHeader("Authorization") String token) {
        String old_pwd = params.get("old_pwd");
        String new_pwd = params.get("new_pwd");
        String re_pwd = params.get("re_pwd");
        if (!StringUtils.hasLength(old_pwd) || !StringUtils.hasLength(new_pwd) || !StringUtils.hasLength(re_pwd))
            return Result.error("参数不能为空");
        Map<String, Object> map = ThreadLocalUtil.get();
        String username = (String) map.get("username");
        User loginUser = userService.findByUsername(username);
        if (!Md5Util.getMD5String(old_pwd).equals(loginUser.getPassword()))
            return Result.error("原密码错误");
        if (!new_pwd.equals(re_pwd))
            return Result.error("两次密码不一致");
        // 复用注册、登录的密码格式规则，避免修改后无法登录；校验失败不写库、不使当前 Token 失效
        if (!new_pwd.matches("^\\S{5,16}$"))
            return Result.error("新密码需为5-16位非空白字符");
        userService.updatePwd(new_pwd);
        stringRedisTemplate.delete(token);
        return Result.success();
    }
}
