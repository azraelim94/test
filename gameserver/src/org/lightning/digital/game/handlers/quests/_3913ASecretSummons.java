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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique. If not, see <http://www.gnu.org/licenses/>.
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
 * @author Akiro
 */
@QuestID(3913)
public class _3913ASecretSummons extends QuestHandler {

	private final static int questId = 3913;

	public _3913ASecretSummons() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerQuestNpc(203725).addOnQuestStart(questId);
		qe.registerQuestNpc(203725).addOnTalkEvent(questId);
		qe.registerQuestNpc(203752).addOnTalkEvent(questId);
		qe.registerQuestNpc(204656).addOnTalkEvent(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		int targetId = env.getTargetId();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();
		
		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
		if (targetId == 203725) {
				switch (dialog) {
					case QUEST_SELECT:
					return sendQuestDialog(env, 1011);
					case ASK_QUEST_ACCEPT:
						return sendQuestDialog(env, 4);
					case QUEST_ACCEPT_1:
					return sendQuestStartDialog(env);
					case QUEST_REFUSE_1:
						return sendQuestEndDialog(env, 1003);
					case QUEST_REFUSE_2:
						return sendQuestEndDialog(env, 1004);
			}
		}
		}
		else if (qs.getStatus() == QuestStatus.START) {
			if (targetId == 203752) {
				switch (dialog) {
					case QUEST_SELECT:
						return sendQuestDialog(env, 1352);
					case SELECT_ACTION_1353:
						return sendQuestDialog(env, 1353);
					case SELECT_ACTION_1354:
						return sendQuestDialog(env, 1354);
					case SELECT_ACTION_1355:
						return sendQuestDialog(env, 1355);
					case SETPRO1:
						return defaultCloseDialog(env, 0, 1);
				}
			}
			else if (targetId == 204656) {
			   switch (dialog) {
				  case QUEST_SELECT:
					return sendQuestDialog(env, 2375);
				  case SELECT_QUEST_REWARD:
					return defaultCloseDialog(env, 1, 2, true, true);
				}
			}
		}
		else if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 204656) {
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}
}