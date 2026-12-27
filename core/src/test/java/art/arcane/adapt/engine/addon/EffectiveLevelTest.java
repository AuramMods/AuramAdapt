package art.arcane.adapt.engine.addon;

import art.arcane.adapt.AdaptEnvironment;
import art.arcane.adapt.api.AdaptApi;
import art.arcane.adapt.api.addon.AdaptAddon;
import art.arcane.adapt.api.addon.ContentRegistrar;
import art.arcane.adapt.api.content.Adaptation;
import art.arcane.adapt.api.content.AdaptationConfig;
import art.arcane.adapt.api.content.RunsWithoutLearnedAdaptation;
import art.arcane.adapt.api.content.SimpleAdaptation;
import art.arcane.adapt.api.content.SleepsUntilLearned;
import art.arcane.adapt.api.content.SimpleSkill;
import art.arcane.adapt.api.content.SkillConfig;
import art.arcane.adapt.api.content.StatLines;
import art.arcane.adapt.api.player.LearnOptions;
import art.arcane.adapt.api.player.LearnResult;
import art.arcane.adapt.api.player.PlayerProfile;
import art.arcane.adapt.engine.protection.RegionGrantRuntime;
import art.arcane.adapt.engine.protection.RegionPolicy;
import art.arcane.adapt.engine.protection.RegionPolicyService;
import art.arcane.adapt.engine.protection.RegionPolicySource;
import art.arcane.adapt.platform.entity.PlayerRef;
import art.arcane.adapt.platform.event.EventPriority;
import art.arcane.adapt.platform.event.Handle;
import art.arcane.adapt.platform.event.entity.DamageCause;
import art.arcane.adapt.platform.event.entity.EntityDamageByEntityEvent;
import art.arcane.adapt.platform.event.entity.EntityDamageEvent;
import art.arcane.adapt.platform.event.entity.EntityTargetEvent;
import art.arcane.adapt.platform.event.player.PlayerMoveEvent;
import art.arcane.adapt.platform.event.player.PlayerQuitEvent;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.testkit.FakePlayer;
import art.arcane.adapt.testkit.TestAdapt;
import art.arcane.adapt.testkit.TestPlatform;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EffectiveLevelTest {
  static final Id LIFT = Id.of("lift", "lift");
  static final Id BOOSTER = Id.of("lift", "lift/booster");
  static final Id LIFTED = Id.of("lift", "lift/lifted");
  static final Id VISITOR = Id.of("lift", "lift/visitor");

  @TempDir
  Path data;

  private TestAdapt adapt;
  private FakePlayer player;
  private Lifted lifted;

  @BeforeEach
  void start() {
    TestPlatform platform = TestPlatform.builder(data).build();
    player = platform.player("Lifter", 0.5D, 61D, 0.5D);
    adapt = TestAdapt.start(platform, new LiftAddon());
    adapt.join(player);
    lifted = (Lifted) AdaptApi.content().adaptation(LIFTED).orElseThrow();
  }

  @AfterEach
  void stop() {
    adapt.close();
  }

  @Test
  void aHeldBoosterRaisesTheActiveLevelOfAnUnlearnedAdaptation() {
    assertThat(lifted.getActiveLevel(player)).isZero();
    assertThat(lifted.hasActiveAdaptation(player)).isFalse();

    learn(BOOSTER, 1);

    assertThat(lifted.getLevel(player)).isZero();
    assertThat(lifted.getActiveLevel(player)).isEqualTo(2);
    assertThat(lifted.hasActiveAdaptation(player)).isTrue();
    assertThat(lifted.getActiveDeathLevel(player)).isEqualTo(2);
  }

  @Test
  void theRaisedLevelStaysWithinTheMaxLevelAndTheQuerysTerms() {
    learn(BOOSTER, 3);

    assertThat(lifted.getActiveLevel(player)).isEqualTo(lifted.getMaxLevel());
    assertThat(lifted.getActiveLevel(player, (PlayerRef candidate) -> false)).isZero();
    assertThat(lifted.getActiveBlockBreakLevel(player, player.location())).isZero();
  }

  @Test
  void moveHandlersReachAPlayerWhoseLevelIsOnlyRaised() {
    adapt.post(new PlayerMoveEvent(player, player.location(), player.location().add(1D, 0D, 0D)));
    assertThat(lifted.moves.get()).isZero();

    learn(BOOSTER, 1);
    adapt.post(new PlayerMoveEvent(player, player.location(), player.location().add(1D, 0D, 0D)));

    assertThat(lifted.moves.get()).isEqualTo(1);
  }

  @Test
  void firstHolderEnablesOrdinaryAndHighestHandlersAcrossThreadsUntilShutdown() throws IOException {
    Booster booster = (Booster) AdaptApi.content().adaptation(BOOSTER).orElseThrow();
    assertThat(adapt.bus().hasListeners(EntityTargetEvent.class, EventPriority.HIGH)).isFalse();
    assertThat(adapt.core().getRegistrar().damageDispatcher().isEmpty()).isTrue();
    assertThat(adapt.bus().hasListeners(EntityDamageByEntityEvent.class, EventPriority.HIGHEST)).isFalse();
    adapt.post(new EntityTargetEvent(player, null, null));
    hit();
    assertThat(booster.calls).containsExactly("marked");
    assertThat(lifted.targets).isEqualTo(1);

    learn(BOOSTER, 1);
    assertThat(adapt.bus().hasListeners(EntityTargetEvent.class, EventPriority.HIGH)).isTrue();
    assertThat(adapt.bus().hasListeners(EntityDamageByEntityEvent.class, EventPriority.HIGHEST)).isTrue();
    assertThat(adapt.bus().hasListeners(EntityDamageEvent.class, EventPriority.HIGHEST)).isFalse();
    CompletableFuture.runAsync(() -> adapt.post(new EntityTargetEvent(player, null, null))).join();
    hit();
    assertThat(booster.calls).containsExactly("marked", "marked", "target", "base", "highest");
    String saved = adapt.core().getAdaptServer().getPlayer(player).getData().toJson(true);
    adapt.post(new PlayerQuitEvent(player));
    assertThat(adapt.core().getAdaptServer().hasOnlineLearner(BOOSTER.toString())).isFalse();
    booster.calls.clear();
    hit();
    assertThat(booster.calls).containsExactly("base", "highest");

    adapt.close();
    TestPlatform platform = TestPlatform.builder(data.resolve("second")).build();
    adapt = TestAdapt.start(platform, new LiftAddon());
    assertThat(adapt.bus().hasListeners(EntityTargetEvent.class, EventPriority.HIGH)).isFalse();
    player = platform.player("Returning", 0.5D, 61D, 0.5D);
    Files.writeString(AdaptEnvironment.storageFile("players", player.uuid() + ".json").toPath(), saved);
    adapt.join(player);
    hit();
    Booster reloaded = (Booster) AdaptApi.content().adaptation(BOOSTER).orElseThrow();
    assertThat(reloaded.calls).containsExactly("base", "highest");
    assertThat(adapt.handlerFailures()).isEmpty();
  }

  @Test
  void anAddonsAbilityThatDoesNotOptInHearsEverything() {
    hit();
    assertThat(((Visitor) AdaptApi.content().adaptation(VISITOR).orElseThrow()).hits).isEqualTo(1);
  }

  private void hit() {
    adapt.post(new EntityDamageByEntityEvent(player, player, player, DamageCause.ENTITY_ATTACK,
        Id.minecraft("player_attack"), 1, false, null));
  }

  @Test
  void regionGrantEnablesHandlersBeforeNextEvent() {
    RegionPolicySource source = mock(RegionPolicySource.class);
    when(source.resolve(player, player.location())).thenReturn(new RegionPolicy(true, 1D, 0, Set.of(BOOSTER.toString())));
    RegionPolicyService.install(source);
    try {
      assertThat(adapt.bus().hasListeners(EntityTargetEvent.class, EventPriority.HIGH)).isFalse();
      RegionGrantRuntime.refresh(adapt.core().getAdaptServer().getPlayer(player), player.location());
      assertThat(adapt.bus().hasListeners(EntityTargetEvent.class, EventPriority.HIGH)).isTrue();
      hit();
      Booster booster = (Booster) AdaptApi.content().adaptation(BOOSTER).orElseThrow();
      assertThat(booster.calls).containsExactly("base", "highest");
    } finally {
      RegionPolicyService.clear();
    }
  }

  @Test
  void propertyDisablesTheHolderGate() {
    adapt.close();
    String previous = System.setProperty("adapt.gate", "false");
    try {
      adapt = TestAdapt.start(TestPlatform.builder(data.resolve("ungated")).build(), new LiftAddon());
      assertThat(adapt.bus().hasListeners(EntityTargetEvent.class, EventPriority.HIGH)).isTrue();
      assertThat(adapt.bus().hasListeners(EntityDamageByEntityEvent.class, EventPriority.HIGHEST)).isTrue();
    } finally {
      if (previous == null) {
        System.clearProperty("adapt.gate");
      } else {
        System.setProperty("adapt.gate", previous);
      }
    }
  }

  private void learn(Id adaptation, int level) {
    PlayerProfile profile = AdaptApi.players().require(player);
    assertThat(profile.learn(adaptation, level, LearnOptions.forced().quietly()).status())
        .isEqualTo(LearnResult.Status.LEARNED);
  }

  static final class LiftAddon implements AdaptAddon {
    @Override
    public String namespace() {
      return "lift";
    }

    @Override
    public void register(ContentRegistrar registrar) {
      registrar.skill(LIFT, LiftSkill::new);
    }
  }

  public static final class LiftSkill extends SimpleSkill<LiftSkill.Config> {
    public LiftSkill() {
      super(LIFT);
      registerConfiguration(Config.class);
      setColor(Rgb.of(0x3F8F5A));
      setIcon(Id.minecraft("feather"));
      registerAdaptation(BOOSTER, Booster::new);
      registerAdaptation(LIFTED, Lifted::new);
      registerAdaptation(VISITOR, Visitor::new);
    }

    public static final class Config extends SkillConfig {
    }
  }

  @SleepsUntilLearned
  public static final class Booster extends SimpleAdaptation<AdaptationConfig> {
    final List<String> calls = new ArrayList<>();

    @Handle
    @RunsWithoutLearnedAdaptation
    public void always(EntityTargetEvent event) {
      calls.add("marked");
    }

    @Handle(priority = EventPriority.HIGH)
    public void target(EntityTargetEvent event) {
      calls.add("target");
    }

    @Handle
    public void base(EntityDamageEvent event) {
      calls.add("base");
    }

    @Handle(priority = EventPriority.HIGHEST)
    public void highest(EntityDamageByEntityEvent event) {
      calls.add("highest");
    }

    public Booster() {
      super(BOOSTER);
      registerConfiguration(AdaptationConfig.class);
    }

    @Override
    public void addStats(int level, StatLines lines) {
    }
  }

  /** An addon's ability that says nothing about sleeping, so it must hear every hit from the start. */
  public static final class Visitor extends SimpleAdaptation<AdaptationConfig> {
    int hits;

    public Visitor() {
      super(VISITOR);
      registerConfiguration(AdaptationConfig.class);
    }

    @Handle
    public void hit(EntityDamageByEntityEvent event) {
      hits++;
    }

    @Override
    public void addStats(int level, StatLines lines) {
    }
  }

  /** Runs at twice the booster's level for a holder, the way Slipstream runs Featherfoot. */
  public static final class Lifted extends SimpleAdaptation<AdaptationConfig> {
    private final AtomicInteger moves = new AtomicInteger();

    int targets;

    @Handle
    public void target(EntityTargetEvent event) {
      targets++;
    }

    public Lifted() {
      super(LIFTED);
      registerConfiguration(AdaptationConfig.class);
    }

    @Override
    protected int effectiveLevel(PlayerRef player, int activeLevel) {
      for (Adaptation<?> sibling : getSkill().getAdaptations()) {
        if (sibling instanceof Booster booster) {
          return Math.max(activeLevel, booster.getActiveLevel(player) * 2);
        }
      }
      return activeLevel;
    }

    @Handle
    public void on(PlayerMoveEvent event) {
      if (getActiveLevel(event.player()) > 0) {
        moves.incrementAndGet();
      }
    }

    @Override
    public void addStats(int level, StatLines lines) {
    }
  }
}
