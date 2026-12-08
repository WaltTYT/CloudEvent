package cn.edu.scau.file.consumer;

import cn.edu.scau.config.RabbitMqConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 文件上传完成消费者
 * 该类作为 RabbitMQ 消息消费者，负责监听文件上传队列（file-upload-queue），
 * 当文件保存成功并发送上传完成通知消息时，会自动接收并处理这些消息。
 */
@Component
public class FileUploadConsumer {

    /**
     * 处理文件上传完成消息
     * 使用 @RabbitListener 注解监听 file-upload-queue，
     * 生产者发送的是包含 filename 与 url 两个键的 Map。
     *
     * @param message 上传消息，键 filename 为文件名，键 url 为文件访问地址
     */
    @RabbitListener(queues = RabbitMqConfig.FILE_UPLOAD_QUEUE)
    public void handleFileUpload(Map<String, String> message) {
        // 打印文件上传完成通知到控制台
        System.out.println("【上传通知】文件上传完成: " + message.get("filename")
                + ", 访问地址: " + message.get("url"));
    }
}
