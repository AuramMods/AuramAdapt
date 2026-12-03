package art.arcane.adapt.api.event;

import art.arcane.adapt.platform.entity.PlayerRef;
import art.arcane.adapt.platform.event.AdaptEvent;
import art.arcane.adapt.platform.value.Id;
import org.jetbrains.annotations.ApiStatus;

/** A positive knowledge grant after adjustments and crediting. Learning and refunds do not fire this event. */
@ApiStatus.Experimental
public final class KnowledgeGrantedEvent extends AdaptEvent {
  private final PlayerRef player;
  private final Id skill;
  private final String lineKey;
  private final long amount;
  private final int level;
  private final double progress;

  public KnowledgeGrantedEvent(PlayerRef player, Id skill, String lineKey, long amount, int level, double progress) {
    this.player = player;
    this.skill = skill;
    this.lineKey = lineKey;
    this.amount = amount;
    this.level = level;
    this.progress = progress;
  }

  public PlayerRef player() { return player; }
  public Id skill() { return skill; }
  /** The exact progress line, which can differ from the lead skill's id for a mutated line. */
  public String lineKey() { return lineKey; }
  public long amount() { return amount; }
  public int level() { return level; }
  public double progress() { return progress; }
}
