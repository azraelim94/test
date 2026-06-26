package org.lightning.digital.game.engines.achievements.templates;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.handler.models.AchievementMonster;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
public class KillSpawned extends GeneralAchievementHandler {

	private final FastMap<List<Integer>, AchievementMonster> spawnedMonsters;
	private final List<Integer> spawnerObjects;

	public KillSpawned(int achievementId, FastMap<List<Integer>, AchievementMonster> spawnedMonsters) {
		super(achievementId);
		this.spawnedMonsters = spawnedMonsters;
		this.spawnerObjects = new ArrayList<>();
		for (AchievementMonster m : spawnedMonsters.values()) {
			spawnerObjects.add(m.getSpawnerObject());
		}
	}

	@Override
	public void register() {
		for (List<Integer> spawnedMonsterIds : spawnedMonsters.keySet()) {
			Iterator<Integer> iterator = spawnedMonsterIds.iterator();
			while (iterator.hasNext()) {
				int spawnedMonsterId = iterator.next();
				ae.registerAchievementNpc(spawnedMonsterId).addOnKillEvent(achievementId);
			}
		}
		for (int i = 0; i < spawnerObjects.size(); i++) {
			ae.registerAchievementNpc(spawnerObjects.get(i)).addOnTalkEvent(achievementId);
		}
	}

	@Override
	public boolean onKillEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as != null && as.getStatus() == AchievementStatus.START) {
			for (AchievementMonster m : spawnedMonsters.values()) {
				if (m.getNpcIds().contains(env.getTargetId())) {
					if (as.getAchievementVarById(m.getVar()) < m.getEndVar()) {
						as.setAchievementVarById(m.getVar(), as.getAchievementVarById(m.getVar()) + 1);
						for (AchievementMonster mi : spawnedMonsters.values()) {
							if (as.getAchievementVarById(mi.getVar()) < mi.getEndVar()) {
								updateAchievementStatus(env);
								return true;
							}
						}
						as.setStatus(AchievementStatus.REWARD);
						updateAchievementStatus(env);
						return true;
					}
				}
			}
		}
		return false;
	}

}
