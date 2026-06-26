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
public class LegionMemberAddHandler extends GeneralAchievementHandler {

	private final int membersCount;

	public LegionMemberAddHandler(int achievementId, int membersCount) {
		super(achievementId);
		this.membersCount = membersCount;
	}

	@Override
	public void register() {
		ae.registerOnLegionMemberAdd(membersCount, achievementId);
	}

	@Override
	public boolean onKillInWorldEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return false;
		}

		return defaultOnKillEvent(env, 0, 1, true);
	}

}
