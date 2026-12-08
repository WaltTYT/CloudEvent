package cn.edu.scau.file.controller;

import cn.edu.scau.file.service.FileMessageService;
import cn.edu.scau.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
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
     * 校验文件存在性、文件名与真实图片格式后，生成唯一文件名保存，并发送文件上传消息
     * @param file 上传的文件
     * @return 可通过 Nginx 访问的文件 URL
     */
    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        String originalFilename = file.getOriginalFilename();
        if (!StringUtils.hasLength(originalFilename) || originalFilename.lastIndexOf('.') < 0) {
            return Result.error("文件名无效或缺少扩展名");
        }
        String ext = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
        if (!"jpg".equals(ext) && !"jpeg".equals(ext) && !"png".equals(ext)) {
            return Result.error("仅支持 JPG/PNG 格式图片");
        }
        // 校验文件头魔数，防止伪装扩展名的非图片文件
        byte[] header = new byte[8];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.readNBytes(header, 0, header.length);
        }
        boolean isJpeg = read >= 3
                && (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF;
        boolean isPng = read >= 4
                && (header[0] & 0xFF) == 0x89 && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47;
        if (!isJpeg && !isPng) {
            return Result.error("文件内容不是有效的图片");
        }
        String filename = UUID.randomUUID().toString() + "." + ext;
        file.transferTo(new File("D:\\study\\JavaStudy\\SpringBootStudy\\CloudEvent\\Repo\\" + filename));
        // 返回相对路径，由 Nginx 静态文件服务提供（/repo/），避免硬编码主机导致换 IP 后失效
        String url = "/repo/" + filename;
        // 异步发送文件上传消息
        fileMessageService.sendFileUpload(filename, url);
        return Result.success(url);
    }
}
