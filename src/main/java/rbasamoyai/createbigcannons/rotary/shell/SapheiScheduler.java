package rbasamoyai.createbigcannons.rotary.shell;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Tiny "run this in N ticks" helper for the SAPHEI blast (second heat hit, fire wave steps). Server side only. */
public final class SapheiScheduler {

	private record Task(ServerLevel level, long dueTick, Runnable action) {}

	private static final List<Task> TASKS = new ArrayList<>();

	private SapheiScheduler() {
	}

	public static void later(ServerLevel level, int ticks, Runnable action) {
		TASKS.add(new Task(level, level.getGameTime() + ticks, action));
	}

	public static void onLevelTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel level) || TASKS.isEmpty()) return;
		long now = level.getGameTime();
		List<Runnable> due = null;
		for (Iterator<Task> it = TASKS.iterator(); it.hasNext();) {
			Task t = it.next();
			if (t.level != level) continue;
			if (!level.getServer().isRunning() || now >= t.dueTick) {
				it.remove();
				if (due == null) due = new ArrayList<>();
				due.add(t.action);
			}
		}
		if (due != null) for (Runnable r : due) {
			try { r.run(); } catch (RuntimeException e) { rbasamoyai.createbigcannons.rotary.RotaryDebug.log("SAPHEI scheduled task failed: {}", e.toString()); }
		}
	}

	public static void clear() {
		TASKS.clear();
	}

}
