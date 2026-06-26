package org.lightning.digital.game.model.templates.achievement;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlList;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.gameobjects.player.AchievementsStateList;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.QuestStateList;

/**
 * Checks achievement start conditions, listed in achievement_data.xml
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementStartConditions")
public class XMLStartCondition {

	@XmlElement(name = "finished")
	protected FinishedAchievementCond finished;
	@XmlList
	@XmlElement(name = "unfinished", type = Integer.class)
	protected List<Integer> unfinished;
	@XmlList
	@XmlElement(name = "noacquired", type = Integer.class)
	protected List<Integer> noacquired;
	@XmlList
	@XmlElement(name = "acquired", type = Integer.class)
	protected List<Integer> acquired;
	@XmlList
	@XmlElement(name = "equipped", type = Integer.class)
	protected List<Integer> equipped;

	public boolean isOptional() {
		return finished != null;
	}

	/**
	 * Check, if the player has finished listed achievements
	 */
	private boolean checkFinishedAchievements(AchievementsStateList asl, QuestStateList qsl) {
		if (finished != null) {
			int reward = finished.getReward();
			List<Integer> ids = finished.getAchievementIds();
			if (!ids.isEmpty()) {
				for (Integer id : ids) {
					AchievementState as = asl.getAchievementState(id);
					if (as == null || as.getStatus() != AchievementStatus.COMPLETE || reward != as.getReward()) {
						return false;
					}
				}
			}
			ids = finished.getQuestIds();
			if (!ids.isEmpty()) {
				for (Integer id : ids) {
					QuestState qs = qsl.getQuestState(id);
					if (qs == null || qs.getStatus() != QuestStatus.COMPLETE || reward != qs.getReward()) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/**
	 * Check, if the player has not finished listed achievements
	 */
	private boolean checkUnfinishedAchievements(AchievementsStateList qsl) {
		if (unfinished != null && !unfinished.isEmpty()) {
			for (Integer achievementId : unfinished) {
				AchievementState as = qsl.getAchievementState(achievementId);
				if (as != null && as.getStatus() == AchievementStatus.COMPLETE)
					return false;
			}
		}
		return true;
	}

	/**
	 * Check, if the player has not acquired listed achievements
	 */
	private boolean checkNoAcquiredAchievements(AchievementsStateList qsl) {
		if (noacquired != null && !noacquired.isEmpty()) {
			for (Integer achievementId : noacquired) {
				AchievementState as = qsl.getAchievementState(achievementId);
				if (as != null && (as.getStatus() == AchievementStatus.START || as.getStatus() == AchievementStatus.REWARD))
					return false;
			}
		}
		return true;
	}

	/**
	 * Check, if the player has acquired listed achievements
	 */
	private boolean checkAcquiredAchievements(AchievementsStateList asl) {
		if (acquired != null && !acquired.isEmpty()) {
			for (Integer achievementId : acquired) {
				AchievementState as = asl.getAchievementState(achievementId);
				if (as == null || as.getStatus() == AchievementStatus.NONE || as.getStatus() == AchievementStatus.LOCKED)
					return false;
			}
		}
		return true;
	}

	private boolean checkEquippedItems(Player player) {
		if (equipped != null && !equipped.isEmpty()) {
			for (int itemId : equipped) {
				if (!player.getEquipment().getEquippedItemIds().contains(itemId)) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * Check all conditions
	 *
	 * @param player
	 * @return
	 */
	public boolean check(Player player) {
		AchievementsStateList asl = player.getAchievementsStateList();
		QuestStateList qsl = player.getQuestStateList();
		return checkFinishedAchievements(asl, qsl)
			   && checkUnfinishedAchievements(asl)
			   && checkAcquiredAchievements(asl)
			   && checkNoAcquiredAchievements(asl)
			   && checkEquippedItems(player);
	}

	public FinishedAchievementCond getFinishedPreconditions() {
		return finished;
	}

}
