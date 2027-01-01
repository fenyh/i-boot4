package com.i.boot.api.starter.configuration;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.core.type.AnnotatedTypeMetadata;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Conditional(ConditionalOnRuleMode.OnRuleMode.class)
public @interface ConditionalOnRuleMode {
    String property();
    String value();

    class OnRuleMode implements Condition {
        @Override
        public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
            var rule = metadata.getAnnotations().get(ConditionalOnRuleMode.class);
            var env = context.getEnvironment();
            String mode = env.getProperty(rule.getString("property"));
            if (mode == null) {
                mode = "caffeine".equals(env.getProperty("i-boot.cache.type", "caffeine")) ? "sentinel" : "redis";
            }
            return rule.getString("value").equalsIgnoreCase(mode);
        }
    }
}
