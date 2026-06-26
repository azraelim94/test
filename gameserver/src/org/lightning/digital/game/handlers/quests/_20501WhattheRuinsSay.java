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
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;

/**
 * @Author Majka
 * @Description:
 * Meet with Bonat in Sky Fortress Insurgent Post.
 * Meet and talk with Nixie.
 * Go to Dreg Findspot.
 * Investigate the Crumbled Ruins.
 * Investigate the Destroyed Balaur Ruins nearby.
 * Look for the Intact Balaur Ruins.
 * Examine the Putrid Balaur Corpse.
 * Report back to Nixie.
 * 
 * Order: Centurion Bonat is looking for you. Go and see him.
 */
@QuestID(20501)
public class _20501WhattheRuinsSay extends QuestHandler {

	private final static int questId = 20501;
	private final static int workItemId = 182215637; // Enshar Ruins Piece

	public _20501WhattheRuinsSay() {
		super(questId);
	}

	@Override
	public void register() {
		// Bonat 804720
		// Nixie 804721
		// Crumbled Ruins 731538
		// Destroyed Balaur Ruins 731539
		// Intact Balaur Ruins 731540
		// Putrid Balaur Corpse 804722
		int[] npcs = { 731538, 731539, 731540, 804720, 804721, 804722 };
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
		qe.registerOnEnterZone(ZoneName.get("DF5_SENSORYAREA_Q20501A_206375_1_220080000"), questId); // Dreg Findspot zone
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
			case 804720: // Bonat
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 0) { // Step 0: Meet with Bonat in Sky Fortress Insurgent Post.
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1011);
						
						if (dialog == DialogAction.SETPRO1)
							return defaultCloseDialog(env, var, var+1);
					}
				}
				break;
			case 804721: // Nixie
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 1) { // Step 1: Meet and talk with Nixie.
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1352);
						
						if (dialog == DialogAction.SETPRO2)
							return defaultCloseDialog(env, var, var+1, workItemId, 1); // Gives item Ruins Location Map [ID: 182215598]
					}
				}
				
				if (qs.getStatus() == QuestStatus.REWARD) { // Step 7: Report back to Nixie.
					if (dialog == DialogAction.USE_OBJECT) {
						return sendQuestDialog(env, 10002);
					}
					
					return sendQuestEndDialog(env);
				}
				break;
			case 731538: // Crumbled Ruins
				if(var == 3) { // Step 3: Investigate the Crumbled Ruins.
					if (dialog == DialogAction.QUEST_SELECT)
						return sendQuestDialog(env, 2034);
					if (dialog == DialogAction.SETPRO4) {
						return defaultCloseDialog(env, var, var+1);
					}
				}
				break;
			case 731539: // Destroyed Balaur Ruins
				if(var == 4) { // Step 4: Investigate the Destroyed Balaur Ruins
					if (dialog == DialogAction.QUEST_SELECT)
						return sendQuestDialog(env, 2375);
					if (dialog == DialogAction.SETPRO5)
						return defaultCloseDialog(env, var, var+1);
				}
				break;
			case 731540: // Intact Balaur Ruins
				if(var == 5) { // Step 5: Look for the Intact Balaur Ruins.
					if (dialog == DialogAction.QUEST_SELECT)
						return sendQuestDialog(env, 2716);
					if (dialog == DialogAction.SETPRO6)
						return defaultCloseDialog(env, var, var+1);
				}
				break;
			case 804722: // Putrid Balaur Corpse.
				if(var == 6) { // Step 6: Examine the Putrid Balaur Corpse.
					if (dialog == DialogAction.QUEST_SELECT)
						return sendQuestDialog(env, 3057);
					if (dialog == DialogAction.SET_SUCCEED) {
						// Beritra Special Assassin [ID: 219935] is spawned
						Npc npc = (Npc) env.getVisibleObject();
						if (npc != null)
							QuestService.addNewSpawn(220080000, player.getInstanceId(), 219935, npc.getPosition().getX(), npc.getPosition().getY(), npc.getPosition().getZ(), npc.getPosition().getHeading());
						qs.setQuestVar(var+1);
						qs.setStatus(QuestStatus.REWARD);
						updateQuestStatus(env);
						return closeDialogWindow(env);
					}
				}
				break;
		}
		return false;
	}
	
	@Override
	public boolean onEnterZoneEvent(QuestEnv env, ZoneName zoneName) { // Step 2: Go to Dreg Findspot.

		if (zoneName == ZoneName.get("DF5_SENSORYAREA_Q20501A_206375_1_220080000")) {
			
			Player player = env.getPlayer();
			if (player == null) {
				return false;
			}

			QuestState qs = player.getQuestStateList().getQuestState(questId);
			if (qs != null && qs.getStatus() == QuestStatus.START) {
				int var = qs.getQuestVarById(0);

				if (var == 2) {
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
}