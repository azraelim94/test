package org.lightning.digital.game.engines.achievements.templates;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 *
 * @author ViAl
 */
public class CustomAchievementHandler extends GeneralAchievementHandler {

	private final int triggerCount;

	public CustomAchievementHandler(int achievementId, int triggerCount) {
		super(achievementId);
		this.triggerCount = triggerCount;
	}

	@Override
	public void register() {
		ae.registerCustomAchievNotify(achievementId);
	}

	@Override
	public boolean onKillEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return false;
		}

		return defaultOnKillEvent(env, 0, triggerCount, true);
	}

}
