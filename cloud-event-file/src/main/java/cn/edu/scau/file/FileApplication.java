package cn.edu.scau.file;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 文件服务启动类
 * 扫描 cn.edu.scau 包下的组件，启用服务注册发现
 */
@SpringBootApplication(scanBasePackages = "cn.edu.scau")
@EnableDiscoveryClient
public class FileApplication {
    public static void main(String[] args) {
        SpringApplication.run(FileApplication.class, args);
    }
}
