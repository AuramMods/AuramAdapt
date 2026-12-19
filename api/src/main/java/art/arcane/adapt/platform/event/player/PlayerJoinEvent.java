package art.arcane.adapt.platform.event.player;

import art.arcane.adapt.platform.entity.PlayerRef;
import art.arcane.adapt.platform.event.AdaptEvent;
import org.jetbrains.annotations.ApiStatus;

import java.util.Objects;

/** A player joined. Posted after the player is in the world. Read-only. */
@ApiStatus.AvailableSince("1.0.0")
public class PlayerJoinEvent extends AdaptEvent {
  private final PlayerRef player;
  private final boolean localConnection;

  public PlayerJoinEvent(PlayerRef player) {
    this(player, false);
  }

  public PlayerJoinEvent(PlayerRef player, boolean localConnection) {
    this.player = Objects.requireNonNull(player, "player");
    this.localConnection = localConnection;
  }

  /** The player who joined. */
  public PlayerRef player() {
    return player;
  }

  public boolean localConnection() {
    return localConnection;
  }
}
