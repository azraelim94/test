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
@QuestID(80275)
public class _80275EventEmpiresPast extends QuestHandler 
{

	private static final int questId = 80275;

	public _80275EventEmpiresPast() 
	{
		super(questId);
	}

	@Override
	public void register() 
	{
		qe.registerQuestNpc(831117).addOnQuestStart(questId);
		qe.registerQuestNpc(831117).addOnTalkEvent(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) 
	{
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		DialogAction dialog = env.getDialog();
		int targetId = env.getTargetId();

		if (qs == null || qs.canRepeat()) 
		{
			if (targetId == 831117) 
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
				case 831117:
				{
					switch (dialog) 
					{
						case QUEST_SELECT: 
						{
							if (var == 0)
								return sendQuestDialog(env, 2375);
						}
						case SELECT_QUEST_REWARD:
						{
							changeQuestStep(env, 0, 0, true);
							return sendQuestDialog(env, 5);
						}
						case FINISH_DIALOG:
						{
							return sendQuestSelectionDialog(env);
						}
					}
				}
			}
		}
		else if (qs.getStatus() == QuestStatus.REWARD) 
		{
			if (targetId == 831117)
				return sendQuestEndDialog(env);
		}
		return false;
	}
}
