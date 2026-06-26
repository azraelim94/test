package org.lightning.digital.game.engines.achievements;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CountDownLatch;
import java.util.Set;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerAchievementDataDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.XMLAchievements;
import org.lightning.digital.game.engines.AchievementsListener;
import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.handler.HandlerResult;
import org.lightning.digital.game.engines.achievements.handler.models.XMLAchievement;
import org.lightning.digital.game.engines.achievements.models.AchievementActionType;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.engines.achievements.services.AchievementService;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.achievement.AchievementNpc;
import org.lightning.digital.game.model.templates.achievement.AchievementTemplate;
import org.lightning.digital.game.model.templates.achievement.RewardItem;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.rewards.BonusType;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.GameEngine;

/**
 *
 * @author Source
 */
public class AchievementEngine implements GameEngine {

	private static final Logger log = LoggerFactory.getLogger(AchievementEngine.class);
	protected static Map<Integer, Integer> scores = new HashMap<>();
	private static final Map<Integer, GeneralAchievementHandler> achievementHandlers = new HashMap<>();
	private final Map<Integer, AchievementNpc> achievementNpcs = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementOnStart = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementOnComplete = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementOnQuestComplete = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementItemRelated = new HashMap<>();
	private final List<Integer> achievementHouseItems = new ArrayList<>();
	private final Map<Integer, List<Integer>> achievementGetItems = new HashMap<>();
	private final Map<Race, List<Integer>> achievementOnLevelUp = new HashMap<>();
	private final List<Integer> achievementOnDie = new ArrayList<>();
	private final Map<String, List<Integer>> achievementOnDieInZone = new HashMap<>();
	private final List<Integer> achievementOnLogOut = new ArrayList<>();
	private final Map<Integer, List<Integer>> achievementOnEnterWorld = new HashMap<>();
	private final Map<ZoneName, List<Integer>> achievementOnEnterZone = new HashMap<>();
	private final Map<ZoneName, List<Integer>> achievementOnLeaveZone = new HashMap<>();
	private final Map<String, List<Integer>> achievementOnPassFlyingRings = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementOnMovieEnd = new HashMap<>();
	private final List<Integer> achievementOnTimerEnd = new ArrayList<>();
	private final List<Integer> onInvisibleTimerEnd = new ArrayList<>();
	private final Map<AbyssRankEnum, List<Integer>> achievementOnKillRanked = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementOnKillInWorld = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementOnKillInEvent = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementOnUseSkill = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementCraftItem = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementSkillLearn = new HashMap<>();
	private final Map<Integer, Integer> achievementOnFailCraft = new HashMap<>();
	private final Map<Integer, Set<Integer>> achievementOnEquipItem = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementActNpc = new HashMap<>();
	private final List<Integer> achievementOnDredgionReward = new ArrayList<>();
	private final Map<BonusType, List<Integer>> achievementOnBonusApply = new HashMap<>();
	private final List<Integer> reachTarget = new ArrayList<>();
	private final List<Integer> lostTarget = new ArrayList<>();
	private final List<Integer> achievementOnEnterWindStream = new ArrayList<>();
	private final List<Integer> achievementRideAction = new ArrayList<>();
	private final Map<String, List<Integer>> achievementOnKillInZone = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementOnAddLegionMember = new HashMap<>();
	private final Map<Integer, List<Integer>> achievementOnLegionMemberEnterGame = new HashMap<>();
	private final List<Integer> achievementOnCustomEvent = new ArrayList<>();

	private AchievementEngine() {
	}

	public static final AchievementEngine getInstance() {
		return SingletonHolder.instance;
	}

	public static Map<Integer, Integer> getScores() {
		return scores;
	}

