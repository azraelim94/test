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
 * @author ViAl
 */
public class PvpEventKillHandler extends GeneralAchievementHandler {

	private final Set<Integer> eventIds = new HashSet<Integer>();
	private final int killsCount;

	public PvpEventKillHandler(int achievementId, List<Integer> eventIds, int killAmount) {
		super(achievementId);
		
		this.eventIds.addAll(eventIds);
		this.eventIds.remove(0);
		this.killsCount = killAmount;
	}

	@Override
	public void register() {
		Iterator<Integer> iterator = eventIds.iterator();
		while (iterator.hasNext()) {
			int eventId = iterator.next();
			ae.registerOnKillInEvent(eventId, achievementId);
		}
	}

	@Override
	public boolean onKillInWorldEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return false;
		}

		return defaultOnKillEvent(env, 0, killsCount, true);
	}

}
