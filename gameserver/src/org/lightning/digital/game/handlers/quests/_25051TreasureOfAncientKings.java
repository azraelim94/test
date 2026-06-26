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
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;

/**
 * @Author Majka
 */
@QuestID(25051)
public class _25051TreasureOfAncientKings extends QuestHandler {

	private final static int questId = 25051;

	public _25051TreasureOfAncientKings() {
		super(questId);
	}

	@Override
	public void register() {
		// Recluse's grave 731553
		// Recluse's relic 731554
		// Ancient King's treasure chest 731555
		// Soglo 804915
		// Rolef 804916
		// Zagmus 805160
		qe.registerQuestNpc(804915).addOnQuestStart(questId);
		int[] npcs = { 731553, 731554, 731555, 804915, 804916, 805160 };
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
		qe.registerOnInvisibleTimerEnd(questId);
		qe.registerOnLogOut(questId);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		final QuestState qs = player.getQuestStateList().getQuestState(questId);
		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();
		
		if (qs == null || qs.getStatus() == QuestStatus.NONE) {
			if (targetId == 804915) { // Soglo
				if (dialog == DialogAction.QUEST_SELECT)
					return sendQuestDialog(env, 4762);
				else
					return sendQuestStartDialog(env);
			}
		} else if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			
			switch(targetId) {
				case 731553: // Recluse's grave
					if(var == 0) {
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1011);

						if (dialog == DialogAction.SETPRO1) {
							// Spawn of Zagmus
							if(!qe.getQuestNpc(805160).isWasSpawned())
								QuestService.addNewSpawn(220080000, player.getInstanceId(), 805160, 2046.8f, 1588.8f, 348.4f, (byte) 90, 5);
							QuestService.invisibleTimerStart(env, 300);
							return defaultCloseDialog(env, var, var+1);
						}
					}
					break;
				case 805160: // Zagmus
					if(var == 1) {
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1352);

						if (dialog == DialogAction.SETPRO2)
							return defaultCloseDialog(env, var, var+1);
					}
					break;
				case 731554: // Recluse's relic
					if(var == 2) {
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 1693);

						if (dialog == DialogAction.SETPRO3)
							return defaultCloseDialog(env, var, var+1, 182215720, 1);
					}
					break;
				case 731555: // Ancient King's treasure chest
					if(var == 3) {
						if (dialog == DialogAction.QUEST_SELECT)
							return sendQuestDialog(env, 2034);

						if (dialog == DialogAction.SET_SUCCEED) {
							Npc npc = (Npc) env.getVisibleObject();
							if(npc != null)
								QuestService.addNewSpawn(220080000, player.getInstanceId(), 220031, npc.getPosition().getX() - 2, npc.getPosition().getY() + 2, npc.getPosition().getZ(), (byte) 10, 5);
							removeQuestItem(env, 182215720, 1);
							qs.setQuestVar(var+1);
							return defaultCloseDialog(env, var+1, var+1, true, false);
						}
					}
					break;
			}
		} else if (qs.getStatus() == QuestStatus.REWARD) {
			switch(targetId) {
				case 804916: // Rolef
					if (dialog == DialogAction.USE_OBJECT)
						return sendQuestDialog(env, 10002);
					
					return sendQuestEndDialog(env);
			}
		}
		return false;
	}
	
	@Override
	public boolean onLogOutEvent(QuestEnv env) {
		return RestoreQuestStep(env);
	}
	
	@Override
	public boolean onInvisibleTimerEndEvent(QuestEnv env) {
		return RestoreQuestStep(env);
	}
	
	private boolean RestoreQuestStep(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		
		if(qs == null)
			return false;
		
		int var = qs.getQuestVarById(0);
		if(var == 1) {
			qs.setQuestVar(var-1);
			updateQuestStatus(env);
		}
		return true;
	}
}