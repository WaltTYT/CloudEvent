package cn.edu.scau.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String ARTICLE_EXCHANGE = "article-exchange";
    public static final String ARTICLE_QUEUE = "article-queue";
    public static final String ARTICLE_LOG_QUEUE = "article-log-queue";
    public static final String ROUTING_KEY_PUBLISH = "article.publish";
    public static final String ROUTING_KEY_LOG = "article.log";

    public static final String FILE_EXCHANGE = "file-exchange";
    public static final String FILE_UPLOAD_QUEUE = "file-upload-queue";
    public static final String ROUTING_KEY_UPLOAD = "file.upload";

    public static final String USER_EXCHANGE = "user-exchange";
    public static final String USER_LOG_QUEUE = "user-log-queue";
    public static final String ROUTING_KEY_USER_LOG = "user.log";

    public static final String DLX_EXCHANGE = "dlx.exchange";
    public static final String ARTICLE_QUEUE_DLQ = "article-queue.dlq";
    public static final String ARTICLE_LOG_QUEUE_DLQ = "article-log-queue.dlq";
    public static final String USER_LOG_QUEUE_DLQ = "user-log-queue.dlq";
    public static final String FILE_UPLOAD_QUEUE_DLQ = "file-upload-queue.dlq";

    /**
     * 配置消息转换器，允许反序列化白名单（包含 JDK 系统类）
     */
    @Bean
    public SimpleMessageConverter messageConverter() {
        SimpleMessageConverter converter = new SimpleMessageConverter();
        converter.setAllowedListPatterns(java.util.List.of("cn.edu.scau.**", "java.lang.**", "java.time.**", "java.util.**"));
        return converter;
    }

    @Bean
    public DirectExchange articleExchange() {
        return new DirectExchange(ARTICLE_EXCHANGE);
    }

    @Bean
    public Queue articleQueue() {
        return new Queue(ARTICLE_QUEUE);
    }

    @Bean
    public Queue articleLogQueue() {
        return new Queue(ARTICLE_LOG_QUEUE);
    }

    @Bean
    public Binding articleBinding() {
        return BindingBuilder.bind(articleQueue()).to(articleExchange()).with(ROUTING_KEY_PUBLISH);
    }

    @Bean
    public Binding articleLogBinding() {
        return BindingBuilder.bind(articleLogQueue()).to(articleExchange()).with(ROUTING_KEY_LOG);
    }

    @Bean
    public DirectExchange fileExchange() {
        return new DirectExchange(FILE_EXCHANGE);
    }

    @Bean
    public Queue fileUploadQueue() {
        return new Queue(FILE_UPLOAD_QUEUE);
    }

    @Bean
    public Binding fileUploadBinding() {
        return BindingBuilder.bind(fileUploadQueue()).to(fileExchange()).with(ROUTING_KEY_UPLOAD);
    }

    @Bean
    public DirectExchange userExchange() {
        return new DirectExchange(USER_EXCHANGE);
    }

    @Bean
    public Queue userLogQueue() {
        return new Queue(USER_LOG_QUEUE);
    }

    @Bean
    public Binding userLogBinding() {
        return BindingBuilder.bind(userLogQueue()).to(userExchange()).with(ROUTING_KEY_USER_LOG);
    }

    /**
     * 死信交换机
     * 业务队列通过 Broker 侧策略（dead-letter-exchange=dlx.exchange）把失败消息转入这里，
     * 无需修改业务队列的声明参数
     */
    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX_EXCHANGE);
    }

    @Bean
    public Queue articleQueueDlq() {
        return new Queue(ARTICLE_QUEUE_DLQ);
    }

    @Bean
    public Queue articleLogQueueDlq() {
        return new Queue(ARTICLE_LOG_QUEUE_DLQ);
    }

    @Bean
    public Queue userLogQueueDlq() {
        return new Queue(USER_LOG_QUEUE_DLQ);
    }

    @Bean
    public Queue fileUploadQueueDlq() {
        return new Queue(FILE_UPLOAD_QUEUE_DLQ);
    }

    @Bean
    public Binding articleDlqBinding() {
        return BindingBuilder.bind(articleQueueDlq()).to(dlxExchange()).with(ROUTING_KEY_PUBLISH);
    }

    @Bean
    public Binding articleLogDlqBinding() {
        return BindingBuilder.bind(articleLogQueueDlq()).to(dlxExchange()).with(ROUTING_KEY_LOG);
    }

    @Bean
    public Binding userLogDlqBinding() {
        return BindingBuilder.bind(userLogQueueDlq()).to(dlxExchange()).with(ROUTING_KEY_USER_LOG);
    }

    @Bean
    public Binding fileUploadDlqBinding() {
        return BindingBuilder.bind(fileUploadQueueDlq()).to(dlxExchange()).with(ROUTING_KEY_UPLOAD);
    }
}
