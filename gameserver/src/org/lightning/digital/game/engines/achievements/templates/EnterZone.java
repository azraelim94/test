package org.lightning.digital.game.engines.achievements.templates;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 *
 * @author Source
 */
public class EnterZone extends GeneralAchievementHandler {

	private final ZoneName zoneName;
	private final int amount;

	public EnterZone(int achievementId, int amount, ZoneName zoneName) {
		super(achievementId);
		this.amount = amount;
		this.zoneName = zoneName;
	}

	@Override
	public void register() {
		ae.registerOnEnterZone(zoneName, achievementId);
	}

	@Override
	public boolean onEnterZoneEvent(AchievementEnv env, ZoneName zone) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return false;
		}

		return defaultOnEnterZoneEvent(env, zone, zoneName, amount, true);
	}

}
