package org.lightning.digital.game.engines.achievements.templates;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 *
 * @author Source
 */
public class PvpZoneKill extends GeneralAchievementHandler {

	private final String zone;
	private final int killAmount;

	public PvpZoneKill(int achievementId, String zone, int killAmount) {
		super(achievementId);
		this.zone = zone;
		this.killAmount = killAmount;
	}

	@Override
	public void register() {
		ae.registerOnKillInZone(zone, achievementId);
	}

	@Override
	public boolean onKillInZoneEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return false;
		}

		return defaultOnKillInZoneEvent(env, 0, killAmount, true);
	}

}
