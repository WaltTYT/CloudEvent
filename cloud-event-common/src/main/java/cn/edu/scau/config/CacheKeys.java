package cn.edu.scau.config;

/**
 * Redis 缓存键定义
 * 供文章服务写入展示名称缓存、分类服务在名称变更后删除缓存使用
 */
public final class CacheKeys {

    /** 分类名称缓存前缀，完整键为 前缀 + 分类ID */
    public static final String CATEGORY_NAME = "cache:category:name:";

    /** 用户名缓存前缀，完整键为 前缀 + 用户ID */
    public static final String USER_NAME = "cache:user:name:";

    /** 展示名称缓存有效期（秒） */
    public static final long NAME_CACHE_SECONDS = 1800L;

    private CacheKeys() {
    }
}
