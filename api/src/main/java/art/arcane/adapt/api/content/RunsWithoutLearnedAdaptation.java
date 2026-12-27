package art.arcane.adapt.api.content;

import org.jetbrains.annotations.ApiStatus;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Lets an adaptation's move or jump handler run for players who have not learned it. Those two events are frequent
 * enough that Adapt only delivers them for online learners unless the handler is marked.
 *
 * <p>Digging, combat, click, death, target and spawn handlers of Adapt's own adaptations are left out until a player
 * online since the server started has had the adaptation. Mark a handler that matters before that: one that serves
 * another adaptation, acts on something saved with the world, or decides something before it asks for a level.
 */
@ApiStatus.AvailableSince("1.0.0")
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RunsWithoutLearnedAdaptation {
}
