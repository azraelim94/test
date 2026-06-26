/* This file is part of aion-lightning <aion-lightning.com>.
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

import org.lightning.digital.game.engines.quests.handler.HandlerResult;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;

@QuestID(18035)
public class _18035TreacherousBeritra extends QuestHandler 
{

	private final static int questId = 18035;

	public _18035TreacherousBeritra() 
	{
		super(questId);
	}

	@Override
	public void register() 
	{
		qe.registerQuestItem(182213483, questId);
		qe.registerQuestNpc(801037).addOnTalkEvent(questId);
		qe.registerQuestNpc(800527).addOnTalkEvent(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) 
	{
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		int targetId = env.getTargetId();

		if (qs == null || qs.getStatus() == QuestStatus.NONE) 
		{
			if (targetId == 0) 
			{ 
				switch (env.getDialog()) 
				{
					case QUEST_ACCEPT_SIMPLE:
						QuestService.startQuest(env);
						return sendQuestStartDialog(env);
				}
			}
		}
		else if (qs != null && qs.getStatus() == QuestStatus.START) 
		{
			switch (targetId) 
			{
				case 801037: 
				{
					switch (env.getDialog())
					{
						case QUEST_SELECT: 
						{
							return sendQuestDialog(env, 1352);
						}
						case SELECT_ACTION_1353: 
						{
							return sendQuestDialog(env, 1353);
						}
						case SETPRO1: 
						{
							return defaultCloseDialog(env, 0, 1);
						}
						case FINISH_DIALOG: 
						{
							return sendQuestSelectionDialog(env);
						}
					}
				}
				case 800527: 
				{
					switch (env.getDialog()) 
					{
						case QUEST_SELECT: 
						{
							return sendQuestDialog(env, 2375);
						}
						case SELECT_QUEST_REWARD: 
						{
							removeQuestItem(env, 182213483, 1);
							changeQuestStep(env, 1, 1, true);
							return sendQuestDialog(env, 5);
						}
					}

				}
			}
		}
		else if (qs.getStatus() == QuestStatus.REWARD) 
		{
			if (targetId == 800527) 
			{ 
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}

	@Override
	public HandlerResult onItemUseEvent(QuestEnv env, Item item) 
	{
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() == QuestStatus.NONE) 
		{
				return HandlerResult.fromBoolean(sendQuestDialog(env, 1011));
		}
		return HandlerResult.FAILED;
	}
}