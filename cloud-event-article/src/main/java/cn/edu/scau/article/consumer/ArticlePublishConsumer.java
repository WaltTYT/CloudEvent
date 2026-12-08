package cn.edu.scau.article.consumer;

import cn.edu.scau.config.RabbitMqConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 文章发布消费者
 * 监听文章发布队列，只在文章以“已发布”状态创建时收到消息
 */
@Component
public class ArticlePublishConsumer {

    /**
     * 处理文章发布消息
     * 消息体为 Map，包含 id、title、state、createUser
     *
     * @param message 文章发布消息
     */
    @RabbitListener(queues = RabbitMqConfig.ARTICLE_QUEUE)
    public void handleArticlePublish(Map<String, Object> message) {
        System.out.println("【发布通知】收到文章发布消息: " + message.get("title")
                + ", ID: " + message.get("id")
                + ", 状态: " + message.get("state")
                + ", 作者ID: " + message.get("createUser"));
    }
}
