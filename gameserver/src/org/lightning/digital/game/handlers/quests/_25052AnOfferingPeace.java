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
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;

/**
 * @Author Majka
 */
@QuestID(25052)
public class _25052AnOfferingPeace extends QuestHandler {

	private final static int questId = 25052;

	public _25052AnOfferingPeace() {
		super(questId);
	}

	@Override
	public void register() {
		// Sea Jotun's treasure 731561
		// Redelf 804913
		// Soglo 804915
		qe.registerQuestNpc(804913).addOnQuestStart(questId);
		int[] npcs = { 731561, 804913, 804915 };
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		final QuestState qs = player.getQuestStateList().getQuestState(questId);
		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();
		
		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
			if (targetId == 804913) { // Redelf
				if (dialog == DialogAction.QUEST_SELECT)
					return sendQuestDialog(env, 4762);
				else
					return sendQuestStartDialog(env);
			}
		} else if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			
			switch(targetId) {
				case 731561: // Sea Jotun's treasure
					if(var == 0) {
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1011);

						if (dialog == DialogAction.SET_SUCCEED) {
							Npc npc = (Npc) env.getVisibleObject();
							if(npc != null)
								QuestService.addNewSpawn(220080000, player.getInstanceId(), 220032, npc.getPosition().getX(), npc.getPosition().getY(), npc.getPosition().getZ(), (byte) 10, 5);
							giveQuestItem(env, 182215721, 1);
							qs.setQuestVar(var+1);
							return defaultCloseDialog(env, var+1, var+1, true, false);
						}
					}
			}
		} else if (qs.getStatus() == QuestStatus.REWARD) {
			switch(targetId) {
				case 804915: // Soglo
					if (dialog == DialogAction.USE_OBJECT)
						return sendQuestDialog(env, 10002);
					
					removeQuestItem(env, 182215721, 1);
					return sendQuestEndDialog(env);
			}
		}
		return false;
	}
}