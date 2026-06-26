/*
 *	This file is part of aion-lightning <aion-lightning.com>.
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
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.services.teleport.TeleportService2;

/**
 * @author Artur
 * @Reworked Majka
 */
@QuestID(14025)
public class _14025CookingUpDisasters extends QuestHandler {

	private final static int questId = 14025;
	private final static int[] npcs = { 203989, 203901, 204020 };
	private final static int[] mobs = { 211776, 217090, 232133 };

	public _14025CookingUpDisasters() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerOnEnterZoneMissionEnd(questId);
		qe.registerOnLevelUp(questId);
		qe.registerOnDie(questId);
		for (int npc : npcs)
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		for (int mob : mobs)
			qe.registerQuestNpc(mob).addOnKillEvent(questId);
	}

	@Override
	public boolean onZoneMissionEndEvent(QuestEnv env) {
		return defaultOnZoneMissionEndEvent(env);
	}

	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		return defaultOnLvlUpEvent(env, 14020);
	}

	@Override
	public boolean onKillEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START)
			return false;
		
		int var = qs.getQuestVarById(0);
		int targetId = env.getTargetId();
		
		switch(targetId) {
			case 211776:
			case 232133:
				int killVar1 = qs.getQuestVarById(1);
				if(var == 5 && killVar1 < 4) {
					qs.setQuestVarById(1, killVar1 + 1);
					updateQuestStatus(env);
					return true;
				}
				break;
			case 217090:
				int killVar2 = qs.getQuestVarById(2);
				if(var == 5 && killVar2 < 1) {
					qs.setQuestVarById(2, killVar2 + 1);
					updateQuestStatus(env);
					return true;
				}
		}
		return false;
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		final QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null)
			return false;

		int var = qs.getQuestVarById(0);
		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();

		if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 203901) // Telemachus
				if(dialog == DialogAction.USE_OBJECT) {
					return sendQuestDialog(env, 3057);
				}
				return sendQuestEndDialog(env);
		}
		else if (qs.getStatus() == QuestStatus.START) {
			if (targetId == 203989) // Tumblusen
			{
				switch (dialog) {
					case QUEST_SELECT:
						if (var == 0)
							return sendQuestDialog(env, 1011);
						else if (var == 1)
							return sendQuestDialog(env, 1352);
						else if(var == 4)
							return sendQuestDialog(env, 2034);
						else if(var == 5)
							return sendQuestDialog(env, 2716);
						break;
					case SELECT_ACTION_1013:
						if (var == 0)
							playQuestMovie(env, 183);
						break;
					case SETPRO1:
						if(var == 0)
							return defaultCloseDialog(env, var, var+1); // 1
						else
							return sendQuestDialog(env, 1352);
					case CHECK_USER_HAS_QUEST_ITEM:
						if (var == 1) {
							if (QuestService.collectItemCheck(env, true)) {
								changeQuestStep(env, var, var+1, false); // 2
								return sendQuestDialog(env, 1438);
							} else
								return sendQuestDialog(env, 1353);
						}
					case SETPRO2:
						if(var == 2)
							return defaultCloseDialog(env, var, var+1); // 3
					case SETPRO4:
						if(var == 4)
							return defaultCloseDialog(env, var, var+1); // 5
						break;
					case SETPRO6:
						if(var == 5) {
							changeQuestStep(env, 5, 6, true);
							return closeDialogWindow(env);
						}
				}
			} else if (targetId == 204020) { // Mabangtah
				switch (dialog) {
					case QUEST_SELECT:
						if(var == 3)
							return sendQuestDialog(env, 1693);
						if (var == 6)
							return sendQuestDialog(env, 2034);
						else if (var == 10)
							return sendQuestDialog(env, 3057);
						break;
					case SETPRO3:
						if (var == 3) {
							TeleportService2.teleportTo(player, 210020000, 1761.0742f, 907.1806f, 427.8147f, (byte) 47, TeleportAnimation.BEAM_ANIMATION);
							qs.setQuestVar(4);
							updateQuestStatus(env);
							return true;
						}
						break;
					case SETPRO7:
						return defaultCloseDialog(env, 10, 10, true, false); // reward
				}
			}
		}
		return false;
	}

	@Override
	public boolean onDieEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null)
			return false;

		int var = qs.getQuestVarById(0);

		if (qs.getStatus() == QuestStatus.START) {
			if (var >= 7 && var <= 10) {
				qs.setQuestVarById(0, 6); // 6
				updateQuestStatus(env);
				return true;
			}
		}
		return false;
	}
}
