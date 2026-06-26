package org.lightning.digital.game.engines.achievements.templates;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.engines.achievements.services.AchievementService;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Source
 */
public class Quest extends GeneralAchievementHandler {

	private static final Logger log = LoggerFactory.getLogger(Quest.class);

	private final Set<Integer> quests = new HashSet<Integer>();

	public Quest(int achievementId, List<Integer> quests) {
		super(achievementId);
		this.quests.addAll(quests);
	}

	@Override
	public void register() {
		Iterator<Integer> iterator = quests.iterator();
		while (iterator.hasNext()) {
			int questId = iterator.next();
			ae.registerOnQuestComplete(achievementId, questId);
		}
	}

	@Override
	public boolean onQuestCompleteEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus().equals(AchievementStatus.NONE)) {
			for (int questId : quests) {
				if (!player.getQuestStateList().hasQuest(questId) || !player.getQuestStateList().getQuestState(questId).getStatus().equals(QuestStatus.COMPLETE)) {
					return false;
				}
			}
			boolean result = AchievementService.getInstance().startAchievement(env, AchievementStatus.REWARD).equals(AchievementStatus.REWARD);
			if (!result) {
				log.info("[ACHIEVEMENTS] Player " + player.getName() + " : " + player.getObjectId() + " has complete all required quests but not start achievement " + env.getAchievementId());
			}
			return result;
		}

		return false;
	}

}
