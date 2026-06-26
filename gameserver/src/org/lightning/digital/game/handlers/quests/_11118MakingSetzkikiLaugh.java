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

/**
 * @author Luzien
 */
@QuestID(11118)
public class _11118MakingSetzkikiLaugh extends QuestHandler {

   private final static int questId = 11118;
   private final static int[] npc_ids = {798985, 798963, 798986};

   public _11118MakingSetzkikiLaugh() {
	  super(questId);
   }

   @Override
   public void register() {
	  qe.registerQuestNpc(798985).addOnQuestStart(questId);
	  for (int npc_id : npc_ids) {
		 qe.registerQuestNpc(npc_id).addOnTalkEvent(questId);
	  }
   }

   @Override
   public boolean onDialogEvent(QuestEnv env) {
	  if (sendQuestNoneDialog(env, 798985, 4762))
		 return true;
	  QuestState qs = env.getPlayer().getQuestStateList().getQuestState(questId);
	  if (qs == null)
		 return false;
	  int targetId = env.getTargetId();
	  int var = qs.getQuestVarById(0);
	  if (qs.getStatus() == QuestStatus.START) {
		 if (targetId == 798963) {
			switch (env.getDialog()) {
			   case QUEST_SELECT:
				  if (var == 0)
					 return sendQuestDialog(env, 1011);
				  else if (var == 1)
					 return sendQuestDialog(env, 1352);
			   case SETPRO1:
				  return defaultCloseDialog(env, 0, 1);
			   case CHECK_USER_HAS_QUEST_ITEM:
				  return checkQuestItems(env, 1, 2, false, 10000, 10001, 182206795, 1);
			}
		 }
		 else if (targetId == 798984) {
			switch (env.getDialog()) {
			   case QUEST_SELECT:
				  if (var == 2)
					 return sendQuestDialog(env, 2034);
			   case SET_SUCCEED:
				  return defaultCloseDialog(env, 2, 3, true, false);
			}
		 }
	  }
	  return sendQuestRewardDialog(env, 798985, 10002);
   }
}
