package art.arcane.adapt.api.client;

import org.jetbrains.annotations.ApiStatus;

/** Identifies Adapt drawing on the calling thread for integrations such as screen recoloring. */
@ApiStatus.Experimental
public final class ClientRendering {
  private final ThreadLocal<Boolean> active = new ThreadLocal<>();
  private final Scope outer = () -> active.set(false);
  private static final Scope NESTED = () -> {};

  ClientRendering() {
  }

  public boolean active() {
    return Boolean.TRUE.equals(active.get());
  }

  /** Marks a synchronous draw of Adapt UI, including addon-owned previews. */
  public void draw(Runnable render) {
    try (Scope ignored = begin()) {
      render.run();
    }
  }

  /** Marks the current thread until closed. Use in a try-with-resources block. */
  public Scope begin() {
    if (active()) {
      return NESTED;
    }
    active.set(true);
    return outer;
  }

  @ApiStatus.Experimental
  public interface Scope extends AutoCloseable {
    @Override
    void close();
  }
}
