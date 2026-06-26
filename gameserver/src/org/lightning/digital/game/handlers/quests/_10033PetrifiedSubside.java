/*
 * This file is part of Aion Lightning <aion-lightning.org>.
 *
 *  Aion Lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Aion Lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Aion Lightning.  If not, see <http://www.gnu.org/licenses/>.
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
 * @Author Majka
 */
@QuestID(10033)
public class _10033PetrifiedSubside extends QuestHandler {

	private final static int questId = 10033;
	// Pomponia										ID: 798970
	// Sulla											ID: 798975
	// Philon											ID: 798981
	// Western Petrified Mass			ID: 730226
	// Eastern Petrified Mass			ID: 730227
	// Southern Petrified Mass		ID: 730228
	private final static int[] npcs = {798970, 798975, 798981, 730226, 730227, 730228};

	public _10033PetrifiedSubside() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerOnEnterZoneMissionEnd(questId);
		qe.registerOnLevelUp(questId);
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
	}

	@Override
	public boolean onDialogEvent(final QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null) {
			return false;
		}
		DialogAction dialog = env.getDialog();
		int var = qs.getQuestVarById(0);
		int targetId = env.getTargetId();
		if (qs.getStatus() == QuestStatus.START) {
			switch (targetId) {
				case 798970: // Pomponia
					switch (dialog) {
						case QUEST_SELECT: {
							if (var == 0) {
								return sendQuestDialog(env, 1011);
							}
						}
						case SETPRO1: {
							return defaultCloseDialog(env, 0, 1);
						}
						default:
							break;
					}
					break;
				case 798975: // Sulla
					switch (dialog) {
						case QUEST_SELECT:
							if (var == 1) {
								return sendQuestDialog(env, 1352);
							} else if (var == 6) {
								return sendQuestDialog(env, 3057);
							}
							break;
						case SETPRO2:
							return defaultCloseDialog(env, 1, 2);
						case SET_SUCCEED:
							if(var == 6) {
								removeQuestItem(env, 182215625, 1);
								qs.setQuestVar(var+1); // 11
								qs.setStatus(QuestStatus.REWARD);
								updateQuestStatus(env);
								return closeDialogWindow(env);
							}
					}
					break;
				case 798981: // Philon
					switch (dialog) {
						case QUEST_SELECT: {
							if (var == 2) {
								return sendQuestDialog(env, 1693);
							}
						}
						case SETPRO3: {
							giveQuestItem(env, 182215622, 1);
							return defaultCloseDialog(env, 2, 3);
						}
						default:
							break;
					}
					break;
				case 730226: // Western Petrified Mass
					if (var == 3) {
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 2034);
						}
						
						if (dialog == DialogAction.SETPRO4) {
							removeQuestItem(env, 182215622, 1);
							giveQuestItem(env, 182215623, 1);
							return defaultCloseDialog(env, var, var+1);
						}
					}
					break;
				case 730227: // Eastern Petrified Mass
					if (var == 4) {
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 2375);
						}
						
						if (dialog == DialogAction.SETPRO5) {
							removeQuestItem(env, 182215623, 1);
							giveQuestItem(env, 182215624, 1);
							return defaultCloseDialog(env, var, var+1);
						}
					}
					break;
				case 730228: // Southern Petrified Mass
					if (var == 5) {
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 2716);
						}
						
						if (dialog == DialogAction.SETPRO6)  {
							removeQuestItem(env, 182215624, 1);
							giveQuestItem(env, 182215625, 1);
							return defaultCloseDialog(env, var, var+1);
						}
					}
					break;
			}
		} else if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 798970) { // Pomponia
				if (env.getDialog() == DialogAction.USE_OBJECT) {
					return sendQuestDialog(env, 10002);
				}
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}

	@Override
	public boolean onZoneMissionEndEvent(QuestEnv env) {
		return defaultOnZoneMissionEndEvent(env);
	}

	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		return defaultOnLvlUpEvent(env);
	}
}
