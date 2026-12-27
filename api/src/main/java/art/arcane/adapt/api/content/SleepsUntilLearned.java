package art.arcane.adapt.api.content;

import org.jetbrains.annotations.ApiStatus;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * On an adaptation from another mod or plugin: its digging, combat, click, death, target and spawn handlers do nothing
 * until some player online since the server started has had it, so Adapt need not call them before that. Adapt's own
 * adaptations always work this way. Mark the handlers that must run anyway with {@link RunsWithoutLearnedAdaptation}.
 */
@Documented
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@ApiStatus.AvailableSince("3.0.16")
public @interface SleepsUntilLearned {
}
