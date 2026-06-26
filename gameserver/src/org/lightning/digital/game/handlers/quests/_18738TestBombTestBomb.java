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

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.engines.quests.handler.HandlerResult;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @Author Majka
 */
@QuestID(18738)
public class _18738TestBombTestBomb extends QuestHandler {

	private final static int questId = 18738;
	private final static int questItemId = 164000342; // Improved Life Drain Bomb
	private final static List<Integer> startingNpcs = new ArrayList<>();

	static { // Abyso
		startingNpcs.add(206378);
		startingNpcs.add(206379);
		startingNpcs.add(206380);
	}

	public _18738TestBombTestBomb() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerQuestNpc(804965).addOnTalkEvent(questId); // Deamas
		for (int npc : startingNpcs)
			qe.registerQuestNpc(npc).addOnQuestStart(questId);
		qe.registerQuestItem(questItemId, questId);
	}
	
	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();
		int targetId = env.getTargetId();
		
		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
			if ( startingNpcs.contains(targetId)) { // Abiso
				if (dialog == DialogAction.QUEST_SELECT)
					return sendQuestDialog(env, 4762);
				return sendQuestStartDialog(env);
			}
		} else if (qs.getStatus() == QuestStatus.REWARD) {
			if(targetId == 804965) { // Deamas
				if (dialog == DialogAction.USE_OBJECT) {
					return sendQuestDialog(env, 10002);
				}
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}
	
	@Override
	public HandlerResult onItemUseEvent(final QuestEnv env, Item item) {
		int itemId = item.getItemId();
		if(itemId != questItemId)
			return HandlerResult.UNKNOWN;
		
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		
		if (qs != null && qs.getStatus() == QuestStatus.START) {
			if (player.getWorldId() == 300610000) {
				int var = qs.getQuestVarById(0);
				if (var == 0) {
					int var1 = qs.getQuestVarById(1);
					changeQuestStep(env, var1, var1+1, false, 1);
					
					if(var1 >= 9) {
						qs.setQuestVar(1);
						qs.setStatus(QuestStatus.REWARD);
						updateQuestStatus(env);
					}
					return HandlerResult.SUCCESS;
				}
			}
		}
		return HandlerResult.UNKNOWN;
	}
}