	public boolean onDialog(AchievementEnv env) {
		try {
			GeneralAchievementHandler achievementHandler = null;
			if (env.getAchievementId() != 0) {
				achievementHandler = getAchievementHandlerByAchievementId(env.getAchievementId());
				if (achievementHandler != null)
					if (achievementHandler.onDialogEvent(env))
						return true;
			}
			else {
				Npc npc = (Npc) env.getVisibleObject();
				for (int achievementId : getAchievementNpc(npc == null ? 0 : npc.getNpcId()).getOnTalkEvent()) {
					achievementHandler = getAchievementHandlerByAchievementId(achievementId);
					if (achievementHandler != null) {
						env.setAchievementId(achievementId);
						if (achievementHandler.onDialogEvent(env))
							return true;
					}
				}
				env.setAchievementId(0);
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onDialog", ex);
			return false;
		}
		return false;
	}

	public boolean onKill(AchievementEnv env) {
		try {
			Npc npc = (Npc) env.getVisibleObject();
			for (int achievementId : getAchievementNpc(npc.getNpcId()).getOnKillEvent()) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
				if (achievementHandler != null) {
					env.setAchievementId(achievementId);
					achievementHandler.onKillEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onKill", ex);
			return false;
		}
		return true;
	}

	public boolean onAttack(AchievementEnv env) {
		try {
			Npc npc = (Npc) env.getVisibleObject();
			for (int achievementId : getAchievementNpc(npc.getNpcId()).getOnAttackEvent()) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
				if (achievementHandler != null) {
					env.setAchievementId(achievementId);
					achievementHandler.onAttackEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onAttack", ex);
			return false;
		}
		return true;
	}

	public List<AchievementState> getAchievementList(Player player) {
		List<AchievementState> achievementList = new ArrayList<>();
		for (AchievementState as : player.getAchievementsStateList().getAllAchievementState()) {
			if (as.getStatus() == AchievementStatus.NONE) {
				continue;
			}
			if (as.getStatus() != AchievementStatus.COMPLETE && as.getStatus() != AchievementStatus.NONE) {
				achievementList.add(as);
			}
		}
		return achievementList;
	}

	public boolean onCraftItem(AchievementEnv env, int itemId, int count) {
		try {
			if (achievementCraftItem.containsKey(itemId)) {
				List<Integer> achievements = achievementCraftItem.get(itemId);
				for (int achievement = 0; achievement < achievements.size(); achievement++) {
					int achievementId = achievements.get(achievement);
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
					if (achievementHandler != null) {
						env.setAchievementId(achievementId);
						achievementHandler.onCraftItemEvent(env, itemId, count);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onCraftItem", ex);
			return false;
		}
		return true;
	}

	public void onLvlUp(AchievementEnv env) {
		try {
			Player player = env.getPlayer();
			AchievementService.getInstance().startAchievements(player);
			List<Integer> raceAchievementsOnLevelUp = getOrCreateOnLevelUpForRace(player.getRace());
			for (int index = 0; index < raceAchievementsOnLevelUp.size(); index++) {
				GeneralAchievementHandler achievementHandler = null;
				AchievementState as = player.getAchievementsStateList().getAchievementState(raceAchievementsOnLevelUp.get(index));
				if (as == null || as.getStatus() != AchievementStatus.COMPLETE) {
					achievementHandler = getAchievementHandlerByAchievementId(raceAchievementsOnLevelUp.get(index));
				}
				if (achievementHandler != null) {
					env.setAchievementId(raceAchievementsOnLevelUp.get(index));
					achievementHandler.onLvlUpEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onLvlUp", ex);
		}
	}

	public void onDie(AchievementEnv env) {
		try {
			for (int index = 0; index < achievementOnDie.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementOnDie.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(achievementOnDie.get(index));
					achievementHandler.onDieEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onDie", ex);
		}
	}

	public boolean onDieInZone(AchievementEnv env, String zoneName) {
		try {
			if (achievementOnDieInZone.containsKey(zoneName)) {
				List<Integer> dieInZoneAchievements = getOnDieInZoneAchievements(zoneName);
				for (int i = 0; i < dieInZoneAchievements.size(); i++) {
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(dieInZoneAchievements.get(i));
					if (achievementHandler != null) {
						env.setAchievementId(dieInZoneAchievements.get(i));
						achievementHandler.onDieInZoneEvent(env);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onKillInZone", ex);
			return false;
		}
		return true;
	}

	public void onLogOut(AchievementEnv env) {
		try {
			for (int index = 0; index < achievementOnLogOut.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementOnLogOut.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(achievementOnLogOut.get(index));
					achievementHandler.onLogOutEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onLogOut", ex);
		}
	}

	public void onNpcReachTarget(AchievementEnv env) {
		//TODO: impl
		try {
			for (int index = 0; index < reachTarget.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(reachTarget.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(reachTarget.get(index));
					achievementHandler.onNpcReachTargetEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onProtectEndEvent", ex);
		}
	}

	public void onNpcLostTarget(AchievementEnv env) {
		//TODO: impl
		try {
			for (int index = 0; index < lostTarget.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(lostTarget.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(lostTarget.get(index));
					achievementHandler.onNpcLostTargetEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onProtectFailEvent", ex);
		}
	}

	public void onPassFlyingRing(AchievementEnv env, String FlyRing) {
		try {
			List<Integer> lists = getOnPassFlyingRingsAchievements(FlyRing);
			for (int index = 0; index < lists.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(lists.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(lists.get(index));
					achievementHandler.onPassFlyingRingEvent(env, FlyRing);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onFlyRingPassEvent", ex);
		}
	}

	public HandlerResult onItemUseEvent(AchievementEnv env, int itemId) {
		try {
			List<Integer> lists = getItemRelatedAchievements(itemId);
			for (int index = 0; index < lists.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(lists.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(lists.get(index));
					HandlerResult result = achievementHandler.onUseItemEvent(env, itemId);
					// allow other achievements to process, the same item can be used not in one achievement
					if (result != HandlerResult.UNKNOWN)
						return result;
				}
			}
			return HandlerResult.UNKNOWN;
		}
		catch (Exception ex) {
			log.error("A: exception in onItemUseEvent", ex);
			return HandlerResult.FAILED;
		}
	}

	public void onHouseItemUseEvent(AchievementEnv env) {
		try {
			for (int index = 0; index < achievementHouseItems.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementHouseItems.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(achievementHouseItems.get(index));
					achievementHandler.onHouseItemUseEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onHouseItemUseEvent", ex);
		}
	}

	public boolean onAchievStart(AchievementEnv env) {
		try {
			int achievementId = env.getAchievementId();
			if (achievementOnStart.containsKey(achievementId)) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
				if (achievementHandler != null) {
					achievementHandler.onAchievStartEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onAchievStart", ex);
			return false;
		}
		return true;
	}

	public boolean onAchievComplete(AchievementEnv env) {
		try {
			int achievementId = env.getAchievementId();
			if (achievementOnComplete.containsKey(achievementId)) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
				if (achievementHandler != null) {
					achievementHandler.onAchievCompleteEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onAchievComplete", ex);
			return false;
		}
		return true;
	}

	public boolean onQuestComplete(AchievementEnv env) {
		try {
			int questId = env.getAchievementId();
			for (Map.Entry<Integer, List<Integer>> entry : achievementOnQuestComplete.entrySet()) {
				Integer achievementId = entry.getKey();
				List<Integer> quests = entry.getValue();
				if (quests.contains(questId)) {
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
					if (achievementHandler != null) {
						env.setAchievementId(achievementId);
						achievementHandler.onQuestCompleteEvent(env);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onQuestComplete", ex);
			return false;
		}
		return true;
	}

	public void onItemGet(AchievementEnv env, int itemId) {
		if (achievementGetItems.containsKey(itemId)) {
			for (int i = 0; i < achievementGetItems.get(itemId).size(); i++) {
				int achievementId = achievementGetItems.get(itemId).get(i);
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
				if (achievementHandler != null) {
					env.setAchievementId(achievementId);
					achievementHandler.onGetItemEvent(env, itemId);
				}
			}
		}
	}

	public boolean onKillRanked(AchievementEnv env, AbyssRankEnum playerRank) {
		try {
			if (playerRank != null) {
				List<Integer> achievementList = getOnKillRankedAchievements(playerRank);
				for (int index = 0; index < achievementList.size(); index++) {
					int id = achievementList.get(index);
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(id);
					if (achievementHandler != null) {
						env.setAchievementId(id);
						achievementHandler.onKillRankedEvent(env);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onKillRanked", ex);
			return false;
		}
		return true;
	}

	public boolean onKillInWorld(AchievementEnv env, int worldId) {
		try {
			if (achievementOnKillInWorld.containsKey(worldId)) {
				List<Integer> killInWorldAchievements = achievementOnKillInWorld.get(worldId);
				for (int i = 0; i < killInWorldAchievements.size(); i++) {
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(killInWorldAchievements.get(i));
					if (achievementHandler != null) {
						env.setAchievementId(killInWorldAchievements.get(i));
						achievementHandler.onKillInWorldEvent(env);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onKillInWorld", ex);
			return false;
		}
		return true;
	}
	
	public boolean onKillInEvent(AchievementEnv env, int eventId) {
		try {
			if (achievementOnKillInEvent.containsKey(eventId)) {
				List<Integer> killInEventAchievements = achievementOnKillInEvent.get(eventId);
				for (int i = 0; i < killInEventAchievements.size(); i++) {
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(killInEventAchievements.get(i));
					if (achievementHandler != null) {
						env.setAchievementId(killInEventAchievements.get(i));
						achievementHandler.onKillInWorldEvent(env);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onKillInEvent", ex);
			return false;
		}
		return true;
	}
	
	public boolean onCustomAchievNotify(AchievementEnv env, int achievId) {
		try {
			if (achievementOnCustomEvent.contains(achievId)) {
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievId);
					if (achievementHandler != null) {
						env.setAchievementId(achievId);
						achievementHandler.onKillEvent(env);
					}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onCustomAchievNotify", ex);
			return false;
		}
		return true;
	}

	public boolean onKillInZone(AchievementEnv env, String zoneName) {
		try {
			if (achievementOnKillInZone.containsKey(zoneName)) {
				List<Integer> killInZoneAchievements = getOnKillInZoneAchievements(zoneName);
				for (int i = 0; i < killInZoneAchievements.size(); i++) {
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(killInZoneAchievements.get(i));
					if (achievementHandler != null) {
						env.setAchievementId(killInZoneAchievements.get(i));
						achievementHandler.onKillInZoneEvent(env);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onKillInZone", ex);
			return false;
		}
		return true;
	}

	public boolean onEnterWorld(AchievementEnv env, int worldId) {
		try {
			List<Integer> lists = getOnEnterWorldAchievements(worldId);
			for (int index = 0; index < lists.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(lists.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(lists.get(index));
					achievementHandler.onEnterWorldEvent(env, worldId);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onEnterWorld", ex);
			return false;
		}
		return true;
	}

	public boolean onEnterZone(AchievementEnv env, ZoneName zoneName) {
		try {
			List<Integer> lists = getOnEnterZoneAchievements(zoneName);
			for (int index = 0; index < lists.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(lists.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(lists.get(index));
					achievementHandler.onEnterZoneEvent(env, zoneName);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onEnterZone", ex);
			return false;
		}
		return true;
	}

	public boolean onLeaveZone(AchievementEnv env, ZoneName zoneName) {
		try {
			if (achievementOnLeaveZone.containsKey(zoneName)) {
				List<Integer> leaveZoneList = achievementOnLeaveZone.get(zoneName);
				for (int i = 0; i < leaveZoneList.size(); i++) {
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(leaveZoneList.get(i));
					if (achievementHandler != null) {
						env.setAchievementId(leaveZoneList.get(i));
						achievementHandler.onLeaveZoneEvent(env, zoneName);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onLeaveZone", ex);
			return false;
		}
		return true;
	}

	public boolean onSkillLearned(AchievementEnv env, int skillId) {
		try {
			if (achievementSkillLearn.containsKey(skillId)) {
				List<Integer> achievements = achievementSkillLearn.get(skillId);
				for (int achievement = 0; achievement < achievements.size(); achievement++) {
					int achievementId = achievements.get(achievement);
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
					if (achievementHandler != null) {
						env.setAchievementId(achievementId);
						achievementHandler.onSkillLearnEvent(env, skillId);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onSkillLearned", ex);
			return false;
		}
		return true;
	}

	public boolean onMovieEnd(AchievementEnv env, int movieId) {
		try {
			List<Integer> onMovieEndAchievements = getOnMovieEndAchievements(movieId);
			for (int index = 0; index < onMovieEndAchievements.size(); index++) {
				env.setAchievementId(onMovieEndAchievements.get(index));
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(env.getAchievementId());
				if (achievementHandler != null)
					if (achievementHandler.onMovieEndEvent(env, movieId))
						return true;
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onMovieEnd", ex);
		}
		return false;
	}

	public void onAchievementTimerEnd(AchievementEnv env) {
		for (int achievementId : achievementOnTimerEnd) {
			GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
			if (achievementHandler != null) {
				env.setAchievementId(achievementId);
				achievementHandler.onAchievementTimerEndEvent(env);
			}
		}
	}

	public void onInvisibleTimerEnd(AchievementEnv env) {
		for (int achievementId : onInvisibleTimerEnd) {
			GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
			if (achievementHandler != null) {
				env.setAchievementId(achievementId);
				achievementHandler.onAchievementTimerEndEvent(env);
			}
		}
	}

	public boolean onUseSkill(AchievementEnv env, int skillId) {
		try {
			if (achievementOnUseSkill.containsKey(skillId)) {
				List<Integer> achievements = achievementOnUseSkill.get(skillId);
				for (int i = 0; i < achievements.size(); i++) {
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievements.get(i));
					if (achievementHandler != null) {
						env.setAchievementId(achievements.get(i));
						achievementHandler.onUseSkillEvent(env, skillId);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onUseSkill", ex);
			return false;
		}
		return true;
	}

	public void onFailCraft(AchievementEnv env, int itemId) {
		if (achievementOnFailCraft.containsKey(itemId)) {
			int achievementId = achievementOnFailCraft.get(itemId);
			GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
			if (achievementHandler != null) {
				if (env.getPlayer().getInventory().getItemCountByItemId(itemId) == 0) {
					env.setAchievementId(achievementId);
					achievementHandler.onFailCraftEvent(env, itemId);
				}
			}
		}
	}

	public void onEquipItem(AchievementEnv env, int itemId) {
		if (achievementOnEquipItem.containsKey(itemId)) {
			Set<Integer> achievementIds = achievementOnEquipItem.get(itemId);
			for (int achievementId : achievementIds) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
				if (achievementHandler != null) {
					env.setAchievementId(achievementId);
					achievementHandler.onEquipItemEvent(env, itemId);
				}
			}
		}
	}

	//unused //TODO You need to test the new code with an example.
	public boolean onActNpc(final AchievementEnv env, final int npcId, final AchievementActionType actionType) {
		if (achievementActNpc.containsKey(npcId)) {
			List<Integer> achievementIds = achievementActNpc.get(npcId);
			for (int id : achievementIds) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(id);
				if (achievementHandler != null) {
					env.setAchievementId(id);
					if (achievementHandler.onActNpc(env, npcId, actionType))
						return false; // Abort for
				}
				return true;
			}	
//			return !achievementIds.forEach(new TIntProcedure() {
//
//				@Override
//				public boolean execute(int value) {
//					AchievementHandler achievementHandler = getAchievementHandlerByAchievementId(value);
//					if (achievementHandler != null) {
//						env.setAchievementId(value);
//						if (achievementHandler.onActNpc(env, npcId, actionType))
//							return false; // Abort for
//					}
//					return true;
//				}
//
//			});
		}
		return false;
	}

	public void onDredgionReward(AchievementEnv env) {
		for (int achievementId : achievementOnDredgionReward) {
			GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
			if (achievementHandler != null) {
				env.setAchievementId(achievementId);
				achievementHandler.onDredgionRewardEvent(env);
			}
		}
	}

	//unused
	public HandlerResult onBonusApplyEvent(AchievementEnv env, BonusType bonusType, List<RewardItem> rewardItems) {
		try {
			List<Integer> lists = this.getOnBonusApplyAchievements(bonusType);
			for (int index = 0; index < lists.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(lists.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(lists.get(index));
					return achievementHandler.onBonusApplyEvent(env, bonusType, rewardItems);
				}
			}
			return HandlerResult.UNKNOWN;
		}
		catch (Exception ex) {
			log.error("A: exception in onBonusApply", ex);
			return HandlerResult.FAILED;
		}
	}

	public boolean onAddAggroList(AchievementEnv env) {
		try {
			Npc npc = (Npc) env.getVisibleObject();
			for (int achievementId : getAchievementNpc(npc.getNpcId()).getOnAddAggroListEvent()) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
				if (achievementHandler != null) {
					env.setAchievementId(achievementId);
					achievementHandler.onAddAggroListEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onAddAggroList", ex);
			return false;
		}
		return true;
	}

	public boolean onAtDistance(AchievementEnv env) {
		AchievementNpc achievementNpc;
		Npc npc = (Npc) env.getVisibleObject();
		if (!achievementNpcs.containsKey(npc.getNpcId())) {
			return false;
		}
		achievementNpc = getAchievementNpc(npc.getNpcId());
		if (getAchievementNpc(npc.getNpcId()).getOnDistanceEvent().isEmpty())
			return false;
		Player player = env.getPlayer();
		if (!MathUtil.isIn3dRange(npc, player, achievementNpc.getAchievementRange()))
			return false;
		try {
			for (int achievementId : achievementNpc.getOnDistanceEvent()) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementId);
				if (achievementHandler != null) {
					env.setAchievementId(achievementId);
					achievementHandler.onAtDistanceEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onAtDistance", ex);
			return false;
		}
		return true;
	}

	public void onEnterWindStream(AchievementEnv env, int loc) {
		try {
			for (int index = 0; index < achievementOnEnterWindStream.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementOnEnterWindStream.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(achievementOnEnterWindStream.get(index));
					achievementHandler.onEnterWindStreamEvent(env, loc);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onWindStream", ex);
		}
	}

	public void rideAction(AchievementEnv env, int itemId) {
		try {
			for (int index = 0; index < achievementRideAction.size(); index++) {
				GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievementRideAction.get(index));
				if (achievementHandler != null) {
					env.setAchievementId(achievementRideAction.get(index));
					achievementHandler.rideAction(env, itemId);
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in rideAction", ex);
		}
	}
	
	public boolean onAddLegionMember(AchievementEnv env, int membersCount) {
		try {
			if (achievementOnAddLegionMember.containsKey(membersCount)) {
				List<Integer> achievements = achievementOnAddLegionMember.get(membersCount);
				for (int i = 0; i < achievements.size(); i++) {
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievements.get(i));
					if (achievementHandler != null) {
						env.setAchievementId(achievements.get(i));
						achievementHandler.onKillInWorldEvent(env);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onAddLegionMember", ex);
			return false;
		}
		return true;
	}
	
	public boolean onLegionMemberEnterGame(AchievementEnv env, int onlineMembers, List<Player> players) {
		try {
			if (achievementOnLegionMemberEnterGame.containsKey(onlineMembers)) {
				List<Integer> achievements = achievementOnLegionMemberEnterGame.get(onlineMembers);
				for (int i = 0; i < achievements.size(); i++) {
					GeneralAchievementHandler achievementHandler = getAchievementHandlerByAchievementId(achievements.get(i));
					if (achievementHandler != null) {
						env.setAchievementId(achievements.get(i));
						achievementHandler.onCustomEvent(env, players);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("A: exception in onAddLegionMember", ex);
			return false;
		}
		return true;
	}

	public AchievementNpc registerAchievementNpc(int npcId) {
		if (!achievementNpcs.containsKey(npcId)) {
			achievementNpcs.put(npcId, new AchievementNpc(npcId));
		}
		return achievementNpcs.get(npcId);
	}

	public AchievementNpc registerAchievementNpc(int npcId, int range) {
		if (!achievementNpcs.containsKey(npcId)) {
			achievementNpcs.put(npcId, new AchievementNpc(npcId, range));
		}
		return achievementNpcs.get(npcId);
	}

	public void registerOnAchievStart(int achievementId, int achievId) {
		if (!achievementOnStart.containsKey(achievementId)) {
			List<Integer> achievsList = new ArrayList<>();
			achievsList.add(achievId);
			achievementOnStart.put(achievementId, achievsList);
		}
		else {
			achievementOnStart.get(achievementId).add(achievId);
		}
	}

	public void registerOnAchievComplete(int achievementId, int achievId) {
		if (!achievementOnComplete.containsKey(achievementId)) {
			List<Integer> achievsList = new ArrayList<>();
			achievsList.add(achievId);
			achievementOnComplete.put(achievementId, achievsList);
		}
		else {
			achievementOnComplete.get(achievementId).add(achievId);
		}
	}

	public void registerOnQuestComplete(int achievementId, int questId) {
		if (!achievementOnQuestComplete.containsKey(achievementId)) {
			List<Integer> questsList = new ArrayList<>();
			questsList.add(questId);
			achievementOnQuestComplete.put(achievementId, questsList);
		}
		else {
			achievementOnQuestComplete.get(achievementId).add(questId);
		}
	}

	public void registerAchievementItem(int itemId, int achievementId) {
		if (!achievementItemRelated.containsKey(itemId)) {
			List<Integer> itemRelatedAchievements = new ArrayList<>();
			itemRelatedAchievements.add(achievementId);
			achievementItemRelated.put(itemId, itemRelatedAchievements);
		}
		else {
			achievementItemRelated.get(itemId).add(achievementId);
		}
	}

	public void registerAchievementHouseItem(int achievementId) {
		if (!achievementHouseItems.contains(achievementId))
			achievementHouseItems.add(achievementId);
	}

	public void registerGetingItem(int itemId, int achievementId) {
		if (!achievementGetItems.containsKey(itemId)) {
			List<Integer> achievementItemsToReg = new ArrayList<>();
			achievementItemsToReg.add(achievementId);
			achievementGetItems.put(itemId, achievementItemsToReg);
		}
		else {
			achievementGetItems.get(itemId).add(achievementId);
		}
	}

	public void registerOnLevelUp(int achievementId) {
		AchievementTemplate template = DataManager.ACHIEVEMENT_DATA.getAchievementById(achievementId);
		Race racePermitted = template.getRacePermitted();
		List<Integer> achievements;
		if (racePermitted == null) {
			achievements = getOrCreateOnLevelUpForRace(Race.ASMODIANS);
			if (!achievements.contains(achievementId))
				achievements.add(achievementId);
			achievements = getOrCreateOnLevelUpForRace(Race.ELYOS);
			if (!achievements.contains(achievementId))
				achievements.add(achievementId);
		}
		else {
			achievements = getOrCreateOnLevelUpForRace(racePermitted);
			if (!achievements.contains(achievementId))
				achievements.add(achievementId);
		}
	}

	private List<Integer> getOrCreateOnLevelUpForRace(Race race) {
		List<Integer> achievements = achievementOnLevelUp.get(race);
		if (achievements == null) {
			achievements = new ArrayList<>();
			achievementOnLevelUp.put(race, achievements);
		}
		return achievements;
	}

	public void registerOnDie(int achievementId) {
		if (!achievementOnDie.contains(achievementId))
			achievementOnDie.add(achievementId);
	}

	public void registerOnDieInZone(String zone, int achievementId) {
		if (!achievementOnDieInZone.containsKey(zone)) {
			List<Integer> onKillInZoneAchievements = new ArrayList<>();
			onKillInZoneAchievements.add(achievementId);
			achievementOnDieInZone.put(zone, onKillInZoneAchievements);
		}
		else {
			achievementOnDieInZone.get(zone).add(achievementId);
		}
	}

	public void registerOnLogOut(int achievementId) {
		if (!achievementOnLogOut.contains(achievementId))
			achievementOnLogOut.add(achievementId);
	}

	public void registerOnEnterWorld(int worldId, int achievementId) {
		if (!achievementOnEnterWorld.containsKey(worldId)) {
			List<Integer> onEnterWorldAchievements = new ArrayList<>();
			onEnterWorldAchievements.add(achievementId);
			achievementOnEnterWorld.put(worldId, onEnterWorldAchievements);
		}
		else {
			achievementOnEnterWorld.get(worldId).add(achievementId);
		}
	}

	public void registerOnEnterZone(ZoneName zoneName, int achievementId) {
		if (!achievementOnEnterZone.containsKey(zoneName)) {
			List<Integer> onEnterZoneAchievements = new ArrayList<>();
			onEnterZoneAchievements.add(achievementId);
			achievementOnEnterZone.put(zoneName, onEnterZoneAchievements);
		}
		else {
			achievementOnEnterZone.get(zoneName).add(achievementId);
		}
	}

	public void registerOnKillInZone(String zone, int achievementId) {
		if (!achievementOnKillInZone.containsKey(zone)) {
			List<Integer> onKillInZoneAchievements = new ArrayList<>();
			onKillInZoneAchievements.add(achievementId);
			achievementOnKillInZone.put(zone, onKillInZoneAchievements);
		}
		else {
			achievementOnKillInZone.get(zone).add(achievementId);
		}
	}

	public void registerOnLeaveZone(ZoneName zoneName, int achievementId) {
		if (!achievementOnLeaveZone.containsKey(zoneName)) {
			List<Integer> onLeaveZoneAchievements = new ArrayList<>();
			onLeaveZoneAchievements.add(achievementId);
			achievementOnLeaveZone.put(zoneName, onLeaveZoneAchievements);
		}
		else {
			achievementOnLeaveZone.get(zoneName).add(achievementId);
		}
	}

	public void registerOnKillRanked(AbyssRankEnum playerRank, int achievementId) {
		for (int rank = playerRank.getId(); rank < 19; rank++) {
			if (!achievementOnKillRanked.containsKey(AbyssRankEnum.getRankById(rank))) {
				List<Integer> onKillRankedAchievements = new ArrayList<>();
				onKillRankedAchievements.add(achievementId);
				achievementOnKillRanked.put(AbyssRankEnum.getRankById(rank), onKillRankedAchievements);
			}
			else {
				achievementOnKillRanked.get(AbyssRankEnum.getRankById(rank)).add(achievementId);
			}
		}
	}
	
	public void registerCustomAchievNotify(int achievementId) {
		if (!achievementOnCustomEvent.contains(achievementId))
			achievementOnCustomEvent.add(achievementId);
	}

	public void registerOnKillInWorld(int worldId, int achievementId) {
		if (!achievementOnKillInWorld.containsKey(worldId)) {
			List<Integer> killInWorldAchievements = new ArrayList<>();
			killInWorldAchievements.add(achievementId);
			achievementOnKillInWorld.put(worldId, killInWorldAchievements);
		}
		else {
			achievementOnKillInWorld.get(worldId).add(achievementId);
		}
	}
	
	public void registerOnKillInEvent(int eventId, int achievementId) {
		if (!achievementOnKillInEvent.containsKey(eventId)) {
			List<Integer> killInEventAchievements = new ArrayList<>();
			killInEventAchievements.add(achievementId);
			achievementOnKillInEvent.put(eventId, killInEventAchievements);
		}
		else {
			achievementOnKillInEvent.get(eventId).add(achievementId);
		}
	}

	public void registerOnPassFlyingRings(String flyingRing, int achievementId) {
		if (!achievementOnPassFlyingRings.containsKey(flyingRing)) {
			List<Integer> onPassFlyingRingsAchievements = new ArrayList<>();
			onPassFlyingRingsAchievements.add(achievementId);
			achievementOnPassFlyingRings.put(flyingRing, onPassFlyingRingsAchievements);
		}
		else {
			achievementOnPassFlyingRings.get(flyingRing).add(achievementId);
		}
	}

	public void registerOnMovieEndAchievement(int moveId, int achievementId) {
		if (!achievementOnMovieEnd.containsKey(moveId)) {
			List<Integer> onMovieEndAchievements = new ArrayList<>();
			onMovieEndAchievements.add(achievementId);
			achievementOnMovieEnd.put(moveId, onMovieEndAchievements);
		}
		else {
			achievementOnMovieEnd.get(moveId).add(achievementId);
		}
	}

	public void registerOnAchievementTimerEnd(int achievementId) {
		if (!achievementOnTimerEnd.contains(achievementId))
			achievementOnTimerEnd.add(achievementId);
	}

	public void registerOnInvisibleTimerEnd(int achievementId) {
		if (!onInvisibleTimerEnd.contains(achievementId))
			onInvisibleTimerEnd.add(achievementId);
	}

	public void registerAchievementSkill(int skillId, int achievementId) {
		if (!achievementOnUseSkill.containsKey(skillId)) {
			List<Integer> achievementSkills = new ArrayList<>();
			achievementSkills.add(achievementId);
			achievementOnUseSkill.put(skillId, achievementSkills);
		}
		else {
			achievementOnUseSkill.get(skillId).add(achievementId);
		}
	}

	public void registerCraftItem(int itemId, int achievementId) {
		if (!achievementCraftItem.containsKey(itemId)) {
			List<Integer> craftItems = new ArrayList<>();
			craftItems.add(achievementId);
			achievementCraftItem.put(itemId, craftItems);
		}
		else {
			achievementCraftItem.get(itemId).add(achievementId);
		}
	}

	public void registerSkillLearn(int skillId, int achievementId) {
		if (!achievementSkillLearn.containsKey(skillId)) {
			List<Integer> list = new ArrayList<>();
			list.add(achievementId);
			achievementSkillLearn.put(skillId, list);
		}
		else {
			achievementSkillLearn.get(skillId).add(achievementId);
		}
	}

	public void registerOnFailCraft(int itemId, int achievementId) {
		if (!achievementOnFailCraft.containsKey(itemId)) {
			achievementOnFailCraft.put(itemId, achievementId);
		}
	}

	public void registerOnEquipItem(int itemId, int achievementId) {
		if (!achievementOnEquipItem.containsKey(itemId)) {
			Set<Integer> achievementIds = new HashSet<Integer>();
			achievementIds.add(achievementId);
			achievementOnEquipItem.put(itemId, achievementIds);
		}
		else {
			achievementOnEquipItem.get(itemId).add(achievementId);
		}
	}

	public boolean registerActNpc(int achievementId, int npcId) {
		NpcTemplate template = DataManager.NPC_DATA.getNpcTemplate(npcId);
		if (template == null) {
			log.warn("[Achievements] No such NPC template for " + npcId + " in A" + achievementId);
			return false;
		}
		if (!achievementActNpc.containsKey(template.getTemplateId())) {
			List<Integer> npcs = new ArrayList<>();
			npcs.add(achievementId);
			achievementActNpc.put(template.getTemplateId(), npcs);
		}
		else {
			achievementActNpc.get(template.getTemplateId()).add(achievementId);
		}
		return true;
	}

	public void registerOnDredgionReward(int achievementId) {
		if (!achievementOnDredgionReward.contains(achievementId)) {
			achievementOnDredgionReward.add(achievementId);
		}
	}

	public void registerOnBonusApply(int achievementId, BonusType bonusType) {
		if (!achievementOnBonusApply.containsKey(bonusType)) {
			List<Integer> onBonusApplyAchievements = new ArrayList<>();
			onBonusApplyAchievements.add(achievementId);
			achievementOnBonusApply.put(bonusType, onBonusApplyAchievements);
		}
		else {
			achievementOnBonusApply.get(bonusType).add(achievementId);
		}
	}

	public void registerAddOnReachTargetEvent(int achievementId) {
		if (!reachTarget.contains(achievementId))
			reachTarget.add(achievementId);
	}

	public void registerAddOnLostTargetEvent(int achievementId) {
		if (!lostTarget.contains(achievementId))
			lostTarget.add(achievementId);
	}

	public void registerOnEnterWindStream(int achievementId) {
		if (!achievementOnEnterWindStream.contains(achievementId))
			achievementOnEnterWindStream.add(achievementId);
	}

	public void registerOnRide(int achievementId) {
		if (!achievementRideAction.contains(achievementId))
			achievementRideAction.add(achievementId);
	}
	
	public void registerOnLegionMemberAdd(int membersCount, int achievementId) {
		if (!achievementOnAddLegionMember.containsKey(membersCount)) {
			List<Integer> achievementAddLegionMember = new ArrayList<>();
			achievementAddLegionMember.add(achievementId);
			achievementOnAddLegionMember.put(membersCount, achievementAddLegionMember);
		}
		else {
			achievementOnAddLegionMember.get(membersCount).add(achievementId);
		}
	}
	
	public void registerOnLegionMemberEnterGame(int membersCount, int achievementId) {
		if (!achievementOnLegionMemberEnterGame.containsKey(membersCount)) {
			List<Integer> achievementEnterGame = new ArrayList<>();
			achievementEnterGame.add(achievementId);
			achievementOnLegionMemberEnterGame.put(membersCount, achievementEnterGame);
		}
		else {
			achievementOnLegionMemberEnterGame.get(membersCount).add(achievementId);
		}
	}

	private List<Integer> getOnBonusApplyAchievements(BonusType bonusType) {
		if (achievementOnBonusApply.containsKey(bonusType)) {
			return achievementOnBonusApply.get(bonusType);
		}
		return new ArrayList<>();
	}

	public AchievementNpc getAchievementNpc(int npcId) {
		if (achievementNpcs.containsKey(npcId)) {
			return achievementNpcs.get(npcId);
		}
		return new AchievementNpc(npcId);
	}

	private List<Integer> getItemRelatedAchievements(int itemId) {
		if (achievementItemRelated.containsKey(itemId)) {
			return achievementItemRelated.get(itemId);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnEnterWorldAchievements(int worldId) {
		if (achievementOnEnterWorld.containsKey(worldId)) {
			return achievementOnEnterWorld.get(worldId);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnEnterZoneAchievements(ZoneName zoneName) {
		if (achievementOnEnterZone.containsKey(zoneName)) {
			return achievementOnEnterZone.get(zoneName);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnKillRankedAchievements(AbyssRankEnum playerRank) {
		if (achievementOnKillRanked.containsKey(playerRank)) {
			return achievementOnKillRanked.get(playerRank);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnPassFlyingRingsAchievements(String flyingRing) {
		if (achievementOnPassFlyingRings.containsKey(flyingRing)) {
			return achievementOnPassFlyingRings.get(flyingRing);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnMovieEndAchievements(int moveId) {
		if (achievementOnMovieEnd.containsKey(moveId)) {
			return achievementOnMovieEnd.get(moveId);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnKillInZoneAchievements(String zoneName) {
		if (achievementOnKillInZone.containsKey(zoneName)) {
			return achievementOnKillInZone.get(zoneName);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnDieInZoneAchievements(String zoneName) {
		if (achievementOnDieInZone.containsKey(zoneName)) {
			return achievementOnDieInZone.get(zoneName);
		}
		return new ArrayList<>();
	}

	public GeneralAchievementHandler getAchievementHandlerByAchievementId(int achievementId) {
		return achievementHandlers.get(achievementId);
	}

	public boolean isHaveHandler(int achievementId) {
		return achievementHandlers.containsKey(achievementId);
	}

	public void addAchievementHandler(GeneralAchievementHandler achievementHandler) {
		int achievementId = achievementHandler.getAchievementId();
		if (achievementHandlers.containsKey(achievementId)) {
			log.warn("Duplicate achievement: " + achievementId);
		}
		achievementHandlers.put(achievementId, achievementHandler);
		achievementHandler.register();
	}

	// Loading the AE on start up
	@Override
	public void load(CountDownLatch progressLatch) {
		try {
			log.info("Achievement engine load started");
	
			MySQLDataBaseLoader.get(PlayerAchievementDataDAO.class).load();
			XMLAchievements xmlAchievements = DataManager.XML_ACHIEVEMENTS;
			List<XMLAchievement> list = xmlAchievements.getAchievement();
			if (list != null) {
				for (XMLAchievement xmlAchievement : list) {
					xmlAchievement.register(this);
				}
			}
			
			AchievementsListener quests = new AchievementsListener();
	
			for (Entry<Integer, Class<? extends GeneralAchievementHandler>> i : quests.getHandlers().entrySet()) {
				if (achievementHandlers.containsKey(i.getKey())) {
					log.warn("Duplicate achievemtns: " + i.getKey().toString());
				}
				GeneralAchievementHandler handler = null;
				try {
					handler = i.getValue().newInstance();
				} catch (InstantiationException | IllegalAccessException e) {
					throw new Error(e.getMessage());
				}
				achievementHandlers.put(i.getKey(), handler);
				handler.register();
			}
			
			if(!PvpServerConfig.ACHIEVEMENTS_ENABLED)
				clear();
        } 
        catch (Exception e) {
            throw new GameServerError("Can't initialize achievements handlers.", e);
        } 
        finally {
            if (progressLatch != null)
                progressLatch.countDown();
        }
	}

	// Clearing the AE on reload admin command
	@Override
	public void shutdown() {
		clear();
		log.info("Achievements are shutdown...");
	}

	public void clear() {
		achievementNpcs.clear();
		achievementItemRelated.clear();
		achievementGetItems.clear();
		achievementHouseItems.clear();
		achievementOnLevelUp.clear();
		achievementOnStart.clear();
		achievementOnComplete.clear();
		achievementOnQuestComplete.clear();
		achievementOnEnterWorld.clear();
		achievementOnEnterZone.clear();
		achievementOnDie.clear();
		achievementOnLogOut.clear();
		achievementOnEnterWorld.clear();
		achievementOnEnterZone.clear();
		achievementOnLeaveZone.clear();
		achievementOnMovieEnd.clear();
		achievementOnTimerEnd.clear();
		onInvisibleTimerEnd.clear();
		achievementOnPassFlyingRings.clear();
		achievementOnKillRanked.clear();
		achievementOnKillInWorld.clear();
		achievementOnKillInEvent.clear();
		achievementOnKillInZone.clear();
		achievementOnUseSkill.clear();
		achievementOnFailCraft.clear();
		achievementOnEquipItem.clear();
		achievementActNpc.clear();
		achievementCraftItem.clear();
		achievementSkillLearn.clear();
		achievementOnDredgionReward.clear();
		achievementOnBonusApply.clear();
		reachTarget.clear();
		lostTarget.clear();
		achievementOnEnterWindStream.clear();
		achievementRideAction.clear();
		achievementOnAddLegionMember.clear();
		achievementOnLegionMemberEnterGame.clear();
		achievementOnCustomEvent.clear();
		achievementHandlers.clear();
	}

	public void onLogin(Player player) {
		for (Map.Entry<Integer, List<Integer>> entry : achievementOnQuestComplete.entrySet()) {
			Integer achievementId = entry.getKey();
			AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
			if (as == null || as.getStatus().equals(AchievementStatus.NONE)) {
				boolean update = false;
				List<Integer> quests = entry.getValue();
				for (int questId : quests) {
					if (!player.getQuestStateList().hasQuest(questId) || !player.getQuestStateList().getQuestState(questId).getStatus().equals(QuestStatus.COMPLETE)) {
						update = false;
						break;
					}
					update = true;
				}
				if (update) {
					log.info("[ACHIEVEMENTS] Player " + player.getName() + " : " + player.getObjectId() + " have all quest complete but not rewarded!");
					AchievementEngine.getInstance().onQuestComplete(new AchievementEnv(null, player, quests.get(0)));
				}
			}
		}
	}

	private static class SingletonHolder {

		protected static final AchievementEngine instance = new AchievementEngine();

	}

	@Override
	public int getSize() {
		// TODO Auto-generated method stub
		return 0;
	}

}
