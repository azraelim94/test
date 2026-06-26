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

import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;

/**
 * @Author Majka
 * @Description:
 * Talk with Engrid.
 * Talk with Egzen.
 * Kill Aetheric Protection Dominators to get information and return to Egzen.
 * Go to the Aetheric Field Stone Findspot.
 * Talk with Engrid.
 * 
 * Order: Engrid is looking for you. Go see him.
 */
@QuestID(20503)
public class _20503AncientEvilPlans extends QuestHandler {

	private final static int questId = 20503;

	public _20503AncientEvilPlans() {
		super(questId);
	}

	@Override
	public void register() {
		// Engrid 804728
		// Egzen 805221
		int[] npcs = { 804728, 804729 };
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
		qe.registerOnEnterZone(ZoneName.get("DF5_SENSORYAREA_Q20503A_206394_8_220080000"), questId); // Aetheric Field Stone Findspot zone
		qe.registerOnMovieEndQuest(862, questId);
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
			case 804728:
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 0) { // Step 0: Talk with Engrid.
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1011);
						
						if (dialog == DialogAction.SETPRO1)
							return defaultCloseDialog(env, var, var+1);
					}
				}
				
				if (qs.getStatus() == QuestStatus.REWARD) {
					if (dialog == DialogAction.USE_OBJECT) {
						return sendQuestDialog(env, 10002);
					}
					
					return sendQuestEndDialog(env);
				}
				break;
			case 804729: // Egzen
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 1) { // Step 1: Talk with Egzen.
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1352);
						
						if (dialog == DialogAction.SETPRO2)
							return defaultCloseDialog(env, var, var+1);
					}
					
					if(var == 2) { // Step 2: Kill Aetheric Protection Dominators to get information and return to Egzen.
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1693);
						if (dialog == DialogAction.CHECK_USER_HAS_QUEST_ITEM) {
							long itemCount = player.getInventory().getItemCountByItemId(182215640); // Aetheric Token
							if(itemCount >= 1) {
								removeQuestItem(env, 182215640, itemCount);
								qs.setQuestVar(var+1);
								updateQuestStatus(env);
								return sendQuestDialog(env, 10000);
							} else {
								return sendQuestDialog(env, 10001);
							}
						}
					}
				}
				break;
		}
		return false;
	}
	
	@Override
	public boolean onEnterZoneEvent(QuestEnv env, ZoneName zoneName) {

		if (zoneName == ZoneName.get("DF5_SENSORYAREA_Q20503A_206394_8_220080000")) {
			
			Player player = env.getPlayer();
			if (player == null) {
				return false;
			}

			QuestState qs = player.getQuestStateList().getQuestState(questId);
			if (qs != null && qs.getStatus() == QuestStatus.START) {
				int var = qs.getQuestVarById(0);

				if (var == 3) { // Step 3: Go to the Aetheric Field Stone Findspot.
					playQuestMovie(env, 862);
					player.getMoveController().abortMove();
					qs.setStatus(QuestStatus.REWARD);
					qs.setQuestVar(var+1);
					updateQuestStatus(env);
				}
			}
			return true;
		}
		return false;
	}
	
	@Override
	public boolean onZoneMissionEndEvent(QuestEnv env) {
		return defaultOnZoneMissionEndEvent(env);
	}

	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		return defaultOnLvlUpEvent(env, 20500);
	}
	
	@Override
	public boolean onMovieEndEvent(QuestEnv env, int movieId) {
		Player player = env.getPlayer();
		if (player == null) {
			return false;
		}

		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.REWARD) {
			float xPlayer = player.getPosition().getX();
			float yPlayer = player.getPosition().getY();
			float zPlayer = player.getPosition().getZ();
			QuestService.addNewSpawn(220080000, player.getInstanceId(), 805221, xPlayer, yPlayer + 3, zPlayer, (byte) 0, 2); // Egzen
			QuestService.addNewSpawn(220080000, player.getInstanceId(), 804859, xPlayer + 1, yPlayer + 1, zPlayer, (byte) 20, 2); // Archon Shadowthrash
			QuestService.addNewSpawn(220080000, player.getInstanceId(), 804860, xPlayer + 3, yPlayer + 1, zPlayer, (byte) 60, 2); // Archon Shadowthrash
			QuestService.addNewSpawn(220080000, player.getInstanceId(), 804861, xPlayer + 2, yPlayer + 3, zPlayer, (byte) 73, 2); // Archon Shadowthrash
		}
		return true;
	}
}