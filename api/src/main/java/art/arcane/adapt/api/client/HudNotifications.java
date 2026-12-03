package art.arcane.adapt.api.client;

import org.jetbrains.annotations.ApiStatus;

import java.util.function.BooleanSupplier;

/** Client HUD activity. Call from the client thread. */
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface HudNotifications {
  /** Waits to show XP, knowledge and level-up visuals while any registered condition is true. */
  Registration holdNotificationsWhile(BooleanSupplier condition);

  /** Adds credited knowledge to the tracker. The supplied progress is used until a skill snapshot arrives. */
  void showKnowledge(String lineKey, long amount, int level, double progress);

  @ApiStatus.Experimental
  interface Registration extends AutoCloseable {
    @Override void close();
  }
}
