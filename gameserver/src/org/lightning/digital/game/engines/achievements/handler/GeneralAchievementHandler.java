package org.lightning.digital.game.engines.achievements.handler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.handler.models.AchievementItem;
import org.lightning.digital.game.engines.achievements.handler.models.AchievementVarData;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.engines.achievements.services.AchievementService;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.world.WorldPosition;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
public abstract class GeneralAchievementHandler extends AchievementHandler {

	protected final int achievementId;
	protected AchievementEngine ae;

	/**
	 * Create a new AchievementHandler object
	 *
	 * @param achievementId
	 */
	protected GeneralAchievementHandler(int achievementId) {
		this.achievementId = achievementId;
		this.ae = AchievementEngine.getInstance();
	}

	public synchronized void updateAchievementStatus(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as.getStatus() == AchievementStatus.REWARD) {
			WorldPosition p = player.getPosition();
			final List<VisibleObject> objects = new ArrayList<VisibleObject>();
			for (int i = 0; i < 5; i++) {
				VisibleObject salute = AchievementService.getInstance().spawnAchievementNpc(
						p.getMapId(), p.getInstanceId(), player.getRace().equals(Race.ELYOS) ? 730678 : 730680,
						p.getX(), p.getY(), p.getZ(), p.getHeading());
				objects.add(salute);
			}
			ThreadPoolManager.getInstance().schedule(() -> {
				for(VisibleObject obj : objects)
					obj.getController().onDelete();
			}, 30 * 1000);
			AchievementService.getInstance().sendMessage(env);
			AchievementService.getInstance().sendFinishedAchievement(env);
		}
	}

	/**
	 * Change the achievement step to the next step or set achievement status to reward
	 *
	 * @param env
	 * @param varNum
	 * @param curStep
	 * @param nextStep
	 * @param reward
	 */
	public void changeStep(AchievementEnv env, int varNum, int curStep, int nextStep, boolean reward) {
		AchievementState as = env.getPlayer().getAchievementsStateList().getAchievementState(achievementId);
		if (as != null && as.getAchievementVarById(varNum) == curStep) {
			if (reward) { // ignore nextStep
				as.setStatus(AchievementStatus.REWARD);
			}
			else { // achievement can be rolled back if nextStep < step
				if (nextStep != curStep) {
					as.setAchievementVarById(varNum, nextStep);
				}
			}
			if (reward || nextStep != curStep) {
				updateAchievementStatus(env);
			}
		}
	}

	public boolean increaseStep(AchievementEnv env, int varNum, int startVar, int endVar, int step, boolean reward) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as != null && as.getStatus() == AchievementStatus.START) {
			int var = as.getAchievementVarById(0);
			if (var >= startVar && var < (endVar - step)) {
				as.setAchievementVarById(varNum, var + step);
				return true;
			}
			else if (var == (endVar - step)) {
				if (reward) {
					as.setStatus(AchievementStatus.REWARD);
				}
				else {
					as.setAchievementVarById(varNum, var + step);
				}
				updateAchievementStatus(env);
				return true;
			}
		}
		return false;
	}

	public boolean defaultOnKillEvent(AchievementEnv env, int startVar, int endVar, boolean reward) {
		if (env.getPlayer().isInAlliance2() || env.getPlayer().isInLeague()) {
			return false;
		}
		return increaseStep(env, 0, startVar, endVar, 1, reward);
	}

	public boolean defaultOnKillInZoneEvent(AchievementEnv env, int startVar, int endVar, boolean reward) {
		return defaultOnKillEvent(env, startVar, endVar, reward);
	}

	public HandlerResult defaultOnUseEvent(AchievementEnv env, int id, FastMap<Integer, AchievementVarData> vars, boolean isAll) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as != null && as.getStatus() == AchievementStatus.START) {
			AchievementVarData data = vars.get(id);
			int var = as.getAchievementVarById(data.getVarNum());
			if (var >= data.getStartVar() && var < (data.getEndVar() - 1)) {
				changeStep(env, data.getVarNum(), var, var + 1, false);
			}
			else {
				if (isAll) {
					for (int i = 0; i < vars.size(); i++) {
						int iVar = as.getAchievementVarById(i);
						if (iVar < data.getEndVar())
							return HandlerResult.FAILED;
					}
				}
				as.setStatus(AchievementStatus.REWARD);
				updateAchievementStatus(env);
			}
			return HandlerResult.SUCCESS;
		}
		return HandlerResult.FAILED;
	}

	// unused
	public boolean defaultOnGetItemEvent(AchievementEnv env, int varNum, int startVar, int endVar, int step, boolean reward) {
		return increaseStep(env, varNum, startVar, endVar, step, reward);
	}

	public boolean defaultOnEnterWorldEvent(AchievementEnv env, int currentWorldId, int achievementWorldId, int amount, boolean reward) {
		if (achievementWorldId == currentWorldId) {
			Player player = env.getPlayer();
			if (player == null)
				return false;
			AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
			if (as == null || as.getStatus() == AchievementStatus.NONE) {
				env.setAchievementId(achievementId);
				AchievementService.getInstance().startAchievement(env);
			}
			return increaseStep(env, 0, 0, amount, 1, reward);
		}
		return false;
	}

	public boolean defaultOnEnterZoneEvent(AchievementEnv env, ZoneName currentZoneName, ZoneName achievementZoneName, int amount, boolean reward) {
		if (achievementZoneName == currentZoneName) {
			Player player = env.getPlayer();
			if (player == null)
				return false;
			AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
			if (as == null || as.getStatus() == AchievementStatus.NONE) {
				env.setAchievementId(achievementId);
				AchievementService.getInstance().startAchievement(env);
			}
			return increaseStep(env, 0, 0, amount, 1, reward);
		}
		return false;
	}

	public int getAchievementId() {
		return achievementId;
	}

	@Override
	public abstract void register();

	public Collection<AchievementItem> getItems() {
		return new ArrayList<AchievementItem>();
	}

}
