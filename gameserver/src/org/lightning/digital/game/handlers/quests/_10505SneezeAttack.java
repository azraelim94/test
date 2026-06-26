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
 * @Description
 * Talk with Averse at Erivale Territory Village.
 * Talk with Investigator Erinos who has been dispatched to Twilight Temple.
 * Gather the Balaur Maneuver Plans and talk with Erinos.
 * Talk with Erinos.
 * Read the Restored Balaur Maneuver Plans and find out what Beritra is up to.
 * Go to Erivale Territory Village and report back to Averse.
 * 
 * Help Averse uncover Beritra's plans and follow the Balaur's trail.
 */
@QuestID(10505)
public class _10505SneezeAttack extends QuestHandler {

	private final static int questId = 10505;
	private final static int workItemId = 182215612; // Restored Beritra's Plans

	public _10505SneezeAttack() {
		super(questId);
	}

	@Override
	public void register() {
		// Balaur Maneuver Plans 702672
		// Averse 804707
		// Erinos 804708
		int[] npcs = { 702672, 804707, 804708 };
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
		int[] items = { 182215609, 182215610, 182215611, 182215612 };
		for (int item : items) {
			qe.registerQuestItem(item, questId);
		}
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
			case 804707: // Averse
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 0) { // Step 0: Talk with Averse at Erivale Territory Village.
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 1011);
						}

						if (dialog == DialogAction.SETPRO1) {
							return defaultCloseDialog(env, var, var+1);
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
			case 804708: // Erinos
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 1) { // Step 1: Talk with Investigator Erinos who has been dispatched to Twilight Temple.
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 1352);
						}

						if (dialog == DialogAction.SETPRO2) {
							return defaultCloseDialog(env, var, var+1);
						}
					}
					
					if(var == 2) { // Step 2: Gather the Balaur Maneuver Plans and talk with Erinos. (Item check)
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 1693);
						}
						
						if (dialog == DialogAction.CHECK_USER_HAS_QUEST_ITEM) {
							if(QuestService.collectItemCheck(env, true)) {
								qs.setQuestVar(var+1);
								updateQuestStatus(env);
								return sendQuestDialog(env, 10000);
							}
							return sendQuestDialog(env, 10001);
						}
					}
					
					if(var == 3) { // Step 3: Talk with Erinos.
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 2034);
						}
						
						if (dialog == DialogAction.SETPRO4) {
							return defaultCloseDialog(env, var, var+1, workItemId, 1);
						}
					}
				}
				break;
			case 702672:
				if (dialog == DialogAction.USE_OBJECT && var == 2) { // Step 2: Gather the Balaur Maneuver Plans and talk with Erinos.
					return useQuestObject(env, var, var, false, 0);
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
			if(var == 4) { // Step 4: Read the Deciphered Balaur Document and find out what it says.
				playQuestMovie(env, 992);
				qs.setQuestVar(var+1);
				qs.setStatus(QuestStatus.REWARD);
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
