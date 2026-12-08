package cn.edu.scau.article.service;

import cn.edu.scau.config.RabbitMqConfig;
import cn.edu.scau.pojo.Article;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 文章消息服务
 * 通过 RabbitMQ 发送文章相关消息（发布通知、操作日志等）
 * 消息体使用只含必要非敏感字段的 Map，避免传递整个实体带来的契约与数据风险
 */
@Service
public class ArticleMessageService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送文章发布消息（仅已发布文章调用）
     * @param article 文章实体
     */
    public void sendArticlePublish(Article article) {
        Map<String, Object> data = buildPayload(article);
        try {
            rabbitTemplate.convertAndSend(
                RabbitMqConfig.ARTICLE_EXCHANGE,
                RabbitMqConfig.ROUTING_KEY_PUBLISH,
                data
            );
        } catch (Exception e) {
            // 消息属于附属通知，发送失败不影响已完成的文章操作
            System.err.println("【MQ】文章发布消息发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送文章操作日志消息，消息体包含操作类型以便区分更新、删除等操作
     * @param article 文章实体
     * @param operation 操作类型（如 update, updateState, delete）
     */
    public void sendArticleLog(Article article, String operation) {
        Map<String, Object> data = buildPayload(article);
        data.put("operation", operation);
        try {
            rabbitTemplate.convertAndSend(
                RabbitMqConfig.ARTICLE_EXCHANGE,
                RabbitMqConfig.ROUTING_KEY_LOG,
                data
            );
        } catch (Exception e) {
            System.err.println("【MQ】文章日志消息发送失败: " + e.getMessage());
        }
    }

    /**
     * 构造文章消息体，只包含消费端所需字段
     */
    private Map<String, Object> buildPayload(Article article) {
        Map<String, Object> data = new HashMap<>();
        if (article == null) {
            return data;
        }
        data.put("id", article.getId());
        data.put("title", article.getTitle());
        data.put("state", article.getState());
        data.put("createUser", article.getCreateUser());
        return data;
    }
}
