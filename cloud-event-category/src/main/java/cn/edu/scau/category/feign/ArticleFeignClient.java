package cn.edu.scau.category.feign;

import cn.edu.scau.pojo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 文章服务远程调用接口
 * 用于分类删除前确认该分类是否仍被文章引用
 */
@FeignClient(name = "cloud-event-article")
public interface ArticleFeignClient {

    /**
     * 统计指定分类下的文章数量
     * @param categoryId 分类ID
     * @return 文章数量
     */
    @GetMapping("/article/countByCategory")
    Result<Integer> countByCategory(@RequestParam("categoryId") Integer categoryId);
}
