/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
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

/**
 * @author Nephis and quest helper team
 */
@QuestID(1371)
public class _1371FlowersForIsson extends QuestHandler {

	private final static int questId = 1371;

	public _1371FlowersForIsson() {
		super(questId);
	}

	@Override
	public void register() {

		qe.registerQuestNpc(203949).addOnQuestStart(questId);
		qe.registerQuestNpc(203949).addOnTalkEvent(questId);
		qe.registerQuestNpc(730039).addOnTalkEvent(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		int targetId = 0;
		if (env.getVisibleObject() instanceof Npc)
			targetId = ((Npc) env.getVisibleObject()).getNpcId();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		long itemCount = 0;
		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
			if (targetId == 203949) {
				if (env.getDialog() == DialogAction.QUEST_SELECT)
					return sendQuestDialog(env, 1011);
				else
					return sendQuestStartDialog(env);
			}
		}
		else if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			if (targetId == 203949) {
				switch (env.getDialog()) {
					case QUEST_SELECT:
						if (var == 0) {
							return sendQuestDialog(env, 1352);
						}
						break;
					case CHECK_USER_HAS_QUEST_ITEM:
						if (var == 0)
							itemCount = player.getInventory().getItemCountByItemId(152000601);
						if (itemCount > 4) {
							return sendQuestDialog(env, 1353);
						}
						else {
							return sendQuestDialog(env, 1438);
						}
					case SETPRO1: {
						removeQuestItem(env, 152000601, 5);
						qs.setQuestVar(2);
						updateQuestStatus(env);
						return sendQuestSelectionDialog(env);
					}
				}
			}
			else if (targetId == 730039) {
				if (qs != null && qs.getStatus() == QuestStatus.START) {
					return useQuestObject(env, 2, 2, true, false); // reward
				}
			}
		}
		else if (qs != null && qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 203949) {
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}
}
