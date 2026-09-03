package cn.edu.scau.user.service;

import cn.edu.scau.config.RabbitMqConfig;
import cn.edu.scau.pojo.User;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户消息服务
 * 通过 RabbitMQ 发送用户操作日志消息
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
        rabbitTemplate.convertAndSend(
            RabbitMqConfig.USER_EXCHANGE,
            RabbitMqConfig.ROUTING_KEY_USER_LOG,
            user
        );
    }
}
