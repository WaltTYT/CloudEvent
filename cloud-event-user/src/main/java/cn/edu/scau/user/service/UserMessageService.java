package cn.edu.scau.user.service;

import cn.edu.scau.config.RabbitMqConfig;
import cn.edu.scau.pojo.User;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户消息服务
 * 通过 RabbitMQ 发送用户操作日志消息
 * 消息体只包含日志所需的非敏感字段，不传输密码等凭证信息
 */
@Service
public class UserMessageService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送用户操作日志消息
     * @param user 用户信息
     * @param operation 操作类型（如 register, login）
     */
    public void sendUserLog(User user, String operation) {
        Map<String, Object> data = new HashMap<>();
        if (user != null) {
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("nickname", user.getNickname());
        }
        data.put("operation", operation);
        try {
            rabbitTemplate.convertAndSend(
                RabbitMqConfig.USER_EXCHANGE,
                RabbitMqConfig.ROUTING_KEY_USER_LOG,
                data
            );
        } catch (Exception e) {
            // 日志属于附属消息，发送失败不影响注册、登录结果
            System.err.println("【MQ】用户日志消息发送失败: " + e.getMessage());
        }
    }
}
