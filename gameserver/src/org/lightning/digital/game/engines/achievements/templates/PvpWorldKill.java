package org.lightning.digital.game.engines.achievements.templates;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * Standard xml-based handling for the DAILY achievements with onKillInZone events
 *
 * @author Source
 */
public class PvpWorldKill extends GeneralAchievementHandler {

	private final Set<Integer> worldIds = new HashSet<Integer>();
	private final int killAmount;

	public PvpWorldKill(int achievementId, List<Integer> worldIds, int killAmount) {
		super(achievementId);
		
		this.worldIds.addAll(worldIds);
		this.worldIds.remove(0);
		this.killAmount = killAmount;
	}

	@Override
	public void register() {
		Iterator<Integer> iterator = worldIds.iterator();
		while (iterator.hasNext()) {
			int worldId = iterator.next();
			ae.registerOnKillInWorld(worldId, achievementId);
		}
	}

	@Override
	public boolean onKillInWorldEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return false;
		}

		return defaultOnKillEvent(env, 0, killAmount, true);
	}

}
