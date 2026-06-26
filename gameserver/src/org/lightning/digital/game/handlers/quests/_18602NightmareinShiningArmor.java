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

import org.lightning.digital.game.engines.instance.services.InstanceService;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author Gigi
 * @Modified Majka
 */
@QuestID(18602)
public class _18602NightmareinShiningArmor extends QuestHandler {

	private final static int questId = 18602;
	// Raninia						205229
	// Maga's Potions			730308
	// Robstin's Corpse		700939
	private final static int[] npc_ids = { 205229, 730308, 700939 };

	public _18602NightmareinShiningArmor() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerOnEnterWorld(questId);
		qe.registerOnDie(questId);
		for (int npc_id : npc_ids)
			qe.registerQuestNpc(npc_id).addOnTalkEvent(questId);
		qe.registerQuestNpc(205229).addOnQuestStart(questId);
		qe.registerQuestNpc(217005).addOnKillEvent(questId); // Shadow Judge Kaliga
		qe.registerOnMovieEndQuest(454, questId);
	}
	
	@Override
	public boolean onEnterWorldEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.START) {
			if (player.getWorldId() != 300230000) {
				int var = qs.getQuestVarById(0);
				if (var > 0) {
					changeQuestStep(env, var, 0, false);
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public boolean onDieEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			if (var > 0) {
				changeQuestStep(env, var, 0, false);
				return true;
			}
		}
		return false;
	}

	
	@Override
	public boolean onKillEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.START) {
			return defaultOnKillEvent(env, 217005, 3, true); // Shadow Judge Kaliga
		}
		return false;
	}
	
	@Override
	public boolean onMovieEndEvent(QuestEnv env, int movieId) {
		if (movieId != 454)
			return false;
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START)
			return false;
		changeQuestStep(env, 1, 2, false);
		return true;
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		int targetId = env.getTargetId();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		
		if (qs == null || qs.getStatus() == QuestStatus.NONE || qs.canRepeat()) {
			if (targetId == 205229) {
				if (env.getDialog() == DialogAction.QUEST_SELECT) {
					return sendQuestDialog(env, 4762);
				}
				else {
					return sendQuestStartDialog(env);
				}
			}
		}
		else if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			if (targetId == 205229) {
				if (env.getDialog() == DialogAction.QUEST_SELECT) {
					return sendQuestDialog(env, 1011);
				}
				else if (env.getDialog() == DialogAction.SETPRO1) {
					WorldMapInstance newInstance = InstanceService.getNextAvailableInstance(300230000);
					InstanceService.registerPlayerWithInstance(newInstance, player);
					TeleportService2.teleportTo(player, 300230000, newInstance.getInstanceId(), 244.98566f, 244.14162f, 189.52058f, (byte) 30, TeleportAnimation.BEAM_ANIMATION);
					changeQuestStep(env, 0, 1, false); // 1
					return closeDialogWindow(env);
				}
			} else if (targetId == 730308) {
				if (env.getDialog() == DialogAction.USE_OBJECT) {
					if (var == 1) {
						return sendQuestDialog(env, 1352);
					}
				} else if (env.getDialog() == DialogAction.SELECT_ACTION_1353) {
					return sendQuestDialog(env, 1353);
				} else if (env.getDialog() == DialogAction.SETPRO2) {
					
					// Check item
					if(var == 1) {
						if(checkItemExistence(env, 185000109, 1, true)) { // Hisen's key
							changeQuestStep(env, 1, 2, false); // 2
							TeleportService2.teleportTo(player, 300230000, 687.56116f, 681.68225f, 200.28648f, (byte) 30, TeleportAnimation.BEAM_ANIMATION);
							return closeDialogWindow(env);
						} else {
							return sendQuestDialog(env, 10001);
						}
					} else {
						TeleportService2.teleportTo(player, 300230000, 687.56116f, 681.68225f, 200.28648f, (byte) 30, TeleportAnimation.BEAM_ANIMATION);
						return closeDialogWindow(env);
					}
				}
			} else if (targetId == 700939) {
				if (env.getDialog() == DialogAction.USE_OBJECT) {
					if (var == 2) {
						return sendQuestDialog(env, 1693);
					}
				} else if (env.getDialog() == DialogAction.SETPRO3) {
					if (!player.getEffectController().hasAbnormalEffect(19288)) {
						SkillEngine.getInstance().applyEffectDirectly(19288, player, player, 0); // Rage of Kromede
					}
					return defaultCloseDialog(env, 2, 3);
				}
			}
		} else if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 205229) {
				if(env.getDialog() == DialogAction.USE_OBJECT) {
					return sendQuestDialog(env, 10002);
				}
				return sendQuestEndDialog(env);
			}
		}
		return false;
	}
}
