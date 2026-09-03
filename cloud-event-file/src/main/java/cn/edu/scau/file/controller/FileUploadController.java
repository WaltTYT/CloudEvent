package cn.edu.scau.file.controller;

import cn.edu.scau.file.service.FileMessageService;
import cn.edu.scau.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器
 * 处理图片上传请求，返回可通过 Nginx 访问的 URL
 */
@RestController
public class FileUploadController {
    @Autowired
    private FileMessageService fileMessageService;

    /**
     * 上传文件
     * 生成唯一文件名并保存到本地，同时异步发送文件上传消息
     * @param file 上传的文件
     * @return 可通过 Nginx 访问的文件 URL
     */
    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String filename = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));
        file.transferTo(new File("D:\\study\\JavaStudy\\SpringBootStudy\\CloudEvent\\Repo\\" + filename));
        // 返回相对路径，由 Nginx 静态文件服务提供（/repo/），避免硬编码主机导致换 IP 后失效
        String url = "/repo/" + filename;
        // 异步发送文件上传消息
        fileMessageService.sendFileUpload(filename, url);
        return Result.success(url);
    }
}
