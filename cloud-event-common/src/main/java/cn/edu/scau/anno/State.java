package cn.edu.scau.anno;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import cn.edu.scau.Validation.StateValidation;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * 文章状态校验注解
 * 用于校验文章状态字段，值只能是"已发布"或"草稿"
 */
@Documented
@Target({ FIELD })
@Retention(RUNTIME)
@Constraint(validatedBy = {StateValidation.class})
public @interface State {

    String message() default "state参数的值只能是已发布或者草稿";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
