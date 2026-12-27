package art.arcane.adapt.content.adaptation.pickaxe;

import art.arcane.adapt.AdaptEnvironment;
import art.arcane.adapt.api.mutation.SkillPair;
import art.arcane.adapt.content.skill.SkillPickaxes;
import art.arcane.adapt.content.skill.SkillStealth;
import art.arcane.adapt.engine.mutation.MutationOrigin;
import art.arcane.adapt.engine.skill.SkillRegistry;
import art.arcane.adapt.engine.world.PlayerData;
import art.arcane.adapt.engine.world.PlayerSkillLine;
import art.arcane.adapt.platform.event.block.BlockBreakEvent;
import art.arcane.adapt.platform.event.block.BlockDropItemEvent;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.world.BlockRef;
import art.arcane.adapt.testkit.FakeBlockState;
import art.arcane.adapt.testkit.FakeItem;
import art.arcane.adapt.testkit.FakePlayer;
import art.arcane.adapt.testkit.TestAdapt;
import art.arcane.adapt.testkit.TestPlatform;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PickaxeMutationReloadTest {
  @Test
  void enablingPickaxesCollectsTheFirstDropForAnOnlineMutationHolder(@TempDir Path data) throws IOException {
    TestPlatform platform = TestPlatform.builder(data).build();
    try (TestAdapt adapt = TestAdapt.start(platform, List.of(SkillPickaxes.class, SkillStealth.class))) {
      SkillRegistry registry = adapt.core().getAdaptServer().getSkillRegistry();
      File config = data.resolve("pickaxe.json").toFile();
      assertThat(registry.hotReloadSkillConfig(SkillPickaxes.ID, "{\"enabled\":false}", config)).isTrue();
      assertThat(registry.getSkill(SkillPickaxes.ID)).isNull();

      FakePlayer player = platform.player("Delver", 0.5D, 61D, 0.5D);
      player.holding(FakeItem.tool("diamond_pickaxe", 1561));
      SkillPair pair = new SkillPair(SkillPickaxes.ID, SkillStealth.ID);
      PlayerSkillLine merged = new PlayerSkillLine();
      merged.setLine(pair.key());
      PlayerData saved = new PlayerData();
      saved.installMutation(pair, merged, new MutationOrigin(0D, 0D));
      Files.writeString(AdaptEnvironment.storageFile("players", player.uuid() + ".json").toPath(), saved.toJson(true));
      assertThat(adapt.join(player).getData().getMutations()).containsExactly(pair);

      assertThat(registry.hotReloadSkillConfig(SkillPickaxes.ID, "{\"enabled\":true}", config)).isTrue();
      assertThat(registry.getAdaptation(PickaxeDropToInventory.ID).getActiveLevel(player)).isEqualTo(1);
      BlockRef block = platform.world().set(0, 60, 0, "iron_ore").blockAt(0, 60, 0);
      adapt.post(new BlockBreakEvent(player, block, true, 0));
      block.setType(Id.minecraft("air"), false);
      BlockDropItemEvent drops = adapt.post(new BlockDropItemEvent(player, block, FakeBlockState.of("iron_ore"),
          new ArrayList<>(List.of(platform.world().createItemEntity(block.center().position(), FakeItem.of("raw_iron")))), null));

      assertThat(adapt.handlerFailures()).isEmpty();
      assertThat(drops.items()).isEmpty();
      assertThat(player.inventory().contains(Id.minecraft("raw_iron"), 1)).isTrue();
    }
  }
}
