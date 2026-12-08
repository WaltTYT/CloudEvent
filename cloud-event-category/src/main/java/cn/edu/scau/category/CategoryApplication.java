package cn.edu.scau.category;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 分类服务启动类
 * 扫描 cn.edu.scau 包下的组件，启用服务注册发现和 Feign 远程调用
 */
@SpringBootApplication(scanBasePackages = "cn.edu.scau")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "cn.edu.scau.category.feign")
public class CategoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(CategoryApplication.class, args);
    }
}
