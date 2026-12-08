package cn.edu.scau.user.consumer;

import cn.edu.scau.config.RabbitMqConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 用户操作日志消费者
 * 监听用户操作日志队列，输出注册、登录等操作日志
 */
@Component
public class UserLogConsumer {

    /**
     * 处理用户操作日志消息
     * 消息体为 Map，只包含 id、username、nickname、operation，不含密码等敏感字段
     *
     * @param message 用户日志消息
     */
    @RabbitListener(queues = RabbitMqConfig.USER_LOG_QUEUE)
    public void handleUserLog(Map<String, Object> message) {
        System.out.println("【用户日志】用户操作: " + message.get("operation")
                + ", ID=" + message.get("id")
                + ", 用户名=" + message.get("username")
                + ", 昵称=" + message.get("nickname"));
    }
}
