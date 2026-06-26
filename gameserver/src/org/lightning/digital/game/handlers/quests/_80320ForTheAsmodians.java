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
package org.lightning.digital.game.handlers.quests;

import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author Enomine modified by Artur
 */
@QuestID(80320)
public class _80320ForTheAsmodians extends QuestHandler {
	
	private final static int questId = 80320;
	private final static int[] npc_ids = { 831427 };
	
	public _80320ForTheAsmodians() {
		super(questId);
	}
	
	@Override
	public void register() {
		qe.registerQuestNpc(831427).addOnQuestStart(questId);
		for (int npc_id : npc_ids)
			qe.registerQuestNpc(npc_id).addOnTalkEvent(questId);
	}
	
	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();
		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
			if (targetId == 831427) {
				if (dialog == DialogAction.QUEST_SELECT) {
					return sendQuestDialog(env, 1011);
				}
				else {
					return sendQuestStartDialog(env);
				}
			}
		}
		
		if (qs == null)
			return false;
		
		else if (qs.getStatus() == QuestStatus.START) {
			switch (targetId) {
				case 831427:
					switch(dialog) {
					case QUEST_SELECT:
						return sendQuestDialog(env, 1011);
					case ASK_QUEST_ACCEPT:
						return sendQuestDialog(env, 4);
					case QUEST_ACCEPT_1:
						qs.setQuestVar(1);
						updateQuestStatus(env);
						return closeDialogWindow(env);
					}
			}
			if(player.getInventory().getItemCountByItemId(182215303) > 11) {
				qs.setStatus(QuestStatus.REWARD);
				updateQuestStatus(env);				
			}
		}
		else if (qs.getStatus() == QuestStatus.REWARD) {
			if(targetId == 831427) {
				switch(dialog){
				case QUEST_SELECT:
					return sendQuestDialog(env, 2375);
				case SELECT_QUEST_REWARD:
					return sendQuestDialog(env, 5);
				default: 
					return sendQuestEndDialog(env);
				}
			}
		}
		return false;
	}
}
