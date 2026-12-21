package art.arcane.adapt.engine.world;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class AuramRedesign {
  private static final Map<String, String> OLD_NAMES = oldNames();
  private static final Set<String> PURCHASED_RANKS = OLD_NAMES.keySet().stream()
      .map(id -> id.substring(0, id.indexOf('/'))).collect(Collectors.toUnmodifiableSet());

  private AuramRedesign() {
  }

  private static Map<String, String> oldNames() {
    Map<String, String> names = new HashMap<>();
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(
        AuramRedesign.class.getResourceAsStream("/auram/redesign-v1.tsv")), StandardCharsets.UTF_8))) {
      for (String row; (row = reader.readLine()) != null; ) {
        String[] fields = row.split("\t", 2);
        if (names.put(fields[0], fields[1]) != null) {
          throw new IllegalStateException("Duplicate Auram redesign entry: " + fields[0]);
        }
      }
    } catch (IOException failure) {
      throw new ExceptionInInitializerError(failure);
    }
    return Map.copyOf(names);
  }

  public static String oldName(String id) {
    return OLD_NAMES.get(id);
  }

  public static boolean requiresPurchasedRanks(String skillId) {
    return PURCHASED_RANKS.contains(skillId);
  }

  static void identify(PlayerData data) {
    data.getSkillLines().forEach((key, line) -> {
      if (line == null || data.mutationOf(key) != null) {
        return;
      }
      line.getAdaptations().forEach((id, held) -> {
        if (oldName(id) == null || !id.startsWith(key + "/") || held == null || held.isRegionGranted()
            || held.getLevel() < 1 || held.getLevel() > 3 || held.getRedesign() != null) {
          return;
        }
        for (int rank = 1; rank <= held.getLevel(); rank++) {
          if (!held.isGrantedLevel(rank)) {
            if (line.getLine() == null || line.getLine().isEmpty()) {
              line.setLine(key);
            }
            if (held.getId() == null || held.getId().isEmpty()) {
              held.setId(id);
            }
            held.setRedesign(PlayerAdaptation.Redesign.REVIEW);
            if (key.equals(line.getLine()) && id.equals(held.getId()) && held.redesignRefund() > 0) {
              data.importLegacyUnlock(id, true);
            }
            break;
          }
        }
      });
    });
  }
}
