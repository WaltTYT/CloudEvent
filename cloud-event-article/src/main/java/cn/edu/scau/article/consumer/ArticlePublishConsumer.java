package cn.edu.scau.article.consumer;

import cn.edu.scau.config.RabbitMqConfig;
import cn.edu.scau.pojo.Article;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 文章发布消费者
 * 该类作为 RabbitMQ 消息消费者，负责监听文章发布队列（article-queue），
 * 当有新文章创建并发送发布通知消息时，会自动接收并处理这些消息。
 */
@Component
public class ArticlePublishConsumer {

    /**
     * 处理文章发布消息
     * 使用 @RabbitListener 注解监听 article-queue，
     * 生产者发送的是完整的 Article 对象（SimpleMessageConverter JDK 序列化）。
     *
     * @param article 文章对象，包含标题、ID、状态等信息
     */
    @RabbitListener(queues = RabbitMqConfig.ARTICLE_QUEUE)
    public void handleArticlePublish(Article article) {
        // 打印文章发布通知到控制台
        // 注意：当前生产者在草稿和已发布时均会发送消息，此处一并输出状态以便观察
        System.out.println("【发布通知】收到文章发布消息: " + article.getTitle()
                + ", ID: " + article.getId()
                + ", 状态: " + article.getState()
                + ", 作者ID: " + article.getCreateUser());
    }
}
