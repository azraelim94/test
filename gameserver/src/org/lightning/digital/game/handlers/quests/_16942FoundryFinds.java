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
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @Author Majka
 */
@QuestID(16942)
public class _16942FoundryFinds extends QuestHandler {

	private final static int questId = 16942;

	public _16942FoundryFinds() {
		super(questId);
	}

	@Override
	public void register() {
		// Eljer 802350
		// Ketesivius 206361
		qe.registerQuestNpc(802350).addOnQuestStart(questId);
		int[] npcs = { 802350, 206361 };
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
			if (targetId == 802350) { // Eljer
				if (dialog == DialogAction.QUEST_SELECT)
					return sendQuestDialog(env, 4762);
				else
					return sendQuestStartDialog(env);
			}
		} else if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			
			switch(targetId) {
				case 802350: // Eljer
					if(var == 1) {
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1352);

						if (dialog == DialogAction.CHECK_USER_HAS_QUEST_ITEM) {
							if(checkItemExistence(env, 182215786, 3, false) && checkItemExistence(env, 182215788, 1, false)) {
								return sendQuestDialog(env, 10000);
							} else {
								return sendQuestDialog(env, 10001);
							}
						}
						
						if (dialog == DialogAction.SELECT_QUEST_REWARD) {
							removeQuestItem(env, 182215786, 3);
							removeQuestItem(env, 182215788, 1);
							qs.setQuestVar(var+1);
							return defaultCloseDialog(env, var+1, var+1, true, false);
						}
					}
					break;
				case 206361: // Ketesivius
					if(var == 0) {
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1011);

						if (dialog == DialogAction.SETPRO1) {
							return defaultCloseDialog(env, var, var+1);
						}
					}
				break;
			}
		} else if (qs.getStatus() == QuestStatus.REWARD) {
			switch(targetId) {
				case 802350: // Eljer
					return sendQuestEndDialog(env);
			}
		}
		return false;
	}
}