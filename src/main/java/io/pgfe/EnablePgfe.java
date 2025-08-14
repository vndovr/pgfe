package io.pgfe;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
@Documented
@Inherited
@Import(PgfeConfiguration.class)
public @interface EnablePgfe {
}
