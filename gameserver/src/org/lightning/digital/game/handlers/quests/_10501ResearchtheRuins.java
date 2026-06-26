/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.quests;

import org.lightning.digital.game.engines.quests.handler.HandlerResult;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @Author Majka
 * @Description:
 * Talk with Mosphera at the Aequis First Hold.
 * Use the Ruins Location Map to find the first location.
 * Examine the Collapsed Ruins.
 * Use the Ruins Location Map to find the second location.
 * Examine the Ancient Balaur Corpse.
 * Use the Ruins Location Map to find the third location.
 * Obtain the Token of Balaur and take it to Mosphera.
 * 
 * Help Mosphera investigate the secret of the suspicious ruins.
 */
@QuestID(10501)
public class _10501ResearchtheRuins extends QuestHandler {

	private final static int questId = 10501;
	private final static int workItemId = 182215598; // Ruins Location Map

	public _10501ResearchtheRuins() {
		super(questId);
	}

	@Override
	public void register() {
		// Mosphera 804700
		// Ancient Balaur Corpse 731535
		// Collapsed Ruins 731536
		int[] npcs = { 804700, 731535, 731536 };
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
		qe.registerQuestItem(workItemId, questId);
		qe.registerOnEnterZoneMissionEnd(questId);
		qe.registerOnLevelUp(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		final QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null)
			return false;

		int var = qs.getQuestVarById(0);
		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();
		
		switch(targetId) {
			case 804700: // Mosphera
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 0) { // Step 0: Talk with Mosphera at the Aequis First Hold.
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1011);
						
						if (dialog == DialogAction.SETPRO1)
							return defaultCloseDialog(env, var, var+1, workItemId, 1); // Gives item Ruins Location Map [ID: 182215598]
					}
					
					if(var == 6) { // Step 6: Obtain the Token of Balaur and take it to Mosphera.
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 3057);
						
						// @ToCheck: is Cygnea Aetheric Field Stone [ID: 702760] related with mission?
						if (dialog == DialogAction.CHECK_USER_HAS_QUEST_ITEM) {
							long itemCount = player.getInventory().getItemCountByItemId(182215599);
							if(itemCount > 0) {
								removeQuestItem(env, 182215599, itemCount);
								qs.setStatus(QuestStatus.REWARD);
								updateQuestStatus(env);
								return sendQuestDialog(env, 10000);
							} else {
								return sendQuestDialog(env, 10001);
							}
						}
					}
				}
				if (qs.getStatus() == QuestStatus.REWARD) {
					if (dialog == DialogAction.USE_OBJECT) {
						return sendQuestDialog(env, 10002);
					}
					
					return sendQuestEndDialog(env);
				}
				break;
			case 731535: // Ancient Balaur Corpse
				if(var == 4) { // Step 4: Examine the Ancient Balaur Corpse.
					if (dialog == DialogAction.QUEST_SELECT)
						return sendQuestDialog(env, 2375);
					if (dialog == DialogAction.SETPRO5) {
						// Beritra Raider [ID: 236250] is spawned for 10 minutes
						QuestService.addNewSpawn(210070000, player.getInstanceId(), 236250, (float) 2067.6863, (float) 386.52222, (float) 565.7099, (byte) 70, 10);
						return defaultCloseDialog(env, var, var+1);
					}
				}
				break;
			case 731536: // Collapsed Ruins
				if(var == 2) { // Step 2: Examine the Collapsed Ruins
					if (dialog == DialogAction.QUEST_SELECT)
						return sendQuestDialog(env, 1693);
					if (dialog == DialogAction.SETPRO3)
						return defaultCloseDialog(env, var, var+1);
				}
				break;
		}
		return false;
	}
	
	@Override
	public HandlerResult onItemUseEvent(final QuestEnv env, Item item) {
		final Player player = env.getPlayer();
		final QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null)
			return HandlerResult.UNKNOWN;
		
		final int id = item.getItemTemplate().getTemplateId();
		if (id != workItemId)
			return HandlerResult.UNKNOWN;
	
		final int itemObjId = item.getObjectId();
		PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), itemObjId, id, 1000, 0, 0), true);
		ThreadPoolManager.getInstance().schedule(() -> {
			PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), itemObjId, id, 0, 1, 0), true);
			int var = qs.getQuestVarById(0);
			// Step 1: Use the Ruins Location Map to find the first location
			// Step 3: Use the Ruins Location Map to find the second location
			// Step 5: Use the Ruins Location Map to find the third location
			if(var == 1 || var == 3 || var == 5) {
				qs.setQuestVar(var+1);
				updateQuestStatus(env);
			}
		}, 1000);
		return HandlerResult.SUCCESS;
	}
	
	@Override
	public boolean onZoneMissionEndEvent(QuestEnv env) {
		return defaultOnZoneMissionEndEvent(env);
	}

	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		return defaultOnLvlUpEvent(env, 10500);
	}
}