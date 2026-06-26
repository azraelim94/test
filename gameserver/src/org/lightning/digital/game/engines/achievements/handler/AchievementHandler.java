package org.lightning.digital.game.engines.achievements.handler;

import java.util.List;

import org.lightning.digital.game.engines.achievements.models.AchievementActionType;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.templates.achievement.RewardItem;
import org.lightning.digital.game.model.templates.rewards.BonusType;

/**
 * The methods will be overridden in concrete achievement handlers
 *
 * @author Source
 */
public abstract class AchievementHandler {

	public abstract void register();

	public boolean onAchievStartEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onAchievCompleteEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onQuestCompleteEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onDialogEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onEnterWorldEvent(AchievementEnv achievementEnv, int achievementWorldId) {
		return false;
	}

	public boolean onEnterZoneEvent(AchievementEnv achievementEnv, ZoneName zoneName) {
		return false;
	}

	public boolean onLeaveZoneEvent(AchievementEnv achievementEnv, ZoneName zoneName) {
		return false;
	}

	public boolean onHouseItemUseEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onCraftItemEvent(AchievementEnv achievementEnv, int itemId, int count) {
		return false;
	}

	public boolean onSkillLearnEvent(AchievementEnv achievementEnv, int skillId) {
		return false;
	}

	public boolean onGetItemEvent(AchievementEnv achievementEnv, int itemId) {
		return false;
	}

	public HandlerResult onUseItemEvent(AchievementEnv achievementEnv, int itemId) {
		return HandlerResult.UNKNOWN;
	}

	public HandlerResult onUseSkillEvent(AchievementEnv achievementEnv, int skillId) {
		return HandlerResult.UNKNOWN;
	}

	public boolean onKillEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onAttackEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onLvlUpEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onZoneMissionEndEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onDieEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onLogOutEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onNpcReachTargetEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onNpcLostTargetEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onMovieEndEvent(AchievementEnv achievementEnv, int movieId) {
		return false;
	}

	public boolean onAchievementTimerEndEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onInvisibleTimerEndEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onPassFlyingRingEvent(AchievementEnv achievementEnv, String flyingRing) {
		return false;
	}

	public boolean onKillRankedEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onKillInWorldEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onKillInZoneEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onDieInZoneEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onFailCraftEvent(AchievementEnv achievementEnv, int itemId) {
		return false;
	}

	public boolean onEquipItemEvent(AchievementEnv achievementEnv, int itemId) {
		return false;
	}

	public boolean onActNpc(AchievementEnv achievementEnv, int actItemId, AchievementActionType achievementEventType) {
		return false;
	}

	public boolean onAddAggroListEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onAtDistanceEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onEnterWindStreamEvent(AchievementEnv achievementEnv, int worldId) {
		return false;
	}

	public boolean rideAction(AchievementEnv achievementEnv, int rideItemId) {
		return false;
	}

	public boolean onDredgionRewardEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public HandlerResult onBonusApplyEvent(AchievementEnv achievementEnv, BonusType bonusType, List<RewardItem> rewardItems) {
		return HandlerResult.UNKNOWN;
	}

	public boolean onProtectEndEvent(AchievementEnv achievementEnv) {
		return false;
	}

	public boolean onProtectFailEvent(AchievementEnv achievementEnv) {
		return false;
	}
	
	public boolean onCustomEvent(AchievementEnv achievementEnv, Object... params) {
		return false;
	}

}
