package org.lightning.digital.game.engines.achievements.templates;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.handler.models.AchievementMonster;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.engines.achievements.services.AchievementService;
import org.lightning.digital.game.model.gameobjects.player.Player;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
public class Hunt extends GeneralAchievementHandler {

	private final FastMap<AchievementMonster, Set<Integer>> monsters;
	private final Set<Integer> aggroNpcs = new HashSet<Integer>();
	private final int startDistanceNpc;
	private final boolean isAll;

	public Hunt(int achievementId, FastMap<AchievementMonster, Set<Integer>> monsters, List<Integer> aggroNpcs, int startDistanceNpc, boolean isAll) {
		super(achievementId);
		this.monsters = monsters;
		if (aggroNpcs != null) {
			this.aggroNpcs.addAll(aggroNpcs);
			this.aggroNpcs.remove(0);
		}
		this.startDistanceNpc = startDistanceNpc;
		this.isAll = isAll;
	}

	@Override
	public void register() {
		for (Set<Integer> monsterIds : monsters.values()) {
			for (Integer monsterId : monsterIds)
				ae.registerAchievementNpc(monsterId).addOnKillEvent(achievementId);
		}

		for (Integer aggroNpc : aggroNpcs)
			ae.registerAchievementNpc(aggroNpc).addOnAddAggroListEvent(getAchievementId());

		if (startDistanceNpc != 0)
			ae.registerAchievementNpc(startDistanceNpc, 300).addOnAtDistanceEvent(achievementId);
	}

	@Override
	public boolean onKillEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as != null && as.getStatus() == AchievementStatus.START) {
			for (AchievementMonster m : monsters.keySet()) {
				if (m.getNpcIds().contains(env.getTargetId())) {
					int value = as.getAchievementVarById(m.getVar());
					if (value >= m.getStartVar() && value < (m.getEndVar() - 1)) {
						changeStep(env, m.getVar(), value, value + 1, false);
					}
					else {
						as.setAchievementVarById(m.getVar(), ++value);
						if (isAll) {
							for (int i = 0; i < monsters.size(); i++) {
								int iVar = as.getAchievementVarById(i);
								if (iVar < m.getEndVar())
									return false;
							}
						}
						as.setStatus(AchievementStatus.REWARD);
						updateAchievementStatus(env);
					}
				}
			}
		}
		return false;
	}

	@Override
	public boolean onAddAggroListEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() == AchievementStatus.NONE) {
			AchievementService.getInstance().startAchievement(env);
			return true;
		}
		return false;
	}

	@Override
	public boolean onAtDistanceEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() == AchievementStatus.NONE) {
			AchievementService.getInstance().startAchievement(env);
			return true;
		}
		return false;
	}

}
