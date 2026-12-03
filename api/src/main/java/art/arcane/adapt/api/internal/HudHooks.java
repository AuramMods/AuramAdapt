package art.arcane.adapt.api.internal;

import art.arcane.adapt.api.client.HudNotifications;
import org.jetbrains.annotations.ApiStatus;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;

@ApiStatus.Internal
public final class HudHooks implements HudNotifications {
  public static final HudHooks INSTANCE = new HudHooks();
  private final CopyOnWriteArrayList<BooleanSupplier> holds = new CopyOnWriteArrayList<>();
  private KnowledgeSink knowledge = (lineKey, amount, level, progress) -> {};

  private HudHooks() {}

  @Override
  public Registration holdNotificationsWhile(BooleanSupplier condition) {
    BooleanSupplier checked = Objects.requireNonNull(condition, "condition");
    BooleanSupplier registration = checked::getAsBoolean;
    holds.add(registration);
    return () -> holds.remove(registration);
  }

  public boolean holding() {
    for (BooleanSupplier condition : holds) {
      if (condition.getAsBoolean()) return true;
    }
    return false;
  }

  @Override
  public void showKnowledge(String lineKey, long amount, int level, double progress) {
    if (lineKey != null && !lineKey.isBlank() && amount > 0 && level >= 0 && Double.isFinite(progress)) {
      knowledge.show(lineKey, amount, level, progress);
    }
  }

  public void bind(KnowledgeSink sink) {
    knowledge = Objects.requireNonNull(sink, "sink");
  }

  @FunctionalInterface
  public interface KnowledgeSink {
    void show(String lineKey, long amount, int level, double progress);
  }
}
