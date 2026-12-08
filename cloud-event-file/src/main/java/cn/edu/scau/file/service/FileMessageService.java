package cn.edu.scau.file.service;

import cn.edu.scau.config.RabbitMqConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 文件消息服务
 * 通过 RabbitMQ 发送文件上传消息
 */
@Service
public class FileMessageService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送文件上传消息
     * @param filename 文件名
     * @param url 文件访问 URL
     */
    public void sendFileUpload(String filename, String url) {
        Map<String, String> data = new HashMap<>();
        data.put("filename", filename);
        data.put("url", url);
        try {
            rabbitTemplate.convertAndSend(
                RabbitMqConfig.FILE_EXCHANGE,
                RabbitMqConfig.ROUTING_KEY_UPLOAD,
                data
            );
        } catch (Exception e) {
            // 上传通知属于附属消息，发送失败不影响已保存的文件
            System.err.println("【MQ】文件上传消息发送失败: " + e.getMessage());
        }
    }
}
