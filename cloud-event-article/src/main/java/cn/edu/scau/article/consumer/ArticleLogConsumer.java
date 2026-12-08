package cn.edu.scau.article.consumer;

import cn.edu.scau.config.RabbitMqConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 文章日志消费者
 * 监听文章操作日志队列，输出带操作类型的日志
 */
@Component
public class ArticleLogConsumer {

    /**
     * 处理文章日志消息
     * 消息体为 Map，包含 id、title、state、createUser、operation
     *
     * @param message 文章日志消息
     */
    @RabbitListener(queues = RabbitMqConfig.ARTICLE_LOG_QUEUE)
    public void handleArticleLog(Map<String, Object> message) {
        System.out.println("【日志】文章操作: " + message.get("operation")
                + ", 标题: " + message.get("title")
                + ", ID: " + message.get("id")
                + ", 状态: " + message.get("state")
                + ", 作者ID: " + message.get("createUser"));
    }
}
