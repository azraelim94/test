package org.lightning.digital.game.handlers.achievements;

import org.lightning.digital.game.engines.achievements.handler.AchievemntID;
import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.models.AchievementActionType;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.siege.SiegeNpc;
import org.lightning.digital.game.services.SiegeService;

/**
 *
 * @author Source
 */
@AchievemntID(9001)
public class _9001Test extends GeneralAchievementHandler {

	private final static int achievementId = 9001;

	public _9001Test() {
		super(achievementId);
	}

	@Override
	public void register() {
		ae.registerActNpc(achievementId, 250131);
		ae.registerOnDieInZone("DIVINE_FORTRESS_400010000", achievementId);
		ae.registerOnKillInZone("DIVINE_FORTRESS_400010000", achievementId);
	}

	@Override
	public boolean onDieInZoneEvent(AchievementEnv env) {
		if (SiegeService.getInstance().isSiegeInProgress(1011)) {
			AchievementState as = env.getPlayer().getAchievementsStateList().getAchievementState(achievementId);
			if (as != null && as.getStatus() == AchievementStatus.START) {
				as.setAchievementVarById(0, 0);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean onKillInZoneEvent(AchievementEnv env) {
		if (SiegeService.getInstance().isSiegeInProgress(1011)) {
			return defaultOnKillInZoneEvent(env, 0, 10, true);
		}
		return false;
	}

	@Override
	public boolean onActNpc(AchievementEnv env, int npcId, AchievementActionType achievementEventType) {
		Player player = env.getPlayer();
		AchievementState as = env.getPlayer().getAchievementsStateList().getAchievementState(achievementId);
		if (as != null && as.getStatus() == AchievementStatus.START) {
			if (env.getVisibleObject() instanceof SiegeNpc) {
				SiegeNpc artifact = (SiegeNpc) env.getVisibleObject();
				if (artifact.getRace().equals(player.getRace())) {
					return increaseStep(env, 1, 0, 1, 1, true);
				}
			}
		}
		return false;
	}

}
