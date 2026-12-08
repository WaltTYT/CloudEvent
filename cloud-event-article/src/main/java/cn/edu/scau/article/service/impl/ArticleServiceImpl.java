package cn.edu.scau.article.service.impl;

import cn.edu.scau.article.feign.CategoryFeignClient;
import cn.edu.scau.article.feign.UserFeignClient;
import cn.edu.scau.article.mapper.ArticleMapper;
import cn.edu.scau.article.service.ArticleMessageService;
import cn.edu.scau.article.service.ArticleService;
import cn.edu.scau.config.CacheKeys;
import cn.edu.scau.pojo.Article;
import cn.edu.scau.pojo.Category;
import cn.edu.scau.pojo.PageBean;
import cn.edu.scau.pojo.Result;
import cn.edu.scau.pojo.User;
import cn.edu.scau.utils.ThreadLocalUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 文章业务服务实现类
 * 实现文章的增删改查、分页查询、状态管理以及远程调用填充分类/作者信息
 */
@Service
public class ArticleServiceImpl implements ArticleService {
    @Autowired
    private ArticleMapper articleMapper;

    @Autowired(required = false)
    private CategoryFeignClient categoryFeignClient;

    @Autowired(required = false)
    private UserFeignClient userFeignClient;

    @Autowired
    private ArticleMessageService articleMessageService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 新增文章，设置创建时间/更新时间/创建用户，校验分类归属后保存；
     * 仅“已发布”文章发送发布通知，草稿不触发
     */
    @Override
    public void add(Article article) {
        article.setUpdateTime(LocalDateTime.now());
        article.setCreateTime(LocalDateTime.now());
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        article.setCreateUser(userId);
        checkCategoryOwnership(article.getCategoryId(), userId);
        articleMapper.add(article);
        bumpPublishedVersion();
        // 草稿不是发布行为，只有已发布文章才发送发布通知
        if ("已发布".equals(article.getState())) {
            articleMessageService.sendArticlePublish(article);
        }
    }

    /**
     * 获取分类名称，优先读缓存，未命中时远程查询并回填缓存；Redis 不可用时直接走远程查询
     */
    private String getCategoryName(Integer categoryId) {
        if (categoryId == null) {
            return null;
        }
        String key = CacheKeys.CATEGORY_NAME + categoryId;
        try {
            String cached = stringRedisTemplate.opsForValue().get(key);
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            // Redis 不可用时回退到远程查询，不阻塞主流程
        }
        if (categoryFeignClient == null) {
            return null;
        }
        try {
            Result<Category> result = categoryFeignClient.getCategoryById(categoryId);
            if (result != null && result.getData() != null) {
                String name = result.getData().getCategoryName();
                if (name != null) {
                    try {
                        stringRedisTemplate.opsForValue()
                                .set(key, name, CacheKeys.NAME_CACHE_SECONDS, TimeUnit.SECONDS);
                    } catch (Exception e) {
                        // 缓存写入失败不影响返回结果
                    }
                }
                return name;
            }
        } catch (Exception e) {
            // 远程调用失败时返回空名称
        }
        return null;
    }

    /**
     * 获取作者用户名，优先读缓存，未命中时远程查询并回填缓存
     */
    private String getAuthorName(Integer userId) {
        if (userId == null) {
            return null;
        }
        String key = CacheKeys.USER_NAME + userId;
        try {
            String cached = stringRedisTemplate.opsForValue().get(key);
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            // Redis 不可用时回退到远程查询
        }
        if (userFeignClient == null) {
            return null;
        }
        try {
            Result<User> result = userFeignClient.getUserById(userId);
            if (result != null && result.getData() != null) {
                String name = result.getData().getUsername();
                if (name != null) {
                    try {
                        stringRedisTemplate.opsForValue()
                                .set(key, name, CacheKeys.NAME_CACHE_SECONDS, TimeUnit.SECONDS);
                    } catch (Exception e) {
                        // 缓存写入失败不影响返回结果
                    }
                }
                return name;
            }
        } catch (Exception e) {
            // 远程调用失败时返回空名称
        }
        return null;
    }

