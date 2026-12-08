package cn.edu.scau.user.consumer;

import cn.edu.scau.config.RabbitMqConfig;
import cn.edu.scau.pojo.User;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 用户操作日志消费者
 * 该类作为 RabbitMQ 消息消费者，负责监听用户操作日志队列（user-log-queue），
 * 当用户注册、登录等操作发送日志消息时，会自动接收并处理这些消息。
 */
@Component
public class UserLogConsumer {

    /**
     * 处理用户操作日志消息
     * 使用 @RabbitListener 注解监听 user-log-queue，
     * 生产者发送的是完整的 User 对象。
     * 由于消息经 Java 原生序列化传输，@JsonIgnore 不能屏蔽 password 字段，
     * 因此这里只读取并输出日志所需的非敏感字段，不得打印密码等信息。
     *
     * @param user 用户对象，包含 ID、用户名、昵称等信息
     */
    @RabbitListener(queues = RabbitMqConfig.USER_LOG_QUEUE)
    public void handleUserLog(User user) {
        // 打印用户操作日志到控制台，仅输出非敏感字段
        System.out.println("【用户日志】用户操作: ID=" + user.getId()
                + ", 用户名=" + user.getUsername()
                + ", 昵称=" + user.getNickname());
    }
}
