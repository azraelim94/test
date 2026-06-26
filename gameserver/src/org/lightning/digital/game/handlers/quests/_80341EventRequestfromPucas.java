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
 * 
 * @author Ritsu
 */
@QuestID(80341)
public class _80341EventRequestfromPucas extends QuestHandler 
{

	private static final int questId = 80341;

	public _80341EventRequestfromPucas() 
	{
		super(questId);
	}

	@Override
	public void register() 
	{
		qe.registerQuestNpc(831717).addOnQuestStart(questId);
		qe.registerQuestNpc(831716).addOnQuestStart(questId);
		qe.registerQuestNpc(831715).addOnQuestStart(questId);
		qe.registerQuestNpc(831714).addOnQuestStart(questId);
		qe.registerQuestNpc(831713).addOnQuestStart(questId);
		qe.registerQuestNpc(831712).addOnQuestStart(questId);
		qe.registerQuestNpc(831711).addOnQuestStart(questId);
		qe.registerQuestNpc(831710).addOnQuestStart(questId);
		qe.registerQuestNpc(831709).addOnQuestStart(questId);
		qe.registerQuestNpc(831717).addOnTalkEvent(questId);
		qe.registerQuestNpc(831716).addOnTalkEvent(questId);
		qe.registerQuestNpc(831715).addOnTalkEvent(questId);
		qe.registerQuestNpc(831714).addOnTalkEvent(questId);
		qe.registerQuestNpc(831713).addOnTalkEvent(questId);
		qe.registerQuestNpc(831712).addOnTalkEvent(questId);
		qe.registerQuestNpc(831711).addOnTalkEvent(questId);
		qe.registerQuestNpc(831710).addOnTalkEvent(questId);
		qe.registerQuestNpc(831709).addOnTalkEvent(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();
		int targetId = env.getTargetId();

		if(qs == null || qs.getStatus() == QuestStatus.NONE)
		{
			if (targetId == 831717 || targetId == 831716 || targetId == 831715 || targetId == 831714 ||
				targetId == 831713 || targetId == 831712 || targetId == 831711 || targetId == 831710 ||
				targetId == 831709)  
			{
				if (dialog == DialogAction.QUEST_SELECT)
					return sendQuestDialog(env, 1011);
				else 
					return sendQuestStartDialog(env);
			}
		}

		if (qs == null)
			return false;
		else if (qs.getStatus() == QuestStatus.START) 
		{
			int var = qs.getQuestVarById(0);
			switch (targetId) 
			{
				case 831717:
				case 831716:
				case 831715:
				case 831714:
				case 831713:
				case 831712:
				case 831711:
				case 831710:
				case 831709:
				{
					switch (dialog) 
					{
						case QUEST_SELECT: 
						{
							if (var == 0) 
							{
								return sendQuestDialog(env, 2375);
							}
						}
						case SELECT_QUEST_REWARD: 
						{
							changeQuestStep(env, 0, 0, true);
							return sendQuestDialog(env, 5);
						}
					}
				}
			}
		}
		else if (qs.getStatus() == QuestStatus.REWARD)
		{
			if (targetId == 831717 || targetId == 831716 || targetId == 831715 || targetId == 831714 ||
				targetId == 831713 || targetId == 831712 || targetId == 831711 || targetId == 831710 ||
				targetId == 831709)  
			{
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}
}
