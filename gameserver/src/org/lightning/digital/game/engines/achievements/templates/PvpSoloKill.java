package org.lightning.digital.game.engines.achievements.templates;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;

/**
 *
 * @author ViAl
 */
public class PvpSoloKill extends GeneralAchievementHandler {

	private final int rank;
	private final PlayerClass targetClass;
	private final int killAmount;

	public PvpSoloKill(int achievementId, int rank, PlayerClass targetClass, int killAmount) {
		super(achievementId);
		this.rank = rank;
		this.targetClass = targetClass;
		this.killAmount = killAmount;
	}

	@Override
	public void register() {
		ae.registerOnKillRanked(AbyssRankEnum.getRankById(rank), achievementId);
	}

	@Override
	public boolean onKillEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return false;
		}

		PlayerClass victimClass = ((Player) env.getVisibleObject()).getPlayerClass();
		if (targetClass.equals(PlayerClass.ALL) || victimClass.equals(targetClass))
			if(!player.isInTeam())
				return defaultOnKillEvent(env, 0, killAmount, true);

		return false;
	}

}
