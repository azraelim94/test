/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.engines.quests;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

import javax.annotation.Nonnull;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.QuestsData;
import org.lightning.digital.game.dataholders.XMLQuests;
import org.lightning.digital.game.engines.QuestsListener;
import org.lightning.digital.game.engines.quests.handler.ConstantSpawnHandler;
import org.lightning.digital.game.engines.quests.handler.HandlerResult;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.models.XMLQuest;
import org.lightning.digital.game.engines.quests.models.QuestActionType;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.QuestTemplate;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.quest.HandlerSideDrop;
import org.lightning.digital.game.model.templates.quest.InventoryItem;
import org.lightning.digital.game.model.templates.quest.QuestCategory;
import org.lightning.digital.game.model.templates.quest.QuestDrop;
import org.lightning.digital.game.model.templates.quest.QuestItems;
import org.lightning.digital.game.model.templates.quest.QuestNpc;
import org.lightning.digital.game.model.templates.rewards.BonusType;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_COMPLETED_LIST;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_LIST;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.GameEngine;

/**
 * @author WeRn
 */
public class QuestEngine implements GameEngine {

	private static final Logger log = LoggerFactory.getLogger(QuestEngine.class);
	private static final Map<Integer, QuestHandler> questHandlers = new HashMap<>();
	private Map<Integer, QuestNpc> questNpcs = new HashMap<>();
	private Map<Integer, List<Integer>> questItemRelated = new HashMap<>();
	private Map<Integer, List<Integer>> questItems = new HashMap<>();
	private Map<Race, List<Integer>> questOnLevelUp = new HashMap<>();
	private Map<ZoneName, List<Integer>> questOnEnterZone = new HashMap<>();
	private Map<ZoneName, List<Integer>> questOnLeaveZone = new HashMap<>();
	private Map<String, List<Integer>> questOnPassFlyingRings = new HashMap<>();
	private Map<Integer, List<Integer>> questOnMovieEnd = new HashMap<>();
	private Map<AbyssRankEnum, List<Integer>> questOnKillRanked = new HashMap<>();
	private Map<Integer, List<Integer>> questOnKillInWorld = new HashMap<>();
	private Map<Integer, List<Integer>> questOnUseSkill = new HashMap<>();
	private Map<Integer, DialogAction> dialogMap = new HashMap<>();
	private Map<Integer, Integer> questOnFailCraft = new HashMap<>();
	private Map<Integer, Set<Integer>> questOnEquipItem = new HashMap<>();
	private Map<Integer, List<Integer>> questCanAct = new HashMap<>();
	private Map<BonusType, List<Integer>> questOnBonusApply = new HashMap<>();
	private Map<String, List<Integer>> questOnKillInZone = new HashMap<>();
	private List<Integer> questHouseItems = new ArrayList<>();
	private List<Integer> questOnEnterZoneMissionEnd = new ArrayList<>();
	private List<Integer> questOnDie = new ArrayList<>();
	private List<Integer> questOnLogOut = new ArrayList<>();
	private List<Integer> questOnEnterWorld = new ArrayList<>();
	private List<Integer> questOnTimerEnd = new ArrayList<>();
	private List<Integer> onInvisibleTimerEnd = new ArrayList<>();
	private List<Integer> questOnDredgionReward = new ArrayList<>();
	private List<Integer> reachTarget = new ArrayList<>();
	private List<Integer> lostTarget = new ArrayList<>();
	private List<Integer> questOnEnterWindStream = new ArrayList<>();
	private List<Integer> questRideAction = new ArrayList<>();

	public static final QuestEngine getInstance() {
		return SingletonHolder.instance;
	}

