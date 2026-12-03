package art.arcane.adapt.platform.event.block;

import art.arcane.adapt.api.TestStubs;
import art.arcane.adapt.platform.entity.PlayerInventoryRef;
import art.arcane.adapt.platform.entity.PlayerRef;
import art.arcane.adapt.platform.item.ItemRef;
import art.arcane.adapt.platform.world.BlockRef;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class BlockBreakEventTest {
  private final ItemRef held = TestStubs.stub(ItemRef.class, Map.of());
  private final PlayerInventoryRef inventory = TestStubs.stub(PlayerInventoryRef.class, Map.of("mainHand", args -> held));
  private final PlayerRef player = TestStubs.stub(PlayerRef.class, Map.of("inventory", args -> inventory));
  private final BlockRef block = TestStubs.stub(BlockRef.class, Map.of());

  @Test
  void aBreakWithoutAToolUsesTheHeldItem() {
    assertThat(new BlockBreakEvent(player, block, true, 0).tool()).isSameAs(held);
  }

  @Test
  void aBreakMadeWithAToolKeepsItAfterTheHandChanges() {
    ItemRef axe = TestStubs.stub(ItemRef.class, Map.of());
    assertThat(new BlockBreakEvent(player, block, false, 0, axe).tool()).isSameAs(axe);
  }
}
