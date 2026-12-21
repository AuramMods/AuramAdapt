package art.arcane.adapt.engine.world;

import art.arcane.adapt.AdaptTestBase;
import art.arcane.adapt.api.content.Adaptation;
import art.arcane.adapt.api.content.Mastery;
import art.arcane.adapt.api.content.Skill;
import art.arcane.adapt.client.view.PlayerViews;
import art.arcane.adapt.engine.adaptation.AdaptationLearningTransaction;
import art.arcane.adapt.engine.adaptation.AdaptationLearningTransaction.Result;
import art.arcane.adapt.engine.masterwork.Masteries;
import art.arcane.adapt.engine.masterwork.SkillMasterworks;
import art.arcane.adapt.engine.player.Orphans;
import art.arcane.adapt.engine.player.ProgressEvents;
import art.arcane.adapt.engine.skill.SkillRegistry;
import art.arcane.adapt.platform.entity.PlayerRef;
import art.arcane.adapt.platform.value.Id;
import art.arcane.volmlib.util.collection.KList;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuramRedesignTest extends AdaptTestBase {
  private static final String CHEF = "auram:chef";
  private static final String PAN = "auram:chef/pan_hand";
  private static final String KNIFE = "auram:chef/knife_care";
  private static final String SENSE = "auram:thaumaturge/thaumic_sense";
  private static final String OLD = """
      {"masterXp":9001,"gameplay_skill_xp":{"earned":["meal"]},"masteries":{},"skillLines":{
        "auram:chef":{"line":"auram:chef","xp":1234,"knowledge":7,"adaptations":{
          "auram:chef/pan_hand":{"id":"auram:chef/pan_hand","level":3,"grantedLevels":[2],"knowledge":5},
          "auram:chef/knife_care":{"id":"auram:chef/knife_care","level":1,"knowledge":2,"storage":{"muted":true}},
          "auram:chef/kitchen_garden":{"id":"auram:chef/kitchen_garden","level":2,"grantedLevels":[1,2]},
          "auram:chef/stockpot_rhythm":{"id":"auram:chef/stockpot_rhythm","level":1,"storage":{"regionGranted":true}}
        }},
        "auram:thaumaturge":{"line":"auram:thaumaturge","adaptations":{
          "auram:thaumaturge/thaumic_sense":{"id":"auram:thaumaturge/thaumic_sense","level":2,"knowledge":6}
        }},
        "adapt:axe":{"line":"adapt:axe","adaptations":{"adapt:axe/chop":{"id":"adapt:axe/chop","level":1,"knowledge":3}}}
      }}
      """;
  private final PlayerRef player = mock(PlayerRef.class);
  private final AdaptPlayer owner = mock(AdaptPlayer.class);
  private final Skill<?> chef = mock(Skill.class);
  private final SkillRegistry registry = mock(SkillRegistry.class);
  private PlayerData data;
  private Adaptation<?> pan;
  private Adaptation<?> knife;

  @BeforeEach
  void load() {
    AdaptServer server = mock(AdaptServer.class);
    doReturn(server).when(core).getAdaptServer();
    when(server.getSkillRegistry()).thenReturn(registry);
    when(server.getPlayer(player)).thenReturn(owner);
    when(owner.isRuntimeReady()).thenReturn(true);
    when(owner.getData()).thenAnswer(call -> data);
    when(owner.getSkillLine(CHEF)).thenAnswer(call -> line());
    when(player.isOnline()).thenReturn(true);
    when(player.uuid()).thenReturn(UUID.randomUUID());
    when(chef.getId()).thenReturn(Id.parse(CHEF));
    when(chef.isEnabled()).thenReturn(true);
    when(chef.hasUsePermission(player)).thenReturn(true);
    pan = power(PAN);
    knife = power(KNIFE);
    doReturn(pan).when(registry).getAdaptation(Id.parse(PAN));
    doReturn(knife).when(registry).getAdaptation(Id.parse(KNIFE));
    doReturn(new KList<>(List.of(pan, knife))).when(chef).getAdaptations();
    doReturn(chef).when(registry).getSkill(CHEF);
    doReturn(chef).when(registry).getSkill(Id.parse(CHEF));
    when(registry.getSkills()).thenReturn(List.of(chef));
    data = PlayerData.fromJson(OLD);
  }

  @Test
  void approvedSlotsAreStableAndNoOthersAreOffered() throws Exception {
    byte[] manifest;
    try (var stream = AuramRedesign.class.getResourceAsStream("/auram/redesign-v1.tsv")) {
      manifest = stream.readAllBytes();
    }
    assertThat(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(manifest)))
        .isEqualTo("01065f349ea1699d6ca93144c3e73d65d9d1f16b217dd41190d9c310c73cf4ec");
    List<String> rows = new String(manifest, StandardCharsets.UTF_8).lines().toList();
    assertThat(rows).hasSize(294);
    PlayerData all = new PlayerData();
    for (String row : rows) {
      String[] fields = row.split("\t");
      String id = fields[0];
      assertThat(AuramRedesign.oldName(id)).isEqualTo(fields[1]);
      String skill = id.substring(0, id.indexOf('/'));
      PlayerSkillLine line = all.getSkillLines().computeIfAbsent(skill, key -> new PlayerSkillLine());
      line.setLine(skill);
      PlayerAdaptation held = new PlayerAdaptation();
      held.setId(id);
      held.setLevel(2);
      held.setKnowledge(6);
      line.getAdaptations().put(id, held);
    }
    JsonObject legacy = JsonParser.parseString(all.toJson(true)).getAsJsonObject();
    legacy.remove("auramLegacyProfile");
    data = PlayerData.fromJson(legacy.toString());
    reload();
    assertThat(data.getSkillLines()).hasSize(55);
    data.getSkillLines().values().forEach(line -> line.getAdaptations().forEach((id, held) -> {
      assertThat(held.awaitingReview()).as(id).isTrue();
      assertThat(held.redesignRefund()).isEqualTo(6);
      assertThat(data.hasLegacyUnlock(id)).isTrue();
    }));
    assertThat(AuramRedesign.oldName(SENSE)).isNull();
    assertThat(AuramRedesign.oldName("auram:chef/future")).isNull();
  }

  @Test
  void partialReviewSurvivesDiskAndNeitherChoiceCanBeReplayed() throws Exception {
    assertThat(line().awaitingReview("auram:chef/kitchen_garden")).isFalse();
    assertThat(line().getAdaptation("auram:chef/stockpot_rhythm")).isNull();
    assertThat(data.getUsedPower()).isEqualTo(2);
    assertThat(AdaptationLearningTransaction.unlearn(pan, player, 0, true)).isEqualTo(Result.NO_CHANGE);
    assertThat(AdaptationLearningTransaction.learn(knife, player, 3, true)).isEqualTo(Result.NO_CHANGE);
    long before = PlayerViews.fingerprint(data);
    assertThat(choose(knife, false)).isEqualTo(Result.LEARNED);
    assertThat(PlayerViews.fingerprint(data)).isNotEqualTo(before);
    reload();
    assertThat(line().getKnowledge()).isEqualTo(7);
    assertThat(line().getAdaptationLevel(KNIFE)).isOne();
    assertThat(line().getAdaptation(KNIFE).getStorage()).containsEntry("muted", true);
    assertThat(choose(knife, true)).isEqualTo(Result.NO_CHANGE);
    assertThat(line().awaitingReview(PAN)).isTrue();
    assertThat(choose(pan, true)).isEqualTo(Result.UNLEARNED);
    assertThat(choose(pan, true)).isEqualTo(Result.NO_CHANGE);
    reload();
    reload();
    assertThat(choose(pan, false)).isEqualTo(Result.NO_CHANGE);
    assertThat(choose(pan, true)).isEqualTo(Result.NO_CHANGE);
    assertThat(line().getKnowledge()).isEqualTo(12);
    assertThat(line().getAdaptation(PAN)).isNull();
    assertThat(data.hasLegacyUnlock(PAN)).isTrue();
    assertThat(data.getUsedPower()).isOne();
    assertThat(line().getXp()).isEqualTo(1234);
    assertThat(data.getMasterXp()).isEqualTo(9001);
    assertThat(data.toJson(true)).contains("\"gameplay_skill_xp\":{\"earned\":[\"meal\"]}");
    assertThat(data.getSkillLines().get("auram:thaumaturge").getAdaptation(SENSE).getRedesign()).isNull();
    assertThat(data.getSkillLines().get("adapt:axe").getAdaptation("adapt:axe/chop").getRedesign()).isNull();
    verify(owner, times(2)).saveNow();
  }

  @Test
  void importingOldProofsIsOneShotEvenForNegativeOrUnpurchasedProofs() throws Exception {
    assertThat(data.importLegacyUnlock(PAN, false)).isFalse();
    assertThat(data.importLegacyUnlock(SENSE, true)).isFalse();
    assertThat(data.importLegacyUnlock("auram:chef/kitchen_garden", false)).isTrue();
    assertThat(data.importLegacyUnlock("auram:chef/sustaining_table", true)).isTrue();
    reload();
    assertThat(data.importLegacyUnlock("auram:chef/kitchen_garden", true)).isFalse();
    assertThat(data.hasLegacyUnlock("auram:chef/kitchen_garden")).isFalse();
    assertThat(data.hasLegacyUnlock("auram:chef/sustaining_table")).isTrue();
    assertThat(data.hasLegacyUnlock(PAN)).isTrue();
    data = new PlayerData();
    data.getSkillLines().put(CHEF, PlayerData.fromJson(OLD).getSkillLines().get(CHEF));
    line().getAdaptations().clear();
    line().setAdaptation(pan, 3);
    reload();
    assertThat(data.importLegacyUnlock(PAN, true)).isFalse();
    assertThat(choose(pan, true)).isEqualTo(Result.NO_CHANGE);
  }

  @Test
  void canonicalKeysRecoverMissingFieldsButCannotAuthorizeConflictingReceipts() throws Exception {
    data = PlayerData.fromJson(OLD.replace("\"line\":\"auram:chef\",", "")
        .replace("\"id\":\"" + PAN + "\",", "")
        .replace("\"id\":\"" + KNIFE + "\"", "\"id\":\"" + PAN + "\""));
    reload();
    assertThat(choose(pan, true)).isEqualTo(Result.UNLEARNED);
    assertThat(line().getKnowledge()).isEqualTo(12);
    assertThat(line().awaitingReview(KNIFE)).isTrue();
    assertThat(data.hasLegacyUnlock(KNIFE)).isFalse();
    assertThat(PlayerViews.review(data, knife, line().getAdaptation(KNIFE)).knowledge()).isNegative();
    assertThat(choose(knife, true)).isEqualTo(Result.NO_CHANGE);
    assertThat(line().getKnowledge()).isEqualTo(12);
  }

  @Test
  void missingProvidersCannotConsumeAPendingPurchase() throws Exception {
    doReturn(null).when(registry).getAdaptation(Id.parse(PAN));
    doReturn(new KList<>(List.of(knife))).when(chef).getAdaptations();
    assertThat(choose(pan, false)).isEqualTo(Result.NO_CHANGE);
    Orphans.purge(data, registry, "auram", "Keeper");
    reload();
    assertThat(line().awaitingReview(PAN)).isTrue();
    doReturn(chef).when(registry).getAnySkill(Id.parse(CHEF));
    Orphans.refund(data, registry, "auram");
    Orphans.purge(data, registry, "auram", "Keeper");
    reload();
    assertThat(line().awaitingReview(PAN)).isTrue();
    assertThat(line().getKnowledge()).isEqualTo(7);
    doReturn(pan).when(registry).getAdaptation(Id.parse(PAN));
    doReturn(new KList<>(List.of(pan, knife))).when(chef).getAdaptations();
    assertThat(choose(pan, true)).isEqualTo(Result.UNLEARNED);
    assertThat(line().getKnowledge()).isEqualTo(12);
  }

  @Test
  void replacingProviderDuringUnlearnLeavesChoiceOpen() {
    try (var events = mockStatic(ProgressEvents.class)) {
      events.when(() -> ProgressEvents.unlearn(player, pan.getId(), CHEF, 3, 0, 5, false)).thenAnswer(call -> {
        doReturn(power(PAN)).when(registry).getAdaptation(Id.parse(PAN));
        return true;
      });
      assertThat(choose(pan, true)).isEqualTo(Result.NO_CHANGE);
    }
    assertThat(line().awaitingReview(PAN)).isTrue();
    assertThat(line().getKnowledge()).isEqualTo(7);
  }

  @Test
  void pendingSlotsReservePowerButDoNotDisplaceActivePowers() {
    data.setRegionPowerBonus(1 - data.getMaxPower());
    assertThat(choose(knife, false)).isEqualTo(Result.LEARNED);
    data.pruneAdaptationsForPowerBudget();
    assertThat(data.getUsedPower()).isEqualTo(2);
    assertThat(line().getAdaptationLevel(KNIFE)).isOne();
    assertThat(choose(pan, false)).isEqualTo(Result.NO_CHANGE);
    assertThat(line().awaitingReview(PAN)).isTrue();
    assertThat(choose(pan, true)).isEqualTo(Result.UNLEARNED);
    assertThat(data.getAvailablePower()).isZero();
    assertThat(line().getKnowledge()).isEqualTo(12);
  }

  @Test
  void onlyPaidVaultReceiptsMoveToTheDurableQueueOnce() throws Exception {
    String receipt = "vault-learning-refund-" + PAN + "-level-";
    String pending = "vault-learning-pending-refund";
    line().getStorage().put(pending, 1.5);
    line().getStorage().put(receipt + 1, 2.5);
    line().getStorage().put(receipt + 2, 90.0);
    line().getStorage().put(receipt + 3, 4.0);
    assertThat(choose(pan, true)).isEqualTo(Result.UNLEARNED);
    reload();
    assertThat(choose(pan, true)).isEqualTo(Result.NO_CHANGE);
    assertThat(line().getStorage()).containsEntry(pending, 8.0)
        .doesNotContainKeys(receipt + 1, receipt + 2, receipt + 3);
  }

  @Test
  void masteryKeepsItsSingleSlotUntilLastMemberIsRefunded() throws Exception {
    Mastery bundle = mock(Mastery.class);
    when(bundle.id()).thenReturn(Id.parse("auram:chef/cooking"));
    when(bundle.members()).thenReturn(List.of(Id.parse(PAN), Id.parse(KNIFE)));
    when(chef.getMasteries()).thenReturn(List.of(bundle));
    data.addMasterwork(chef.getId());
    data.addMastery(bundle.id(), 20);
    data.setRegionPowerBonus(-100);
    data.pruneAdaptationsForPowerBudget();
    assertThat(data.getUsedPower()).isOne();
    assertThat(SkillMasterworks.effectLevel(data, pan, 1)).isOne();
    assertThat(SkillMasterworks.effectLevel(data, pan, 2)).isEqualTo(2);
    assertThat(SkillMasterworks.effectLevel(data, pan, 3)).isEqualTo(3);
    assertThat(Masteries.powerCost(data, pan, 0, 3)).isZero();
    assertThat(choose(pan, true)).isEqualTo(Result.UNLEARNED);
    reload();
    assertThat(data.getUsedPower()).isOne();
    assertThat(Masteries.powerCost(data, knife, 0, 1)).isEqualTo(-1);
    assertThat(choose(knife, true)).isEqualTo(Result.UNLEARNED);
    reload();
    assertThat(data.getUsedPower()).isZero();
    assertThat(line().getKnowledge()).isEqualTo(14);
    assertThat(data.hasMastery(bundle.id())).isTrue();
  }

  @Test
  void droppingTheLastPaidRankDoesNotLeaveMoneyOnAGrant() throws Exception {
    data = PlayerData.fromJson(OLD.replace("\"grantedLevels\":[2]", "\"grantedLevels\":[1,2]"));
    assertThat(choose(pan, false)).isEqualTo(Result.LEARNED);
    assertThat(AdaptationLearningTransaction.unlearn(pan, player, 2, false)).isEqualTo(Result.UNLEARNED);
    assertThat(line().getKnowledge()).isEqualTo(12);
    reload();
    assertThat(line().getAdaptation(PAN).getKnowledge()).isZero();
    assertThat(AdaptationLearningTransaction.unlearn(pan, player, 0, false)).isEqualTo(Result.UNLEARNED);
    assertThat(line().getKnowledge()).isEqualTo(12);
  }

  @Test
  void keptPurchaseDoesNotRepriceOnUpgradeOrResell() throws Exception {
    assertThat(choose(knife, false)).isEqualTo(Result.LEARNED);
    assertThat(AdaptationLearningTransaction.learn(knife, player, 2, false)).isEqualTo(Result.LEARNED);
    assertThat(line().getKnowledge()).isEqualTo(4);
    assertThat(AdaptationLearningTransaction.learn(knife, player, 3, true)).isEqualTo(Result.LEARNED);
    reload();
    assertThat(line().getAdaptation(KNIFE).getKnowledge()).isEqualTo(5);
    assertThat(AdaptationLearningTransaction.unlearn(knife, player, 0, false)).isEqualTo(Result.UNLEARNED);
    assertThat(line().getKnowledge()).isEqualTo(9);
    assertThat(AdaptationLearningTransaction.learn(knife, player, 1, false)).isEqualTo(Result.LEARNED);
    reload();
    assertThat(choose(knife, true)).isEqualTo(Result.NO_CHANGE);
    assertThat(line().getKnowledge()).isEqualTo(6);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "\"knowledge\":-2,", "\"knowledge\":999999999999,", "\"grantedLevels\":[3],\"knowledge\":2,"})
  void unknownPriceNeverPaysTheCurrentListPrice(String price) throws Exception {
    data = PlayerData.fromJson(OLD.replace("\"knowledge\":2,", price));
    reload();
    assertThat(choose(knife, true)).isEqualTo(Result.NO_CHANGE);
    assertThat(line().getAdaptationLevel(KNIFE)).isOne();
    assertThat(choose(knife, false)).isEqualTo(Result.LEARNED);
    reload();
    assertThat(AdaptationLearningTransaction.unlearn(knife, player, 0, false)).isEqualTo(Result.UNLEARNED);
    assertThat(line().getKnowledge()).isEqualTo(7);
  }

  @Test
  void permissionOverflowAndCancelledReentrantEventsDoNotConsumeTheChoice() {
    when(pan.hasUsePermission(player)).thenReturn(false);
    assertThat(choose(pan, true)).isEqualTo(Result.NO_CHANGE);
    when(pan.hasUsePermission(player)).thenReturn(true);
    line().setKnowledge(Long.MAX_VALUE);
    assertThat(choose(pan, true)).isEqualTo(Result.NO_CHANGE);
    line().setKnowledge(7);
    try (var events = mockStatic(ProgressEvents.class)) {
      events.when(() -> ProgressEvents.unlearn(player, pan.getId(), CHEF, 3, 0, 5, false)).thenAnswer(call -> {
        assertThat(choose(pan, false)).isEqualTo(Result.NO_CHANGE);
        return false;
      });
      assertThat(choose(pan, true)).isEqualTo(Result.NO_CHANGE);
      events.verify(() -> ProgressEvents.unlearn(player, pan.getId(), CHEF, 3, 0, 5, false));
    }
    assertThat(line().getKnowledge()).isEqualTo(7);
    assertThat(choose(pan, true)).isEqualTo(Result.UNLEARNED);
    assertThat(line().getKnowledge()).isEqualTo(12);
  }

  private Adaptation<?> power(String id) {
    Adaptation<?> power = mock(Adaptation.class);
    when(power.getId()).thenReturn(Id.parse(id));
    doReturn(chef).when(power).getSkill();
    when(power.getSkillId()).thenReturn(Id.parse(CHEF));
    when(power.isEnabled()).thenReturn(true);
    when(power.hasUsePermission(player)).thenReturn(true);
    when(power.getMaxLevel()).thenReturn(3);
    when(power.scalesPastMaxLevel()).thenReturn(true);
    when(power.getCostFor(anyInt())).thenAnswer(call -> (int) call.getArgument(0) == 3 ? 4 : 3);
    when(power.getCostFor(anyInt(), anyInt())).thenCallRealMethod();
    when(power.getPowerCostFor(anyInt(), anyInt())).thenCallRealMethod();
    return power;
  }

  private PlayerSkillLine line() {
    return data.getSkillLines().get(CHEF);
  }

  private Result choose(Adaptation<?> adaptation, boolean refund) {
    return AdaptationLearningTransaction.resolveRedesign(adaptation, player, refund).result();
  }

  private void reload() throws IOException {
    Path file = dataFolder.toPath().resolve("player.json");
    PlayerDataPersistenceQueue.writeSnapshot(file.toFile(), data.toJson(true));
    data = PlayerData.fromJson(Files.readString(file));
  }
}
