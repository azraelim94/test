package org.lightning.digital.game.engines.achievements.templates;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.handler.HandlerResult;
import org.lightning.digital.game.engines.achievements.handler.models.AchievementVarData;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
public class Use extends GeneralAchievementHandler {

	private final FastMap<Integer, AchievementVarData> items, skills;
	private final boolean isAll;

	public Use(int achievementId, FastMap<Integer, AchievementVarData> items, FastMap<Integer, AchievementVarData> skills, boolean isAll) {
		super(achievementId);
		this.items = items;
		this.skills = skills;
		this.isAll = isAll;
	}

	@Override
	public void register() {
		for (AchievementVarData item : items.values()) {
			ae.registerAchievementItem(item.getId(), achievementId);
		}
		for (AchievementVarData skill : skills.values()) {
			ae.registerAchievementSkill(skill.getId(), achievementId);
		}
	}

	@Override
	public HandlerResult onUseItemEvent(AchievementEnv env, int itemId) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return HandlerResult.FAILED;
		}

		return defaultOnUseEvent(env, itemId, items, isAll);
	}

	@Override
	public HandlerResult onUseSkillEvent(AchievementEnv env, int skillId) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return HandlerResult.FAILED;
		}

		return defaultOnUseEvent(env, skillId, skills, isAll);
	}

}
