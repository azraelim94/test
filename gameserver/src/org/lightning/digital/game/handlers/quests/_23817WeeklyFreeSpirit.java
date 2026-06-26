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
@QuestID(23817)
public class _23817WeeklyFreeSpirit extends QuestHandler 
{

	private static final int questId = 23817;

	public _23817WeeklyFreeSpirit()
	{
		super(questId);
	}

	@Override
	public void register() 
	{
		qe.registerQuestNpc(804590).addOnQuestStart(questId);
		qe.registerQuestNpc(804590).addOnTalkEvent(questId);
		qe.registerQuestNpc(804594).addOnTalkEvent(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env)
	{
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();
		int targetId = env.getTargetId();

		if(qs == null || qs.getStatus() == QuestStatus.NONE || qs.canRepeat())
		{
			if (targetId == 804590) 
			{		
				switch (dialog)
				{
					case QUEST_SELECT:
						return sendQuestDialog(env, 4762);
					case QUEST_ACCEPT_SIMPLE:
							return sendQuestStartDialog(env);
				}
			}
		}
		else if (qs.getStatus() == QuestStatus.START)
		{
			int var = qs.getQuestVarById(0);
			switch (targetId)
			{
				case 804594: 
				{
					switch (dialog)
					{
						case QUEST_SELECT: 
						{
							if (var == 0) 
								return sendQuestDialog(env, 1011);
						}
						case SET_SUCCEED:
						{
							return defaultCloseDialog(env, 0, 0, true, false);
						}
					}
				}

			}
		}
		else if (qs.getStatus() == QuestStatus.REWARD) 
		{
			if (targetId == 804590) 
				switch (dialog)
				{
					case USE_OBJECT: 
					{
						return sendQuestDialog(env, 10002);
					}
					case SELECT_QUEST_REWARD: 
					{
						return sendQuestDialog(env, 5);
					}
					default:
						return sendQuestEndDialog(env);
				}
		}
		return false;
	}
}
