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
 * @author zhkchi
 */
@QuestID(1948)
public class _1948WheresVindachinerk extends QuestHandler {

	private static final int questId = 1948;

	public _1948WheresVindachinerk() {
		super(questId);
	}

	@Override
	public void register() {
		int[] npcs = { 798012, 798004, 798132, 279006 };
		qe.registerQuestNpc(798012).addOnQuestStart(questId);
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();
		QuestState qs = player.getQuestStateList().getQuestState(questId);

		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
			if (targetId == 798012) {
				if (dialog == DialogAction.QUEST_SELECT) {
					return sendQuestDialog(env, 1011);
				}
				else {
					return sendQuestStartDialog(env);
				}
			}
		}
		else if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			switch (targetId) {
				case 798004: {
					switch (dialog) {
						case QUEST_SELECT: {
							if (var == 0) {
								return sendQuestDialog(env, 1352);
							}
						}
						case SELECT_ACTION_1353: {
							playQuestMovie(env, 0);
							return sendQuestDialog(env, 1353);
						}
						case SETPRO1: {
							return defaultCloseDialog(env, 0, 1);
						}
					}
				}
				case 798132: {
					switch(dialog) {
						case QUEST_SELECT:
							if(var == 1)
								return sendQuestDialog(env, 1693);
						   break;
						case SELECT_ACTION_1694:	
							return sendQuestDialog(env, 1694);
						case SETPRO2:
							changeQuestStep(env, 1, 2, false);
							return defaultCloseDialog(env, 2, 3, true, false);						
					}
				}
			}
		}
		else if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 279006) {
				if (dialog == DialogAction.USE_OBJECT) {
					return sendQuestDialog(env, 2375);
				}
				else {
					return sendQuestEndDialog(env);
				}
			}
		}
		return false;
	}
}
