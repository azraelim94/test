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
public class EnterWorld extends GeneralAchievementHandler {

	private final int amount, worldId;

	public EnterWorld(int achievementId, int amount, int worldId) {
		super(achievementId);
		this.amount = amount;
		this.worldId = worldId;
	}

	@Override
	public void register() {
		ae.registerOnEnterWorld(worldId, achievementId);
	}

	@Override
	public boolean onEnterWorldEvent(AchievementEnv env, int worldId) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return false;
		}

		return defaultOnEnterWorldEvent(env, worldId, this.worldId, amount, true);
	}

}
