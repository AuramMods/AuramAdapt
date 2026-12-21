package art.arcane.adapt.client.server;

import art.arcane.adapt.AdaptConfig.SqlSettings.Mode;
import art.arcane.adapt.AdaptEnvironment;
import art.arcane.adapt.AdaptPorts;
import art.arcane.adapt.api.content.Adaptation;
import art.arcane.adapt.api.content.AdaptationConfig;
import art.arcane.adapt.api.content.SimpleAdaptation;
import art.arcane.adapt.api.content.SimpleSkill;
import art.arcane.adapt.api.content.SkillConfig;
import art.arcane.adapt.api.content.StatLines;
import art.arcane.adapt.client.link.ClientLink;
import art.arcane.adapt.client.protocol.ClientFrame;
import art.arcane.adapt.client.protocol.ClientProtocol;
import art.arcane.adapt.client.protocol.FeedbackKind;
import art.arcane.adapt.client.protocol.FrameCodec;
import art.arcane.adapt.client.protocol.ServerFrame;
import art.arcane.adapt.client.view.PlayerAccess;
import art.arcane.adapt.engine.player.PlayerApi;
import art.arcane.adapt.engine.world.AdaptPlayer;
import art.arcane.adapt.engine.world.PlayerSkillLine;
import art.arcane.adapt.pack.FakeMenuHost;
import art.arcane.adapt.platform.menu.ChestMenu;
import art.arcane.adapt.platform.menu.ClickKind;
import art.arcane.adapt.platform.menu.MenuClick;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Loc;
import art.arcane.adapt.testkit.FakePlayer;
import art.arcane.adapt.testkit.TestAdapt;
import art.arcane.adapt.testkit.TestBuilds;
import art.arcane.adapt.testkit.TestPlatform;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class RedesignSessionTest {
  private static final String LEGACY = """
      {"masterXp":9001,"skillLines":{"auram:chef":{"line":"auram:chef","xp":1234,"knowledge":7,
       "adaptations":{"auram:chef/pan_hand":{"id":"auram:chef/pan_hand","level":2,"knowledge":4}}}}}
      """;

  @TempDir
  Path folder;

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void chestReviewCanCancelAndConfirmOnce(boolean refund) throws Exception {
    FakeMenuHost menus = new FakeMenuHost();
    TestPlatform platform = TestPlatform.builder(folder).menus(menus).build();
    try (TestAdapt adapt = TestAdapt.startPersistent(platform, Mode.JSON, List.of(Chef.class))) {
      FakePlayer player = platform.player("Chest", 1, 64, 1);
      seedFile(player);
      AdaptPlayer owner = adapt.join(player);
      var profile = PlayerApi.profile(owner);
      Adaptation<?> power = adapt.core().getAdaptServer().getSkillRegistry().getAdaptation(Pan.ID);
      profile.skill(Chef.ID).lowerAdaptations(1);
      assertThat(profile.level(Pan.ID)).isEqualTo(2);
      AdaptScreens.openAdaptation(player, power);
      click(menus, player, 6, "Full refund").run();
      click(menus, player, 5, "Cancel").run();
      assertThat(power.getActiveLevel(player)).isZero();
      click(menus, player, refund ? 6 : 2, refund ? "Full refund" : "Keep rank 2").run();
      Runnable confirm = click(menus, player, 3, refund ? "Confirm refund" : "Confirm keep");
      confirm.run();
      confirm.run();
      assertThat(owner.getSkillLine(Chef.ID.toString()).getKnowledge()).isEqualTo(refund ? 11 : 7);
      assertThat(power.getActiveLevel(player)).isEqualTo(refund ? 0 : 2);
      assertThat(adapt.handlerFailures()).isEmpty();
    }
  }

  private Runnable click(FakeMenuHost menus, FakePlayer player, int column, String name) {
    var session = menus.current(player);
    int slot = ChestMenu.slot(1, column);
    var button = session.menu().button(slot);
    assertThat(button.icon().name()).contains(name);
    return () -> button.action().click(new MenuClick(player, session, slot, ClickKind.LEFT));
  }

  private void seedFile(FakePlayer player) throws Exception {
    Path file = AdaptEnvironment.storageFile("players", player.uuid() + ".json").toPath();
    Files.createDirectories(file.getParent());
    Files.writeString(file, LEGACY);
  }

  @ParameterizedTest
  @EnumSource(value = Mode.class, names = {"JSON", "SQLITE"})
  void bothChoicesSurviveServerRestartAndPacketReplay(Mode store) throws Exception {
    var accounts = TestPlatform.builder(folder).build();
    FakePlayer keep = accounts.player("Keep", 1, 64, 1);
    FakePlayer refund = accounts.player("Refund", 2, 64, 1);
    Id unlocked = Id.parse("auram:chef/knife_care");
    Id locked = Id.parse("auram:chef/kitchen_garden");
    for (int session = 0; session < 3; session++) {
      TestPlatform platform = TestPlatform.builder(folder).build();
      try (TestAdapt adapt = TestAdapt.startPersistent(platform, store, List.of(Chef.class))) {
        var link = new ClientUiServiceTest.RecordingLink();
        AdaptPorts.install(ClientLink.class, link);
        var service = adapt.core().getClientUi();
        var registry = adapt.core().getAdaptServer().getSkillRegistry();
        Adaptation<?> power = registry.getAdaptation(Pan.ID);
        long revision = registry.getCatalogRevision();
        String id = Pan.ID.toString();
        for (FakePlayer account : List.of(keep, refund)) {
          boolean giveBack = account == refund;
          FakePlayer player = platform.host().join(new FakePlayer(account, new Loc(platform.world(), 1, 64, 1)));
          if (session == 0) {
            if (store == Mode.JSON) {
              seedFile(player);
            } else {
              assertThat(adapt.core().getSqlManager().resetFencedData(player.uuid(), LEGACY).successful()).isTrue();
            }
          }
          AdaptPlayer owner = adapt.join(player);
          PlayerSkillLine line = owner.getSkillLine(Chef.ID.toString());
          var profile = PlayerApi.profile(owner);
          assertThat(profile.hasLegacyUnlock(Pan.ID)).as("purchase proof, session %d, %s", session, player.name()).isTrue();
          assertThat(line.getXp()).isEqualTo(1234);
          service.receive(player.uuid(), FrameCodec.encodeClient(new ClientFrame.Hello(ClientProtocol.VERSION,
              ClientProtocol.ALL, TestBuilds.CLIENT)));
          var access = link.frames(player.uuid()).stream().filter(ServerFrame.Player.class::isInstance)
              .map(ServerFrame.Player.class::cast).findFirst().orElseThrow().player().access();
          if (session == 0) {
            profile.importLegacyUnlock(unlocked, true);
            profile.importLegacyUnlock(locked, false);
            assertThat(profile.level(Pan.ID)).isEqualTo(2);
            assertThat(power.getActiveLevel(player)).isZero();
            assertThat(owner.getServer().hasOnlineLearner(player.uuid(), id)).as("paused listener").isFalse();
            assertThat(power.ownerLevel(player.uuid())).isZero();
            assertThat(power.canUse(player)).isFalse();
            assertThat(access.reviews()).containsEntry(id, new PlayerAccess.Review("Pan Hand", 4, true));
            service.receive(player.uuid(), FrameCodec.encodeClient(new ClientFrame.ResolveRedesign(id, giveBack, revision - 1)));
            assertThat(line.awaitingReview(id)).as("stale packet").isTrue();
            service.receive(player.uuid(), FrameCodec.encodeClient(new ClientFrame.ResolveRedesign(id, giveBack, revision)));
            assertThat(link.frames(player.uuid()).getLast()).isInstanceOfSatisfying(ServerFrame.Feedback.class,
                feedback -> assertThat(feedback.kind()).isEqualTo(FeedbackKind.SUCCESS));
          } else {
            assertThat(access.reviews()).isEmpty();
            if (giveBack) {
              assertThat(access.keptRefunds()).isEmpty();
            } else {
              assertThat(access.keptRefunds().get(id)).hasSize(2).startsWith(4);
            }
            profile.importLegacyUnlock(locked, true);
          }
          service.receive(player.uuid(), FrameCodec.encodeClient(new ClientFrame.ResolveRedesign(id, true, revision)));
          assertThat(link.frames(player.uuid()).getLast()).isInstanceOfSatisfying(ServerFrame.Feedback.class,
              feedback -> assertThat(feedback.kind()).isEqualTo(FeedbackKind.FAILURE));
          assertThat(profile.hasLegacyUnlock(unlocked)).as("proof import, session %d", session).isTrue();
          assertThat(profile.hasLegacyUnlock(locked)).isFalse();
          assertThat(power.getActiveLevel(player)).isEqualTo(giveBack ? 0 : 2);
          assertThat(owner.getServer().hasOnlineLearner(player.uuid(), id)).isEqualTo(!giveBack);
          assertThat(power.ownerLevel(player.uuid())).isEqualTo(giveBack ? 0 : 2);
          assertThat(owner.getServer().getOnlineAdaptationLevel(player.uuid(), Chef.ID.toString(), id))
              .isEqualTo(giveBack ? 0 : 2);
          assertThat(line.getKnowledge()).isEqualTo(giveBack ? 11 : 7);
          assertThat(owner.getData().getUsedPower()).isEqualTo(giveBack ? 0 : 1);
          owner.checkpoint().get(10, TimeUnit.SECONDS);
        }
        assertThat(adapt.handlerFailures()).isEmpty();
      }
    }
  }

  public static final class Chef extends SimpleSkill<SkillConfig> {
    public static final Id ID = Id.parse("auram:chef");

    public Chef() {
      super(ID);
      registerConfiguration(SkillConfig.class);
      setIcon(Id.minecraft("bread"));
      registerAdaptation(Pan.ID, Pan::new);
      registerGroup(text("group.tools"), List.of(Pan.ID));
    }
  }

  public static final class Pan extends SimpleAdaptation<Pan.Config> {
    public static final Id ID = Id.parse("auram:chef/pan_hand");

    public Pan() {
      super(ID);
      registerConfiguration(Config.class);
      setIcon(Id.minecraft("iron_ingot"));
    }

    @Override
    public void addStats(int level, StatLines lines) {
      statLore(lines, Integer.toString(level), 1);
    }

    public static final class Config extends AdaptationConfig {
      public Config() {
        maxLevel = 3;
      }
    }
  }
}