    /**
     * 校验分类存在且归属于当前用户；查询失败或校验不通过时抛出异常，阻止文章落库
     */
    private void checkCategoryOwnership(Integer categoryId, Integer userId) {
        Result<Category> categoryResult;
        try {
            categoryResult = categoryFeignClient.getCategoryById(categoryId);
        } catch (Exception e) {
            throw new RuntimeException("分类服务不可用，无法确认分类，文章未保存");
        }
        if (categoryResult == null || categoryResult.getData() == null) {
            throw new RuntimeException("分类不存在，文章未保存");
        }
        if (!userId.equals(categoryResult.getData().getCreateUser())) {
            throw new RuntimeException("分类不属于当前用户，文章未保存");
        }
    }

    /**
     * 分页查询当前用户的文章列表（管理端）
     */
    @Override
    public PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state) {
        PageBean<Article> pb = new PageBean<>();
        PageHelper.startPage(pageNum, pageSize);
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        List<Article> as = articleMapper.list(userId, categoryId, state);
        Page<Article> p = (Page<Article>) as;
        pb.setTotal(p.getTotal());
        pb.setItems(as);
        return pb;
    }

    /**
     * 分页查询已发布文章列表（前台）
     * 缓存只保存总数与文章 ID 顺序，命中后按 ID 回表取正文，
     * 因此正文始终是最新数据，只有分页成员与排序可能滞后
     */
    @Override
    public PageBean<Article> listPublished(Integer pageNum, Integer pageSize, Integer categoryId) {
        String version = currentPublishedVersion();
        String key = CacheKeys.ARTICLE_PUBLISHED + version + ":"
                + (categoryId == null ? "all" : categoryId) + ":" + pageNum + ":" + pageSize;
        String cached = readCache(key);
        if (cached != null) {
            PageBean<Article> cachedPage = parsePublishedPage(cached);
            if (cachedPage != null) {
                return cachedPage;
            }
        }

        PageBean<Article> pb = new PageBean<>();
        PageHelper.startPage(pageNum, pageSize);
        List<Article> as = articleMapper.listPublished(categoryId);
        fillDisplayNames(as);
        Page<Article> p = (Page<Article>) as;
        pb.setTotal(p.getTotal());
        pb.setItems(as);

        writeCache(key, formatPublishedPage(pb));
        return pb;
    }

    /**
     * 解析已发布列表缓存，并按缓存的 ID 顺序批量回表取正文
     */
    private PageBean<Article> parsePublishedPage(String cached) {
        try {
            int sep = cached.indexOf('|');
            if (sep < 0) {
                return null;
            }
            long total = Long.parseLong(cached.substring(0, sep));
            String idPart = cached.substring(sep + 1);
            List<Integer> ids = new ArrayList<>();
            if (!idPart.isEmpty()) {
                for (String s : idPart.split(",")) {
                    if (!s.isEmpty()) {
                        ids.add(Integer.valueOf(s));
                    }
                }
            }
            PageBean<Article> pb = new PageBean<>();
            pb.setTotal(total);
            if (ids.isEmpty()) {
                pb.setItems(new ArrayList<>());
                return pb;
            }
            Map<Integer, Article> byId = new HashMap<>();
            for (Article article : articleMapper.findByIds(ids)) {
                byId.put(article.getId(), article);
            }
            List<Article> ordered = new ArrayList<>();
            for (Integer id : ids) {
                Article article = byId.get(id);
                if (article != null) {
                    ordered.add(article);
                }
            }
            fillDisplayNames(ordered);
            pb.setItems(ordered);
            return pb;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 填充分类名称与作者名称，两者优先读 REDIS-001 的名称缓存
     */
    private void fillDisplayNames(List<Article> articles) {
        if (articles == null) {
            return;
        }
        for (Article article : articles) {
            article.setCategoryName(getCategoryName(article.getCategoryId()));
            article.setAuthorName(getAuthorName(article.getCreateUser()));
        }
    }

    /**
     * 序列化为“总数|ID1,ID2,...”，不保存正文与时间字段
     */
    private static String formatPublishedPage(PageBean<Article> pb) {
        StringBuilder sb = new StringBuilder();
        sb.append(pb.getTotal() == null ? 0L : pb.getTotal()).append('|');
        List<Article> items = pb.getItems();
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(items.get(i).getId());
            }
        }
        return sb.toString();
    }

    /**
     * 读取缓存，Redis 不可用时返回 null 并回源查询
     */
    private String readCache(String key) {
        try {
            return stringRedisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 写入缓存，失败不影响查询结果
     */
    private void writeCache(String key, String value) {
        try {
            stringRedisTemplate.opsForValue()
                    .set(key, value, CacheKeys.ARTICLE_PUBLISHED_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            // 缓存写入失败时下次仍回源
        }
    }

    /**
     * 读取当前缓存版本号，未初始化时按 0 处理
     */
    private String currentPublishedVersion() {
        try {
            String version = stringRedisTemplate.opsForValue().get(CacheKeys.ARTICLE_PUBLISHED_VERSION);
            return version == null ? "0" : version;
        } catch (Exception e) {
            return "0";
        }
    }

    /**
     * 写操作后自增版本号，使所有旧的已发布列表缓存整体失效
     */
    private void bumpPublishedVersion() {
        try {
            stringRedisTemplate.opsForValue().increment(CacheKeys.ARTICLE_PUBLISHED_VERSION);
        } catch (Exception e) {
            // Redis 不可用时忽略，缓存会随 TTL 过期
        }
    }

    /**
     * 根据ID查询文章详情，并填充分类名称
     */
    @Override
    public Article findById(Integer id) {
        Article article = articleMapper.findById(id);
        if (article != null) {
            article.setCategoryName(getCategoryName(article.getCategoryId()));
        }
        return article;
    }

    /**
     * 更新文章内容，以“文章 ID + 当前用户 ID”为条件执行，校验分类归属，防止越权修改
     */
    @Override
    public boolean update(Article article) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        checkCategoryOwnership(article.getCategoryId(), userId);
        article.setUpdateTime(LocalDateTime.now());
        int rows = articleMapper.update(article, userId);
        if (rows == 0) {
            return false;
        }
        // 更新成功后发送操作日志消息
        Article latest = articleMapper.findById(article.getId());
        articleMessageService.sendArticleLog(latest, "update");
        bumpPublishedVersion();
        return true;
    }

    /**
     * 更新文章状态，以“文章 ID + 当前用户 ID”为条件执行，并异步发送操作日志消息
     */
    @Override
    public boolean updateState(Integer id, String state) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        int rows = articleMapper.updateState(id, state, userId);
        if (rows == 0) {
            return false;
        }
        // 异步发送文章操作日志消息
        Article article = articleMapper.findById(id);
        articleMessageService.sendArticleLog(article, "updateState");
        bumpPublishedVersion();
        return true;
    }

    /**
     * 统计指定分类下的文章数量，供分类服务删除前校验引用
     */
    @Override
    public int countByCategory(Integer categoryId) {
        return articleMapper.countByCategory(categoryId);
    }

    /**
     * 删除文章，以“文章 ID + 当前用户 ID”为条件执行，删除前查询文章信息用于发送操作日志消息
     */
    @Override
    public boolean deleteById(Integer id) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        // 删除前先查询文章信息，用于发送日志消息
        Article article = articleMapper.findById(id);
        if (article == null || !userId.equals(article.getCreateUser())) {
            return false;
        }
        int rows = articleMapper.deleteById(id, userId);
        if (rows == 0) {
            return false;
        }
        // 异步发送文章操作日志消息
        articleMessageService.sendArticleLog(article, "delete");
        bumpPublishedVersion();
        return true;
    }
}
