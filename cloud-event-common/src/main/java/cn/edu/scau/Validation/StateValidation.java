package cn.edu.scau.Validation;

import cn.edu.scau.anno.State;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 文章状态校验器
 * 校验文章状态字段的值只能是"已发布"或"草稿"
 */
public class StateValidation implements ConstraintValidator<State, String> {

    /** 合法的文章状态集合，供校验器与接口层复用 */
    public static final java.util.Set<String> VALID_STATES = java.util.Set.of("已发布", "草稿");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value != null && VALID_STATES.contains(value);
    }
}
