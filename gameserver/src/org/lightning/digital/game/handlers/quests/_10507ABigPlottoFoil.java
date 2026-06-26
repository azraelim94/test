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
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;

/**
 * @Author Majka
 * @Description
 * Talk with Aithria at Aequis Detachment Post.
 * Talk with Pluvis at Aequis Detachment Post.
 * Talk with Pruina at Aequis Detachment Post.
 * Talk with Ricoro at Aequis Detachment Post.
 * Talk with Aithria at Aequis Detachment Post.
 * Talk with Nostibas who has been dispatched to Wailing Dunes.
 * Create a diversion for the Beritra Frontier Units of the Beritra Legion. Eliminate Beritra Guards (5). Destroy Beritra Supplies Boxes (3)
 * Infiltrate Beritra Guard Captain's Tent.
 * Report back to Aithria at Aequis Detachment Post.
 * 
 * See Aithria and prepare for an all-out battle against Beritra.
 */
@QuestID(10507)
public class _10507ABigPlottoFoil extends QuestHandler {

	private final static int questId = 10507;

	public _10507ABigPlottoFoil() {
		super(questId);
	}

	@Override
	public void register() {
		// Aithria 804711
		// Pluvis 804712
		// Pruina 804713
		// Ricoro 804714
		// Nostibas 804715
		int[] npcs = { 804711, 804712, 804713, 804714, 804715 };
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
		
		// Beritra Guard 236264 236265
		// Beritra Supplies Box 702668
		int[] mobs = { 236264, 236265, 702668 };
		for (int mob : mobs) {
			qe.registerQuestNpc(mob).addOnKillEvent(questId);
		}
		qe.registerOnEnterZone(ZoneName.get("LF5_SENSORYAREA_Q10507_206366_2_210070000"), questId); // Beritra Guard Captain's Tent zone
		qe.registerOnLevelUp(questId);
		qe.registerOnEnterZoneMissionEnd(questId);
		qe.registerOnMovieEndQuest(993, questId);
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
		
		switch(targetId) {
			case 804711: // Aithria
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 0) { // Step 0: Talk with Aithria at Aequis Detachment Post.
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 1011);
						}

						if (dialog == DialogAction.SETPRO1) {
							return defaultCloseDialog(env, var, var+1);
						}
					}
					
					if(var == 4) { // Step 4: Talk with Aithria at Aequis Detachment Post.
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 2375);
						}

						if (dialog == DialogAction.SETPRO5) {
							return defaultCloseDialog(env, var, var+1);
						}
					}
				}
				
				if (qs.getStatus() == QuestStatus.REWARD) {
					if (dialog == DialogAction.USE_OBJECT) {
						return sendQuestDialog(env, 10002);
					}
					return sendQuestEndDialog(env);
				}
				break;
			case 804712: // Pluvis
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 1) { // Step 1: Talk with Pluvis at Aequis Detachment Post.
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 1352);
						}

						if (dialog == DialogAction.SETPRO2) {
							return defaultCloseDialog(env, var, var+1); // 1
						}
					}
				}
				break;
			case 804713: // Pruina
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 2) { // Step 2: Talk with Pruina at Aequis Detachment Post.
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 1693);
						}

						if (dialog == DialogAction.SETPRO3) {
							return defaultCloseDialog(env, var, var+1); // 1
						}
					}
				}
				break;
			case 804714: // Ricoro
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 3) { // Step 3: Talk with Ricoro at Aequis Detachment Post.
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 2034);
						}

						if (dialog == DialogAction.SETPRO4) {
							return defaultCloseDialog(env, var, var+1); // 1
						}
					}
				}
				break;
			case 804715: // Nostibas
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 5) { // Step 5: 
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 2716);
						}

						if (dialog == DialogAction.SETPRO6) {
							return defaultCloseDialog(env, var, var+1); // 1
						}
					}
				}
				break;
		}
		return false;
	}
	
	@Override
	public boolean onEnterZoneEvent(QuestEnv env, ZoneName zoneName) { // Step 7: Infiltrate Beritra Guard Captain's Tent.

		if (zoneName == ZoneName.get("LF5_SENSORYAREA_Q10507_206366_2_210070000")) {

			Player player = env.getPlayer();
			if (player == null) {
				return false;
			}

			QuestState qs = player.getQuestStateList().getQuestState(questId);
			if (qs != null && qs.getStatus() == QuestStatus.START) {
				int var = qs.getQuestVarById(0);

				if (var == 7) {
					qs.setQuestVar(var+1);
					qs.setStatus(QuestStatus.REWARD);
					updateQuestStatus(env);
					playQuestMovie(env, 993);
					player.getMoveController().abortMove();
				}
			}
			return true;
		}
		return false;
	}
	
	@Override
	public boolean onKillEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null)
			return false;

		int var = qs.getQuestVarById(0);
		int targetId = env.getTargetId();

		if (var == 6) { // Step 6: Eliminate Beritra Guards (5). Destroy Beritra Supplies Boxes (3)
			int varKill1 = qs.getQuestVarById(1); // Kill counter var 1
			int varKill2 = qs.getQuestVarById(2); // Kill counter var 2
			if(targetId == 702668 && varKill2 <= 2) { // Beritra Supplies Box
				qs.setQuestVarById(2, varKill2+1); // 1-3 with varNum 2
				updateQuestStatus(env);
			} else if((targetId == 236264 || targetId == 236265) && varKill1 <= 4) { // Beritra Guards
				qs.setQuestVarById(1, varKill1+1); // 1-5 with varNum 1
				updateQuestStatus(env);
			}

			if(varKill1 >= 4 && varKill2 >= 2) {
				qs.setQuestVar(var+1);
				updateQuestStatus(env);
			}
			return true;
		}
		return false;
	}
	
	@Override
	public boolean onMovieEndEvent(QuestEnv env, int movieId) {
		Player player = env.getPlayer();
		if (player == null) {
			return false;
		}

		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.REWARD) {
			float xPlayer = player.getPosition().getX();
			float yPlayer = player.getPosition().getY();
			float zPlayer = player.getPosition().getZ();
			QuestService.addNewSpawn(210070000, player.getInstanceId(), 236266, xPlayer + 2, yPlayer + 3, zPlayer, (byte) 73, 2);
		}
		return true;
	}
	
	@Override
	public boolean onZoneMissionEndEvent(QuestEnv env) {
		return defaultOnZoneMissionEndEvent(env);
	}

	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		return defaultOnLvlUpEvent(env, 10500);
	}
}
