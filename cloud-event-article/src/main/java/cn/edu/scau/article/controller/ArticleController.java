package cn.edu.scau.article.controller;

import cn.edu.scau.Validation.StateValidation;
import cn.edu.scau.article.service.ArticleService;
import cn.edu.scau.pojo.Article;
import cn.edu.scau.pojo.PageBean;
import cn.edu.scau.pojo.Result;
import cn.edu.scau.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 文章管理控制器
 * 该控制器提供文章的增删改查功能，包括：
 * - 文章的创建、删除、修改
 * - 文章列表分页查询（支持分类和状态筛选）
 * - 已发布文章列表查询
 * - 文章详情查询
 * - 文章状态变更（如发布、下架等）
 * @see ArticleService
 */
@RestController
@RequestMapping("/article")
public class ArticleController {

    private static final int DEFAULT_PAGE_NUM = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    @Autowired
    private ArticleService articleService;

    /**
     * 规范化页码：缺失或非正数时回退为第一页
     */
    private static int normalizePageNum(Integer pageNum) {
        return (pageNum == null || pageNum < 1) ? DEFAULT_PAGE_NUM : pageNum;
    }

    /**
     * 规范化每页数量：缺失或非正数时取默认值，超过上限时截断
     */
    private static int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }

    /**
     * 新增文章
     * 接收前端传入的文章数据，经过参数校验后保存到数据库。
     * @param article 文章实体对象，包含文章的标题、内容、分类等信息
     * @return 操作结果
     */
    @PostMapping
    public Result add(@RequestBody @Validated Article article) {
        articleService.add(article);
        return Result.success();
    }

    /**
     * 分页查询文章列表
     * 支持按分类ID和文章状态进行筛选，返回分页后的文章数据。
     * @param pageNum    当前页码
     * @param pageSize   每页显示数量
     * @param categoryId 分类ID（可选，用于按分类筛选）
     * @param state      文章状态（可选，用于按状态筛选，如 draft/published）
     * @return 分页文章数据
     */
    @GetMapping
    public Result<PageBean<Article>> list(
            Integer pageNum,
            Integer pageSize,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String state
    ) {
        PageBean<Article> pb = articleService.list(
                normalizePageNum(pageNum), normalizePageSize(pageSize), categoryId, state);
        return Result.success(pb);
    }

    /**
     * 查询已发布的文章列表
     * 仅返回状态为"已发布"的文章，支持按分类筛选。
     * 该接口主要面向前台用户展示。
     * @param pageNum    当前页码
     * @param pageSize   每页显示数量
     * @param categoryId 分类ID（可选，用于按分类筛选）
     * @return 分页文章数据
     */
    @GetMapping("/published")
    public Result<PageBean<Article>> published(
            Integer pageNum, Integer pageSize,
            @RequestParam(required = false) Integer categoryId) {
        PageBean<Article> pb = articleService.listPublished(
                normalizePageNum(pageNum), normalizePageSize(pageSize), categoryId);
        return Result.success(pb);
    }

    /**
     * 查询文章详情
     * 根据文章ID查询单篇文章的详细信息；草稿仅允许作者本人查看。
     * @param id 文章ID
     * @return 文章详细信息
     */
    @GetMapping("/detail")
    public Result<Article> detail(Integer id) {
        Article article = articleService.findById(id);
        // 草稿文章阻止非作者访问；已发布文章维持现有公开展示规则
        if (article != null && "草稿".equals(article.getState())) {
            Map<String, Object> map = ThreadLocalUtil.get();
            Integer userId = map == null ? null : (Integer) map.get("id");
            if (!article.getCreateUser().equals(userId)) {
                return Result.error("文章不存在或无权查看");
            }
        }
        return Result.success(article);
    }

    /**
     * 统计指定分类下的文章数量（供分类服务删除前校验引用）
     * 该接口不校验登录以便服务间调用，只返回数量，不暴露文章内容
     * @param categoryId 分类ID
     * @return 文章数量
     */
    @GetMapping("/countByCategory")
    public Result<Integer> countByCategory(@RequestParam("categoryId") Integer categoryId) {
        return Result.success(articleService.countByCategory(categoryId));
    }

    /**
     * 更新文章内容
     * 编辑已有文章，以“文章 ID + 当前用户 ID”为条件执行，防止越权修改。
     * @param article 文章实体，必须包含 id
     * @return 操作结果
     */
    @PutMapping
    public Result update(@RequestBody @Validated Article article) {
        if (article.getId() == null) {
            return Result.error("文章ID不能为空");
        }
        return articleService.update(article)
                ? Result.success()
                : Result.error("文章不存在或无权限修改");
    }

    /**
     * 更新文章状态
     * 通过请求体传递文章ID和目标状态，用于发布、下架文章等操作。
     * 写库前校验 ID、字段类型及状态合法性。
     * @param params 请求参数，包含：
     *               - id: 文章ID
     *               - state: 目标状态（仅允许"已发布"或"草稿"）
     * @return 操作结果
     */
    @PatchMapping("/state")
    public Result updateState(@RequestBody Map<String, Object> params) {
        Object idVal = params.get("id");
        Object stateVal = params.get("state");
        if (idVal == null) {
            return Result.error("文章ID不能为空");
        }
        Integer id;
        try {
            id = Integer.valueOf(idVal.toString());
        } catch (NumberFormatException e) {
            return Result.error("文章ID格式错误");
        }
        if (!(stateVal instanceof String) || !StateValidation.VALID_STATES.contains(stateVal)) {
            return Result.error("状态值不合法");
        }
        return articleService.updateState(id, (String) stateVal)
                ? Result.success()
                : Result.error("文章不存在或无权限操作");
    }

    /**
     * 删除文章
     * 根据文章ID删除指定文章，仅限本人创建的文章。
     * @param id 文章ID
     * @return 操作结果
     */
    @DeleteMapping
    public Result delete(Integer id) {
        if (id == null) {
            return Result.error("文章ID不能为空");
        }
        return articleService.deleteById(id)
                ? Result.success()
                : Result.error("文章不存在或无权限删除");
    }
}
