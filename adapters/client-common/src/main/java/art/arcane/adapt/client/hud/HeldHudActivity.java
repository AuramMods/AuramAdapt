package art.arcane.adapt.client.hud;

import art.arcane.adapt.client.protocol.ServerFrame;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;

final class HeldHudActivity {
    private static final int MAX_SKILLS = 128;
    private static final long ROW_INTERVAL_MILLIS = 750L;
    private final Map<String, Row> rows = new LinkedHashMap<>();
    private final ArrayDeque<ServerFrame.Toast> toasts = new ArrayDeque<>();
    private long nextRowAt = Long.MIN_VALUE;

    private Row row(String skill) {
        if (!rows.containsKey(skill) && rows.size() >= MAX_SKILLS) rows.remove(rows.keySet().iterator().next());
        return rows.computeIfAbsent(skill, ignored -> new Row());
    }

    void xp(ServerFrame.XpEarned frame, long levelUpAt) {
        Row row = row(frame.skillId());
        row.xp += frame.amount();
        row.levelUpAt = Math.max(levelUpAt, row.levelUpAt);
    }

    void knowledge(String skill, long amount, int level, double progress) {
        Row row = row(skill);
        row.knowledge += Math.min(amount, Long.MAX_VALUE - row.knowledge);
        row.level = level;
        row.progress = progress;
    }

    void toast(ServerFrame.Toast frame) {
        if (toasts.size() >= HudToastQueue.MAX_QUEUED) toasts.removeFirst();
        toasts.addLast(frame);
    }

    boolean pending() {
        return !rows.isEmpty() || !toasts.isEmpty();
    }

    void replay(HudModel model, long now) {
        if (model.toasts().queuedCount() == 0 && !toasts.isEmpty()) model.showToast(toasts.removeFirst(), now);
        if (rows.isEmpty() || now < nextRowAt) return;
        var entries = rows.entrySet().iterator();
        var entry = entries.next();
        String skill = entry.getKey();
        Row row = entry.getValue();
        entries.remove();
        HudSkillState state = model.skillState(skill);
        if (row.xp != 0.0 && state != null) {
            model.showXp(skill, row.xp, state.level(), state.progress(), row.levelUpAt != Long.MIN_VALUE, now);
        }
        if (row.knowledge > 0L) model.showKnowledge(skill, row.knowledge, row.level, row.progress, now);
        nextRowAt = rows.isEmpty() ? Long.MIN_VALUE : now + ROW_INTERVAL_MILLIS;
    }

    void clear() {
        rows.clear();
        toasts.clear();
        nextRowAt = Long.MIN_VALUE;
    }

    private static final class Row {
        double xp;
        long levelUpAt = Long.MIN_VALUE;
        long knowledge;
        int level;
        double progress;
    }
}