	public boolean onDialog(QuestEnv env) {
		try {
			QuestHandler questHandler = null;
			if (env.getQuestId() != 0) {
				questHandler = getQuestHandlerByQuestId(env.getQuestId());
				if (questHandler != null)
					if (questHandler.onDialogEvent(env))
						return true;
					else {
						QuestTemplate qt = DataManager.QUEST_DATA.getQuestById(env.getQuestId());
						if (qt != null && qt.getCategory() == QuestCategory.CHALLENGE_TASK)
							PacketSendUtility.sendPacket(env.getPlayer(), new SM_SYSTEM_MESSAGE(1400855, 9));
					}
			}
			else {
				Npc npc = (Npc) env.getVisibleObject();
				for (int questId : getQuestNpc(npc == null ? 0 : npc.getNpcId()).getOnTalkEvent()) {
					questHandler = getQuestHandlerByQuestId(questId);
					if (questHandler != null) {
						env.setQuestId(questId);
						if (questHandler.onDialogEvent(env))
							return true;
					}
				}
				env.setQuestId(0);
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onDialog", ex);
			return false;
		}
		return false;
	}

	public boolean onKill(QuestEnv env) {
		try {
			Npc npc = (Npc) env.getVisibleObject();
			for (int questId : getQuestNpc(npc.getNpcId()).getOnKillEvent()) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questId);
				if (questHandler != null) {
					env.setQuestId(questId);
					questHandler.onKillEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onKill", ex);
			return false;
		}
		return true;
	}

	public boolean onAttack(QuestEnv env) {
		try {
			Npc npc = (Npc) env.getVisibleObject();
			for (int questId : getQuestNpc(npc.getNpcId()).getOnAttackEvent()) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questId);
				if (questHandler != null) {
					env.setQuestId(questId);
					questHandler.onAttackEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onAttack", ex);
			return false;
		}
		return true;
	}

	public List<QuestState> getQuestList(Player player) {
		List<QuestState> questList = new ArrayList<>();
		for (QuestState qs : player.getQuestStateList().getAllQuestState()) {
			if (qs.getStatus() == QuestStatus.NONE && qs.getCompleteCount() == 0) {
				continue;
			}
			if (qs.getStatus() != QuestStatus.COMPLETE && qs.getStatus() != QuestStatus.NONE) {
				questList.add(qs);
			}
		}
		return questList;
	}
	
	public void sendCompletedQuests(Player player) {
		try {
			boolean over1345 = false;
			List<QuestState> completeQuestList = new ArrayList<>();
			for (QuestState qs : player.getQuestStateList().getAllQuestState()) {
				if (qs.getStatus() == QuestStatus.NONE && qs.getCompleteCount() == 0) {
					continue;
				}
				if (qs.getCompleteCount() > 0) {
					completeQuestList.add(qs);
				}
				if (completeQuestList.size() < 1345) {
					continue;
				}
				List<QuestState> completedList = new ArrayList<>();
				completedList.addAll(completeQuestList);
				PacketSendUtility.sendPacket(player, new SM_QUEST_COMPLETED_LIST(0x01, false, completedList));
				completeQuestList.clear();
				over1345 = true;
			}
			PacketSendUtility.sendPacket(player, new SM_QUEST_COMPLETED_LIST(over1345 ? 0x101 : 0x01, true, completeQuestList));

		} catch (Exception ex) {
			log.error("QE: exception in sendCompletedQuests", ex);
		}
	}

	public void completeQuestSeparator(Player player, List<QuestState> questState) {
		try {
			List<QuestState> questList = new ArrayList<>();
			List<QuestState> completeQuestList = new ArrayList<>();
			boolean over1345 = false;
			for (QuestState qs : player.getQuestStateList().getAllQuestState()) {
				if (qs.getStatus() == QuestStatus.NONE && qs.getCompleteCount() == 0) {
					continue;
				}
				if (qs.getStatus() != QuestStatus.COMPLETE && qs.getStatus() != QuestStatus.NONE) {
					questList.add(qs);
				}
				if (qs.getCompleteCount() > 0) {
					completeQuestList.add(qs);
				}

				if (completeQuestList.size() < 1345) {
					continue;
				}

				List<QuestState> completeList = new ArrayList<>();
				completeList.addAll(completeQuestList);
				PacketSendUtility.sendPacket(player, new SM_QUEST_COMPLETED_LIST(0x01, false, completeList));
				completeQuestList.clear();
				over1345 = true;
			}
			PacketSendUtility.sendPacket(player, new SM_QUEST_COMPLETED_LIST(over1345 ? 0x101 : 0x01, true, completeQuestList));
			PacketSendUtility.sendPacket(player, new SM_QUEST_LIST(questList));
		} catch (Exception ex) {
			log.error("QE: exception in completeQuestSeparator", ex);
		}
	}

	public void onLvlUp(QuestEnv env) {
		try {
			Player player = env.getPlayer();
			List<Integer> raceQuestsOnLevelUp = getOrCreateOnLevelUpForRace(player.getRace());
			for (int index = 0; index < raceQuestsOnLevelUp.size(); index++) {
				QuestHandler questHandler = null;
				QuestState qs = player.getQuestStateList().getQuestState(raceQuestsOnLevelUp.get(index));
				if (qs == null || qs.getStatus() != QuestStatus.COMPLETE) {
					questHandler = getQuestHandlerByQuestId(raceQuestsOnLevelUp.get(index));
				}
				if (questHandler != null) {
					env.setQuestId(raceQuestsOnLevelUp.get(index));
					questHandler.onLvlUpEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onLvlUp", ex);
		}
	}

	public void onEnterZoneMissionEnd(QuestEnv env) {
		try {
			int result = questOnEnterZoneMissionEnd.indexOf(env.getQuestId());
			QuestHandler questHandler = null;
			if (result != -1) {
				questHandler = getQuestHandlerByQuestId(questOnEnterZoneMissionEnd.get(result));
			}
			if (questHandler != null) {
				env.setQuestId(questOnEnterZoneMissionEnd.get(result));
				questHandler.onZoneMissionEndEvent(env);
			}
		} catch (Exception ex) {
			log.error("QE: exception in onEnterZoneMissionEnd", ex);
		}
	}

	public void onDie(QuestEnv env) {
		try {
			for (int index = 0; index < questOnDie.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questOnDie.get(index));
				if (questHandler != null) {
					env.setQuestId(questOnDie.get(index));
					questHandler.onDieEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onDie", ex);
		}
	}

	public void onLogOut(QuestEnv env) {
		try {
			for (int index = 0; index < questOnLogOut.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questOnLogOut.get(index));
				if (questHandler != null) {
					env.setQuestId(questOnLogOut.get(index));
					questHandler.onLogOutEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onLogOut", ex);
		}
	}

	public void onNpcReachTarget(QuestEnv env) {
		try {
			for (int index = 0; index < reachTarget.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(reachTarget.get(index));
				if (questHandler != null) {
					env.setQuestId(reachTarget.get(index));
					questHandler.onNpcReachTargetEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onProtectEndEvent", ex);
		}
	}

	public void onNpcLostTarget(QuestEnv env) {
		try {
			for (int index = 0; index < lostTarget.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(lostTarget.get(index));
				if (questHandler != null) {
					env.setQuestId(lostTarget.get(index));
					questHandler.onNpcLostTargetEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onProtectFailEvent", ex);
		}
	}

	public void onPassFlyingRing(QuestEnv env, String FlyRing) {
		try {
			List<Integer> lists = getOnPassFlyingRingsQuests(FlyRing);
			for (int index = 0; index < lists.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(lists.get(index));
				if (questHandler != null) {
					env.setQuestId(lists.get(index));
					questHandler.onPassFlyingRingEvent(env, FlyRing);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onFlyRingPassEvent", ex);
		}
	}

	public void onEnterWorld(QuestEnv env) {
		try {
			for (int index = 0; index < questOnEnterWorld.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questOnEnterWorld.get(index));
				if (questHandler != null) {
					env.setQuestId(questOnEnterWorld.get(index));
					questHandler.onEnterWorldEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onEnterWorld", ex);
		}
	}

	public HandlerResult onItemUseEvent(QuestEnv env, Item item) {
		try {
			List<Integer> lists = getItemRelatedQuests(item.getItemTemplate().getTemplateId());
			for (int index = 0; index < lists.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(lists.get(index));
				if (questHandler != null) {
					env.setQuestId(lists.get(index));
					HandlerResult result = questHandler.onItemUseEvent(env, item);
					// allow other quests to process, the same item can be used not in one quest
					if (result != HandlerResult.UNKNOWN)
						return result;
				}
			}
			return HandlerResult.UNKNOWN;
		}
		catch (Exception ex) {
			log.error("QE: exception in onItemUseEvent", ex);
			return HandlerResult.FAILED;
		}
	}

	public void onHouseItemUseEvent(QuestEnv env) {
		try {
			for (int index = 0; index < questHouseItems.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questHouseItems.get(index));
				if (questHandler != null) {
					env.setQuestId(questHouseItems.get(index));
					questHandler.onHouseItemUseEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onHouseItemUseEvent", ex);
		}
	}

	public void onItemGet(QuestEnv env, int itemId) {
		if (questItems.containsKey(itemId)) {
			for (int i = 0; i < questItems.get(itemId).size(); i++) {
				int questId = questItems.get(itemId).get(i);
				QuestHandler questHandler = getQuestHandlerByQuestId(questId);
				if (questHandler != null) {
					env.setQuestId(questId);
					questHandler.onGetItemEvent(env);
				}
			}
		}
	}

	public boolean onKillRanked(QuestEnv env, AbyssRankEnum playerRank) {
		try {
			if (playerRank != null) {
				List<Integer> questList = getOnKillRankedQuests(playerRank);
				for (int index = 0; index < questList.size(); index++) {
					int id = questList.get(index);
					QuestHandler questHandler = getQuestHandlerByQuestId(id);
					if (questHandler != null) {
						env.setQuestId(id);
						questHandler.onKillRankedEvent(env);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onKillRanked", ex);
			return false;
		}
		return true;
	}

	public boolean onKillInWorld(QuestEnv env, int worldId) {
		try {
			if (questOnKillInWorld.containsKey(worldId)) {
				List<Integer> killInWorldQuests = questOnKillInWorld.get(worldId);
				for (int i = 0; i < killInWorldQuests.size(); i++) {
					QuestHandler questHandler = getQuestHandlerByQuestId(killInWorldQuests.get(i));
					if (questHandler != null) {
						env.setQuestId(killInWorldQuests.get(i));
						questHandler.onKillInWorldEvent(env);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onKillInWorld", ex);
			return false;
		}
		return true;
	}

	public boolean onKillInZone(QuestEnv env, String zoneName) {
		try {
			if (questOnKillInZone.containsKey(zoneName)) {
				List<Integer> killInZoneQuests = getOnKillInZoneQuests(zoneName);
				for (int i = 0; i < killInZoneQuests.size(); i++) {
					QuestHandler questHandler = getQuestHandlerByQuestId(killInZoneQuests.get(i));
					if (questHandler != null) {
						env.setQuestId(killInZoneQuests.get(i));
						questHandler.onKillInZoneEvent(env);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onKillInZone", ex);
			return false;
		}
		return true;
	}

	public boolean onEnterZone(QuestEnv env, ZoneName zoneName) {
		try {
			List<Integer> lists = getOnEnterZoneQuests(zoneName);
			for (int index = 0; index < lists.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(lists.get(index));
				if (questHandler != null) {
					env.setQuestId(lists.get(index));
					questHandler.onEnterZoneEvent(env, zoneName);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onEnterZone", ex);
			return false;
		}
		return true;
	}

	public boolean onLeaveZone(QuestEnv env, ZoneName zoneName) {
		try {
			if (questOnLeaveZone.containsKey(zoneName)) {
				List<Integer> leaveZoneList = questOnLeaveZone.get(zoneName);
				for (int i = 0; i < leaveZoneList.size(); i++) {
					QuestHandler questHandler = getQuestHandlerByQuestId(leaveZoneList.get(i));
					if (questHandler != null) {
						env.setQuestId(leaveZoneList.get(i));
						questHandler.onLeaveZoneEvent(env, zoneName);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onLeaveZone", ex);
			return false;
		}
		return true;
	}

	public boolean onMovieEnd(QuestEnv env, int movieId) {
		try {
			List<Integer> onMovieEndQuests = getOnMovieEndQuests(movieId);
			for (int index = 0; index < onMovieEndQuests.size(); index++) {
				env.setQuestId(onMovieEndQuests.get(index));
				QuestHandler questHandler = getQuestHandlerByQuestId(env.getQuestId());
				if (questHandler != null)
					if (questHandler.onMovieEndEvent(env, movieId))
						return true;
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onMovieEnd", ex);
		}
		return false;
	}

	public void onQuestTimerEnd(QuestEnv env) {
		for (int questId : questOnTimerEnd) {
			QuestHandler questHandler = getQuestHandlerByQuestId(questId);
			if (questHandler != null) {
				env.setQuestId(questId);
				questHandler.onQuestTimerEndEvent(env);
			}
		}
	}

	public void onInvisibleTimerEnd(QuestEnv env) {
		for (int questId : onInvisibleTimerEnd) {
			QuestHandler questHandler = getQuestHandlerByQuestId(questId);
			if (questHandler != null) {
				env.setQuestId(questId);
				questHandler.onInvisibleTimerEndEvent(env);
			}
		}
	}

	public boolean onUseSkill(QuestEnv env, int skillId) {
		try {
			if (questOnUseSkill.containsKey(skillId)) {
				List<Integer> quests = questOnUseSkill.get(skillId);
				for (int i = 0; i < quests.size(); i++) {
					QuestHandler questHandler = getQuestHandlerByQuestId(quests.get(i));
					if (questHandler != null) {
						env.setQuestId(quests.get(i));
						questHandler.onUseSkillEvent(env, skillId);
					}
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onUseSkill", ex);
			return false;
		}
		return true;
	}

	public void onFailCraft(QuestEnv env, int itemId) {
		if (questOnFailCraft.containsKey(itemId)) {
			int questId = questOnFailCraft.get(itemId);
			QuestHandler questHandler = getQuestHandlerByQuestId(questId);
			if (questHandler != null) {
				if (env.getPlayer().getInventory().getItemCountByItemId(itemId) == 0) {
					env.setQuestId(questId);
					questHandler.onFailCraftEvent(env, itemId);
				}
			}
		}
	}

	public void onEquipItem(QuestEnv env, int itemId) {
		if (questOnEquipItem.containsKey(itemId)) {
			Set<Integer> questIds = questOnEquipItem.get(itemId);
			for (int questId : questIds) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questId);
				if (questHandler != null) {
					env.setQuestId(questId);
					questHandler.onEquipItemEvent(env, itemId);
				}
			}
		}
	}

	public boolean onCanAct(final QuestEnv env, int templateId, final QuestActionType questActionType, final Object... objects) {
		if (questCanAct.containsKey(templateId)) {
			List<Integer> questIds = questCanAct.get(templateId);
			for (int id : questIds) {
				QuestHandler questHandler = getQuestHandlerByQuestId(id);
				if (questHandler != null) {
					env.setQuestId(id);
					if (questHandler.onCanAct(env, questActionType, objects))
						return true; // Abort for
				}
				return false;
			}
		}
		return false;
		
	}

	public void onDredgionReward(QuestEnv env) {
		for (int questId : questOnDredgionReward) {
			QuestHandler questHandler = getQuestHandlerByQuestId(questId);
			if (questHandler != null) {
				env.setQuestId(questId);
				questHandler.onDredgionRewardEvent(env);
			}
		}
	}

	public HandlerResult onBonusApplyEvent(QuestEnv env, BonusType bonusType, List<QuestItems> rewardItems) {
		try {
			List<Integer> lists = this.getOnBonusApplyQuests(bonusType);
			for (int index = 0; index < lists.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(lists.get(index));
				if (questHandler != null) {
					env.setQuestId(lists.get(index));
					return questHandler.onBonusApplyEvent(env, bonusType, rewardItems);
				}
			}
			return HandlerResult.UNKNOWN;
		}
		catch (Exception ex) {
			log.error("QE: exception in onBonusApply", ex);
			return HandlerResult.FAILED;
		}
	}

	public boolean onAddAggroList(QuestEnv env) {
		try {
			Npc npc = (Npc) env.getVisibleObject();
			for (int questId : getQuestNpc(npc.getNpcId()).getOnAddAggroListEvent()) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questId);
				if (questHandler != null) {
					env.setQuestId(questId);
					questHandler.onAddAggroListEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onAddAggroList", ex);
			return false;
		}
		return true;
	}

	public boolean onAtDistance(QuestEnv env) {
		QuestNpc questNpc = null;
		Npc npc = (Npc) env.getVisibleObject();
		if (!questNpcs.containsKey(npc.getNpcId())) {
			return false;
		}
		questNpc = getQuestNpc(npc.getNpcId());
		if (getQuestNpc(npc.getNpcId()).getOnDistanceEvent().size() == 0)
			return false;
		Player player = env.getPlayer();
		if (!MathUtil.isIn3dRange(npc, player, questNpc.getQuestRange()))
			return false;
		try {
			for (int questId : questNpc.getOnDistanceEvent()) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questId);
				if (questHandler != null) {
					env.setQuestId(questId);
					questHandler.onAtDistanceEvent(env);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onAtDistance", ex);
			return false;
		}
		return true;
	}

	public void onEnterWindStream(QuestEnv env, int loc) {
		try {
			for (int index = 0; index < questOnEnterWindStream.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questOnEnterWindStream.get(index));
				if (questHandler != null) {
					env.setQuestId(questOnEnterWindStream.get(index));
					questHandler.onEnterWindStreamEvent(env, loc);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in onWindStream", ex);
		}
	}

	public void rideAction(QuestEnv env, int itemId) {
		try {
			for (int index = 0; index < questRideAction.size(); index++) {
				QuestHandler questHandler = getQuestHandlerByQuestId(questRideAction.get(index));
				if (questHandler != null) {
					env.setQuestId(questRideAction.get(index));
					questHandler.rideAction(env, itemId);
				}
			}
		}
		catch (Exception ex) {
			log.error("QE: exception in rideAction", ex);
		}
	}

	public QuestNpc registerQuestNpc(int npcId) {
		if (!questNpcs.containsKey(npcId)) {
			questNpcs.put(npcId, new QuestNpc(npcId));
		}
		return questNpcs.get(npcId);
	}

	public QuestNpc registerQuestNpc(int npcId, int range) {
		if (!questNpcs.containsKey(npcId)) {
			questNpcs.put(npcId, new QuestNpc(npcId, range));
		}
		return questNpcs.get(npcId);
	}

	public void registerQuestItem(int itemId, int questId) {
		if (!questItemRelated.containsKey(itemId)) {
			List<Integer> itemRelatedQuests = new ArrayList<>();
			itemRelatedQuests.add(questId);
			questItemRelated.put(itemId, itemRelatedQuests);
		}
		else {
			questItemRelated.get(itemId).add(questId);
		}
	}

	public void registerQuestHouseItem(int questId) {
		if (!questHouseItems.contains(questId))
			questHouseItems.add(questId);
	}

	public void registerGetingItem(int itemId, int questId) {
		if (!questItems.containsKey(itemId)) {
			List<Integer> questItemsToReg = new ArrayList<>();
			questItemsToReg.add(questId);
			questItems.put(itemId, questItemsToReg);
		}
		else {
			questItems.get(itemId).add(questId);
		}
	}

	public void registerOnLevelUp(int questId) {
		QuestTemplate template = DataManager.QUEST_DATA.getQuestById(questId);
		Race racePermitted = template.getRacePermitted();
		List<Integer> quests = null;
		if (racePermitted == null) {
			quests = getOrCreateOnLevelUpForRace(Race.ASMODIANS);
			if (!quests.contains(questId))
				quests.add(questId);
			quests = getOrCreateOnLevelUpForRace(Race.ELYOS);
			if (!quests.contains(questId))
				quests.add(questId);
		}
		else {
			quests = getOrCreateOnLevelUpForRace(racePermitted);
			if (!quests.contains(questId))
				quests.add(questId);
		}
	}

	private List<Integer> getOrCreateOnLevelUpForRace(Race race) {
		List<Integer> quests = questOnLevelUp.get(race);
		if (quests == null) {
			quests = new ArrayList<>();
			questOnLevelUp.put(race, quests);
		}
		return quests;
	}

	public void registerOnEnterZoneMissionEnd(int questId) {
		if (!questOnEnterZoneMissionEnd.contains(questId))
			questOnEnterZoneMissionEnd.add(questId);
	}

	public void registerOnEnterWorld(int questId) {
		if (!questOnEnterWorld.contains(questId))
			questOnEnterWorld.add(questId);
	}

	public void registerOnDie(int questId) {
		if (!questOnDie.contains(questId))
			questOnDie.add(questId);
	}

	public void registerOnLogOut(int questId) {
		if (!questOnLogOut.contains(questId))
			questOnLogOut.add(questId);
	}

	public void registerOnEnterZone(ZoneName zoneName, int questId) {
		if (!questOnEnterZone.containsKey(zoneName)) {
			List<Integer> onEnterZoneQuests = new ArrayList<>();
			onEnterZoneQuests.add(questId);
			questOnEnterZone.put(zoneName, onEnterZoneQuests);
		}
		else {
			questOnEnterZone.get(zoneName).add(questId);
		}
	}

	public void registerOnKillInZone(String zone, int questId) {
		if (!questOnKillInZone.containsKey(zone)) {
			List<Integer> onKillInZoneQuests = new ArrayList<>();
			onKillInZoneQuests.add(questId);
			questOnKillInZone.put(zone, onKillInZoneQuests);
		}
		else {
			questOnKillInZone.get(zone).add(questId);
		}
	}

	public void registerOnLeaveZone(ZoneName zoneName, int questId) {
		if (!questOnLeaveZone.containsKey(zoneName)) {
			List<Integer> onLeaveZoneQuests = new ArrayList<>();
			onLeaveZoneQuests.add(questId);
			questOnLeaveZone.put(zoneName, onLeaveZoneQuests);
		}
		else {
			questOnLeaveZone.get(zoneName).add(questId);
		}
	}

	public void registerOnKillRanked(AbyssRankEnum playerRank, int questId) {
		for (int rank = playerRank.getId(); rank < 19; rank++) {
			if (!questOnKillRanked.containsKey(AbyssRankEnum.getRankById(rank))) {
				List<Integer> onKillRankedQuests = new ArrayList<>();
				onKillRankedQuests.add(questId);
				questOnKillRanked.put(AbyssRankEnum.getRankById(rank), onKillRankedQuests);
			}
			else {
				questOnKillRanked.get(AbyssRankEnum.getRankById(rank)).add(questId);
			}
		}
	}

	public void registerOnKillInWorld(int worldId, int questId) {
		if (!questOnKillInWorld.containsKey(worldId)) {
			List<Integer> killInWorldQuests = new ArrayList<>();
			killInWorldQuests.add(questId);
			questOnKillInWorld.put(worldId, killInWorldQuests);
		}
		else {
			questOnKillInWorld.get(worldId).add(questId);
		}
	}

	public void registerOnPassFlyingRings(String flyingRing, int questId) {
		if (!questOnPassFlyingRings.containsKey(flyingRing)) {
			List<Integer> onPassFlyingRingsQuests = new ArrayList<>();
			onPassFlyingRingsQuests.add(questId);
			questOnPassFlyingRings.put(flyingRing, onPassFlyingRingsQuests);
		}
		else {
			questOnPassFlyingRings.get(flyingRing).add(questId);
		}
	}

	public void registerOnMovieEndQuest(int moveId, int questId) {
		if (!questOnMovieEnd.containsKey(moveId)) {
			List<Integer> onMovieEndQuests = new ArrayList<>();
			onMovieEndQuests.add(questId);
			questOnMovieEnd.put(moveId, onMovieEndQuests);
		}
		else {
			questOnMovieEnd.get(moveId).add(questId);
		}
	}

	public void registerOnQuestTimerEnd(int questId) {
		if (!questOnTimerEnd.contains(questId))
			questOnTimerEnd.add(questId);
	}

	public void registerOnInvisibleTimerEnd(int questId) {
		if (!onInvisibleTimerEnd.contains(questId))
			onInvisibleTimerEnd.add(questId);
	}

	public void registerQuestSkill(int skillId, int questId) {
		if (!questOnUseSkill.containsKey(skillId)) {
			List<Integer> questSkills = new ArrayList<>();
			questSkills.add(questId);
			questOnUseSkill.put(skillId, questSkills);
		}
		else {
			questOnUseSkill.get(skillId).add(questId);
		}
	}

	public void registerOnFailCraft(int itemId, int questId) {
		if (!questOnFailCraft.containsKey(itemId)) {
			questOnFailCraft.put(itemId, questId);
		}
	}

	public void registerOnEquipItem(int itemId, int questId) {
		if (!questOnEquipItem.containsKey(itemId)) {
			Set<Integer> questIds = new HashSet<Integer>();
			questIds.add(questId);
			questOnEquipItem.put(itemId, questIds);
		}
		else {
			questOnEquipItem.get(itemId).add(questId);
		}
	}

	public boolean registerCanAct(int questId, int npcId) {
		NpcTemplate template = DataManager.NPC_DATA.getNpcTemplate(npcId);
		if (template == null) {
			log.warn("[QuestEngine] No such NPC template for " + npcId + " in Q" + questId);
			return false;
		}
		if ("quest_use_item".equals(template.getAi())) {
			registerCanAct(questId, template);
			return true;
		}
		return false;
	}

	private void registerCanAct(int questId, @Nonnull NpcTemplate template) {
		if (!questCanAct.containsKey(template.getTemplateId())) {
			List<Integer> questNpcs = new ArrayList<>();
			questNpcs.add(questId);
			questCanAct.put(template.getTemplateId(), questNpcs);
		}
		else {
			questCanAct.get(template.getTemplateId()).add(questId);
		}
	}

	public void registerOnDredgionReward(int questId) {
		if (!questOnDredgionReward.contains(questId)) {
			questOnDredgionReward.add(questId);
		}
	}

	public void registerOnBonusApply(int questId, BonusType bonusType) {
		if (!questOnBonusApply.containsKey(bonusType)) {
			List<Integer> onBonusApplyQuests = new ArrayList<>();
			onBonusApplyQuests.add(questId);
			questOnBonusApply.put(bonusType, onBonusApplyQuests);
		}
		else {
			questOnBonusApply.get(bonusType).add(questId);
		}
	}

	public void registerAddOnReachTargetEvent(int questId) {
		if (!reachTarget.contains(questId))
			reachTarget.add(questId);
	}

	public void registerAddOnLostTargetEvent(int questId) {
		if (!lostTarget.contains(questId))
			lostTarget.add(questId);
	}

	public void registerOnEnterWindStream(int questId) {
		if (!questOnEnterWindStream.contains(questId))
			questOnEnterWindStream.add(questId);
	}

	public void registerOnRide(int questId) {
		if (!questRideAction.contains(questId))
			questRideAction.add(questId);
	}

	private List<Integer> getOnBonusApplyQuests(BonusType bonusType) {
		if (questOnBonusApply.containsKey(bonusType)) {
			return questOnBonusApply.get(bonusType);
		}
		return new ArrayList<>();
	}

	public QuestNpc getQuestNpc(int npcId) {
		if (questNpcs.containsKey(npcId)) {
			return questNpcs.get(npcId);
		}
		return new QuestNpc(npcId);
	}

	public DialogAction getDialog(int dialogId) {
		if (dialogMap.containsKey(dialogId)) {
			return dialogMap.get(dialogId);
		}
		return null;
	}

	private List<Integer> getItemRelatedQuests(int itemId) {
		if (questItemRelated.containsKey(itemId)) {
			return questItemRelated.get(itemId);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnEnterZoneQuests(ZoneName zoneName) {
		if (questOnEnterZone.containsKey(zoneName)) {
			return questOnEnterZone.get(zoneName);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnKillRankedQuests(AbyssRankEnum playerRank) {
		if (questOnKillRanked.containsKey(playerRank)) {
			return questOnKillRanked.get(playerRank);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnPassFlyingRingsQuests(String flyingRing) {
		if (questOnPassFlyingRings.containsKey(flyingRing)) {
			return questOnPassFlyingRings.get(flyingRing);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnMovieEndQuests(int moveId) {
		if (questOnMovieEnd.containsKey(moveId)) {
			return questOnMovieEnd.get(moveId);
		}
		return new ArrayList<>();
	}

	private List<Integer> getOnKillInZoneQuests(String zoneName) {
		if (questOnKillInZone.containsKey(zoneName)) {
			return questOnKillInZone.get(zoneName);
		}
		return new ArrayList<>();
	}

	private QuestHandler getQuestHandlerByQuestId(int questId) {
		return questHandlers.get(questId);
	}

	public boolean isHaveHandler(int questId) {
		return questHandlers.containsKey(questId);
	}

	public void addQuestHandler(QuestHandler questHandler) {
		int questId = questHandler.getQuestId();
		if (questHandlers.containsKey(questId)) {
			log.warn("Duplicate quest: " + questId);
		}
		questHandlers.put(questId, questHandler);
		questHandler.register();
	}

	/** Add handler side drop (if not already in xml) */
	public void addHandlerSideQuestDrop(int questId, int npcId, int itemId, int amount, int chance) {
		HandlerSideDrop hsd = new HandlerSideDrop(questId, npcId, itemId, amount, chance);
		QuestService.addQuestDrop(hsd.getNpcId(), hsd);
	}

	public void addHandlerSideQuestDrop(int questId, int npcId, int itemId, int amount, int chance, int step) {
		HandlerSideDrop hsd = new HandlerSideDrop(questId, npcId, itemId, amount, chance, step);
		QuestService.addQuestDrop(hsd.getNpcId(), hsd);
	}

	/**
	 * Called by Spawn Engine to check missing spawns
	 * 
	 * @param id
	 * @param npcId
	 */
	public void onNotifyNpcSpawned(int questId, int npcId) {
		QuestHandler handler = questHandlers.get(questId);
		if (handler == null || !(handler instanceof ConstantSpawnHandler))
			return;
		ConstantSpawnHandler checker = (ConstantSpawnHandler) handler;
		Set<Integer> allNpcs = checker.getNpcIds();
		if (allNpcs == null)
			return;
		allNpcs.remove(npcId);
	}

	public void printMissingSpawns() {
		StringBuilder sb = new StringBuilder();
		for (QuestHandler handler : questHandlers.values()) {
			if (!(handler instanceof ConstantSpawnHandler))
				continue;
			Set<Integer> allNpcs = ((ConstantSpawnHandler) handler).getNpcIds();
			if (allNpcs == null || allNpcs.size() == 0)
				return;
			sb.append("Q" + handler.getQuestId() + ": ");
			for (Integer npcId : allNpcs)
				sb.append(Integer.toString(npcId) + "; ");
		}
		if (sb.length() > 0) {
			sb.insert(0, "Missing quest npcs:\n");
			log.warn(sb.toString());
		}
	}

	// Loading the QE on start up
	@Override
	public void load(CountDownLatch progressLatch) {
		try {
			log.info("Quest engine load started");
	
			QuestsData questData = DataManager.QUEST_DATA;
			for (QuestTemplate data : questData.getQuestsData()) {
				for (QuestDrop drop : data.getQuestDrop()) {
					drop.setQuestId(data.getId());
					QuestService.addQuestDrop(drop.getNpcId(), drop);
				}
				if (data.getInventoryItems() != null) {
					for (InventoryItem inventoryItem : data.getInventoryItems().getInventoryItem()) {
						ItemTemplate item = DataManager.ITEM_DATA.getItemTemplate(inventoryItem.getItemId());
						item.setQuestUpdateItem(true);
					}
				}
			}
	
			XMLQuests xmlQuests = DataManager.XML_QUESTS;
			for (XMLQuest xmlQuest : xmlQuests.getQuest())
				xmlQuest.register(this);
			log.info("Loaded " + questHandlers.size() + " quest handlers.");
	
	
			QuestsListener quests = new QuestsListener();
	
			for (Entry<Integer, Class<? extends QuestHandler>> i : quests.getQuestsHandlers().entrySet()) {
				if (questHandlers.containsKey(i.getKey())) {
					log.warn("Duplicate quest: " + i.getKey().toString());
				}
				QuestHandler handler = null;
				try {
					handler = i.getValue().newInstance();
				} catch (InstantiationException | IllegalAccessException e) {
					throw new Error(e.getMessage());
				}
				questHandlers.put(i.getKey(), handler);
				handler.register();
			}
	
			
			addMessageSendingTask();
			for (DialogAction d : DialogAction.values()) {
				dialogMap.put(d.id(), d);
			}
        } 
        catch (Exception e) {
            throw new GameServerError("Can't initialize quest handlers.", e);
        } 
        finally {
            if (progressLatch != null)
                progressLatch.countDown();
        }
	}

	private void addMessageSendingTask() {
		Calendar sendingDate = Calendar.getInstance();
		sendingDate.set(Calendar.AM_PM, Calendar.AM);
		sendingDate.set(Calendar.HOUR, 9);
		sendingDate.set(Calendar.MINUTE, 0);
		sendingDate.set(Calendar.SECOND, 0); // current date 09:00
		if (sendingDate.getTime().getTime() < System.currentTimeMillis()) {
			sendingDate.add(Calendar.HOUR, 24); // next day 09:00
		}
		ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			SM_SYSTEM_MESSAGE dailyMessage = new SM_SYSTEM_MESSAGE(1400854);
			SM_SYSTEM_MESSAGE weeklyMessage = new SM_SYSTEM_MESSAGE(1400856);
			for (Player player : World.getInstance().getAllPlayers()) {
				for (QuestState qs : player.getQuestStateList().getAllQuestState()) {
					if (qs != null && qs.canRepeat()) {
						QuestTemplate template = DataManager.QUEST_DATA.getQuestById(qs.getQuestId());
						if (template.isDaily()) {
							player.getController().updateNearbyQuests();
							PacketSendUtility.sendPacket(player, dailyMessage);
						}
						else if (template.isWeekly()) {
							player.getController().updateNearbyQuests();
							PacketSendUtility.sendPacket(player, weeklyMessage);
						}
					}
				}
				player.getNpcFactions().sendDailyQuest();
			}
		}, sendingDate.getTimeInMillis() - System.currentTimeMillis(), 1000 * 60 * 60 * 24);
	}

	// Clearing the QE on reload admin command
	@Override
	public void shutdown() {
		clear();
		log.info("Quests are shutdown...");
	}

	public void clear() {
		questNpcs.clear();
		questItemRelated.clear();
		questItems.clear();
		questHouseItems.clear();
		questOnLevelUp.clear();
		questOnEnterZoneMissionEnd.clear();
		questOnEnterWorld.clear();
		questOnDie.clear();
		questOnLogOut.clear();
		questOnEnterZone.clear();
		questOnLeaveZone.clear();
		questOnMovieEnd.clear();
		questOnTimerEnd.clear();
		onInvisibleTimerEnd.clear();
		questOnPassFlyingRings.clear();
		questOnKillRanked.clear();
		questOnKillInWorld.clear();
		questOnKillInZone.clear();
		questOnUseSkill.clear();
		questOnFailCraft.clear();
		questOnEquipItem.clear();
		questCanAct.clear();
		questOnDredgionReward.clear();
		questOnBonusApply.clear();
		reachTarget.clear();
		lostTarget.clear();
		questOnEnterWindStream.clear();
		questRideAction.clear();
		questHandlers.clear();
	}

	private static class SingletonHolder {

		protected static final QuestEngine instance = new QuestEngine();
	}

	@Override
	public int getSize() {
		// TODO Auto-generated method stub
		return 0;
	}

}
