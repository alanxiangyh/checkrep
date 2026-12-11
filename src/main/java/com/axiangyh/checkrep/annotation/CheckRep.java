package com.axiangyh.checkrep.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Modifier;
import java.util.function.Predicate;

@Retention(RetentionPolicy.SOURCE)
@Target(ElementType.TYPE)
public @interface CheckRep {

    Visibility[] value() default Visibility.PUBLIC;

    enum Visibility {
        PUBLIC(Modifier::isPublic),
        PROTECTED(Modifier::isProtected),
        PACKAGE_PRIVATE(flag -> !Modifier.isPublic(flag) && !Modifier.isProtected(flag) && !Modifier.isPrivate(flag)),
        PRIVATE(Modifier::isPrivate);

        private final Predicate<Integer> isValidFlag;

        Visibility(Predicate<Integer> isValidFlag) {
            this.isValidFlag = isValidFlag;
        }

        public boolean isValidFlag(long flag) {
            return isValidFlag.test((int) flag);
        }
    }
}
