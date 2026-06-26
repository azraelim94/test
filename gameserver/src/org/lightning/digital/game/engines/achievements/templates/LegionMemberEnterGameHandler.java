package org.lightning.digital.game.engines.achievements.templates;

import java.util.List;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 *
 * @author ViAl
 */
public class LegionMemberEnterGameHandler extends GeneralAchievementHandler {

	private final int membersCount;

	public LegionMemberEnterGameHandler(int achievementId, int membersCount) {
		super(achievementId);
		this.membersCount = membersCount;
	}

	@Override
	public void register() {
		ae.registerOnLegionMemberEnterGame(membersCount, achievementId);
	}

	@Override
	public boolean onCustomEvent(AchievementEnv env, Object... params) {
		@SuppressWarnings("unchecked")
		List<Player> legioneers = (List<Player>) params[0];
		for(Player player : legioneers) {
			env = new AchievementEnv(null, player, achievementId);
			AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
			if (as == null || as.getStatus() != AchievementStatus.START) {
				continue;
			}
			defaultOnKillEvent(env, 0, 1, true);
		}
		return true;
	}

}
