package cn.edu.scau.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应结果封装类
 * @param <T> 响应数据类型
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;

    /**
     * 成功响应（带数据）
     */
    public static <E> Result<E> success(E data) {
        return new Result<>(0, "操作成功", data);
    }

    /**
     * 成功响应（不带数据）
     */
    public static Result success() {
        return new Result(0, "操作成功", null);
    }

    /**
     * 失败响应
     * @param message 错误信息
     */
    public static <E> Result<E> error(String message) {
        return new Result<>(1, message, null);
    }
}
