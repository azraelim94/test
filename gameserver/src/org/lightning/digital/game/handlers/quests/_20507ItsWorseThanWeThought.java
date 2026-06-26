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
 * Talk with Xard.
 * Talk with Theodoricus.
 * Talk with Daruku.
 * Look for Bakorn at the entrance of the Uncharted Cave.
 * Investigate the Uncharted Cave.
 * Report to Xard.
 * 
 * Order: Governor Xard is looking for you. Go and see him.
 */
@QuestID(20507)
public class _20507ItsWorseThanWeThought extends QuestHandler {

	private final static int questId = 20507;

	public _20507ItsWorseThanWeThought() {
		super(questId);
	}

	@Override
	public void register() {
		// Xard 804738
		// Theodoricus 804739
		// Daruku 804740
		// Bakorn 804741
		int[] npcs = { 804738, 804739, 804740, 804741 };
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
		qe.registerOnEnterZone(ZoneName.get("DF5_SENSORYAREA_Q20507A_206377_9_220080000"), questId); // Uncharted Cave zone
		qe.registerOnEnterZoneMissionEnd(questId);
		qe.registerOnLevelUp(questId);
		qe.registerOnMovieEndQuest(864, questId);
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
			case 804738: // Xard
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 0) { // Step 0: Talk with Xard.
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
			case 804739: // Theodoricus
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 1) { // Step 1: Talk with Theodoricus.
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1352);
						
						if (dialog == DialogAction.SETPRO2)
							return defaultCloseDialog(env, var, var+1);
					}
				}
				break;
			case 804740: // Daruku
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 2) { // Step 2: Talk with Daruku.
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1693);
						
						if (dialog == DialogAction.SETPRO3)
							return defaultCloseDialog(env, var, var+1);
					}
				}
				break;
			case 804741: // Bakorn
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 3) { // Step 3: Talk with Bakorn.
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 2034);
						
						if (dialog == DialogAction.SETPRO4)
							return defaultCloseDialog(env, var, var+1);
					}
				}
				break;
		}
		return false;
	}
	
	@Override
	public boolean onEnterZoneEvent(QuestEnv env, ZoneName zoneName) {

		if (zoneName == ZoneName.get("DF5_SENSORYAREA_Q20507A_206377_9_220080000")) {
			
			Player player = env.getPlayer();
			if (player == null) {
				return false;
			}

			QuestState qs = player.getQuestStateList().getQuestState(questId);
			if (qs != null && qs.getStatus() == QuestStatus.START) {
				int var = qs.getQuestVarById(0);

				if (var == 4) { // Step 4: Investigate the Uncharted Cave.
					qs.setStatus(QuestStatus.REWARD);
					qs.setQuestVar(var+1);
					updateQuestStatus(env);
					playQuestMovie(env, 864);
					player.getMoveController().abortMove();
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
			QuestService.addNewSpawn(220080000, player.getInstanceId(), 219954, xPlayer + 3, yPlayer + 1, zPlayer, (byte) 60, 5);
			QuestService.addNewSpawn(220080000, player.getInstanceId(), 219955, xPlayer + 2, yPlayer + 3, zPlayer, (byte) 73, 5);
		}
		return true;
	}
}