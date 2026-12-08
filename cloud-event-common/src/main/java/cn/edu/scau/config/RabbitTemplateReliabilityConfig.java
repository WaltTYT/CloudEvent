package cn.edu.scau.config;

import jakarta.annotation.PostConstruct;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ 生产者可靠性配置
 * 开启投递失败退回并记录确认结果，便于定位消息未到达队列的问题
 */
@Component
public class RabbitTemplateReliabilityConfig {

    private final ObjectProvider<RabbitTemplate> rabbitTemplateProvider;

    public RabbitTemplateReliabilityConfig(ObjectProvider<RabbitTemplate> rabbitTemplateProvider) {
        this.rabbitTemplateProvider = rabbitTemplateProvider;
    }

    @PostConstruct
    public void init() {
        RabbitTemplate rabbitTemplate = rabbitTemplateProvider.getIfAvailable();
        if (rabbitTemplate == null) {
            return;
        }
        rabbitTemplate.setMandatory(true);
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                System.err.println("【MQ】消息未被 Broker 确认: " + cause);
            }
        });
        rabbitTemplate.setReturnsCallback(returned ->
                System.err.println("【MQ】消息无法路由到队列: " + returned.getReplyText()
                        + ", 交换机: " + returned.getExchange()
                        + ", 路由键: " + returned.getRoutingKey()));
    }
}
