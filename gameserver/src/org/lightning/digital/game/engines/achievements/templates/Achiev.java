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
 *
 * @author Source
 */
public class Achiev extends GeneralAchievementHandler {

	private final Set<Integer> achievements = new HashSet<Integer>();

	public Achiev(int achievementId, List<Integer> achiev) {
		super(achievementId);
		achievements.addAll(achiev);
	}

	@Override
	public void register() {
		Iterator<Integer> iterator = achievements.iterator();
		while (iterator.hasNext()) {
			int achievId = iterator.next();
			ae.registerOnAchievStart(achievementId, achievId);
		}
	}

	@Override
	public boolean onAchievStartEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as != null && as.getStatus() == AchievementStatus.START) {
			for (int achievId : achievements) {
				if (!player.getAchievementsStateList().getAchievementState(achievId).getStatus().equals(AchievementStatus.COMPLETE)) {
					return false;
				}
			}
			as.setStatus(AchievementStatus.REWARD);
			return true;
		}

		return false;
	}

}
