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

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.instance.services.InstanceService;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.SystemMessageId;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @Author Majka
 */
@QuestID(20034)
public class _20034RescuetheReians extends QuestHandler {

	private final static int questId = 20034;
	// Rebirthing Chamber Exit	ID: 700706
	// Destroyed Gargoyle				ID: 730243
	// Ortiz										ID: 799295
	// Fjoelnir									ID: 799297
	// Anilmo										ID: 799341
	// Brainwashed Reian				ID: 799513 (var1)
	// Brainwashed Reian				ID: 799514 (var2)
	// Brainwashed Reian				ID: 799515 (var3)
	// Brainwashed Reian				ID: 799516 (var4)
	private final static int[] npcs = { 730243, 799295, 799297, 799341, 799513, 799514, 799515, 799516};

	public _20034RescuetheReians() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerOnDie(questId);
		qe.registerOnLogOut(questId);
		qe.registerOnLevelUp(questId);
		qe.registerQuestNpc(216592).addOnKillEvent(questId);
		qe.registerOnMovieEndQuest(442, questId);
		qe.registerOnEnterWorld(questId);
		qe.registerOnEnterZoneMissionEnd(questId);
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
	}

	@Override
	public boolean onEnterWorldEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			if (var == 2) {
				if (player.getWorldId() == 300150000) {
					qs.setQuestVar(3);
					updateQuestStatus(env);
				}
			} else if(var > 2 && var < 6) {
				if (player.getWorldId() != 300150000) {
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(SystemMessageId.QUEST_FAILED_$1, DataManager.QUEST_DATA.getQuestById(questId).getName()));
					qs.setQuestVar(2);
					updateQuestStatus(env);
				}
			} else if (var == 6) {
				if (player.getWorldId() == 220070000) {
					qs.setQuestVar(7);
					qs.setStatus(QuestStatus.REWARD);
					updateQuestStatus(env);
				}
			}
		}
		return false;
	}

	@Override
	public boolean onDieEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START) {
			return false;
		}
		int var = qs.getQuestVars().getQuestVars();
		if (var >= 3 && var < 6) {
			qs.setQuestVar(2);
			updateQuestStatus(env);
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(SystemMessageId.QUEST_FAILED_$1, DataManager.QUEST_DATA.getQuestById(questId).getName()));
		}

		return false;
	}

	@Override
	public boolean onLogOutEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			if (var >= 3 && var < 6) {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(SystemMessageId.QUEST_FAILED_$1, DataManager.QUEST_DATA.getQuestById(questId).getName()));
			}
		}
		return false;
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		final Player player = env.getPlayer();
		final QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null) {
			return false;
		}
		int var = qs.getQuestVarById(0);
		//int var1 = qs.getQuestVarById(1);
		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();
		
		Npc npc = (Npc) player.getTarget();
		if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 799295) { //Ortiz
				if (dialog == DialogAction.USE_OBJECT) {
					return sendQuestDialog(env, 10002);
				}
				return sendQuestEndDialog(env);
			}
			return false;
		} else if (qs.getStatus() != QuestStatus.START) {
			return false;
		}
		if (targetId == 799297) { //Fjoelnir
			switch (dialog) {
				case QUEST_SELECT:
					if (var == 0) {
						return sendQuestDialog(env, 1011);
					}
				case SETPRO1:
					giveQuestItem(env, 182215630, 1);
					return defaultCloseDialog(env, 0, 1); // 1

			}
		} else if (targetId == 799295) { //Ortiz
			switch (dialog) {
				case QUEST_SELECT:
					if (var == 1) {
						return sendQuestDialog(env, 1352);
					}
				case SETPRO2:
					removeQuestItem(env, 182215630, 1);
					giveQuestItem(env, 182215595, 1);
					return defaultCloseDialog(env, 1, 2); // 2
			}
		} else if (targetId == 730243) { // Destroyed Gargoyle
			switch (dialog) {
				case USE_OBJECT:
					if (var == 2) {
						return sendQuestDialog(env, 1693);
					}
				case SETPRO3:
					if (var == 2) {
						removeQuestItem(env, 182215595, 1);
						WorldMapInstance newInstance = InstanceService.getNextAvailableInstance(300150000);
						InstanceService.registerPlayerWithInstance(newInstance, player);
						TeleportService2.teleportTo(player, 300150000, newInstance.getInstanceId(), 561.8651f, 221.91483f, 134.53333f, (byte) 90, TeleportAnimation.BEAM_ANIMATION);
						return true;
					}
			}
		} else if (targetId == 799513 || targetId == 799514 || targetId == 799515 || targetId == 799516) {
			switch (dialog) {
				case QUEST_SELECT:
					if (var == 3) {
						int var1 = qs.getQuestVarById(1);
						int var2 = qs.getQuestVarById(2);
						int var3 = qs.getQuestVarById(3);
						int var4 = qs.getQuestVarById(4);

						if (var1 < 1 && targetId == 799513) {
							qs.setQuestVarById(1, 1);
							var1 = qs.getQuestVarById(1);
						} else if (var2 < 1 && targetId == 799514) {
							qs.setQuestVarById(2, 1);
							var2 = qs.getQuestVarById(2);
						} else if (var3 < 1 && targetId == 799515) {
							qs.setQuestVarById(3, 1);
							var3 = qs.getQuestVarById(3);
						} else if (var4 < 1 && targetId == 799516) {
							qs.setQuestVarById(4, 1);
							var4 = qs.getQuestVarById(4);
						}
						updateQuestStatus(env);
						
						if(var1 * var2 * var3 * var4 == 1) { // All Reians are free
							playQuestMovie(env, 442);
							qs.setQuestVar(4);
							updateQuestStatus(env);
						}
						npc.getController().onDelete();
						return closeDialogWindow(env);
					}
			}
			return sendQuestSelectionDialog(env);
		} else if (targetId == 799341) { // Anilmo
			switch (dialog) {
				case QUEST_SELECT:
					if (var == 5) {
						return sendQuestDialog(env, 2716);
					}
					break;
				case SETPRO6:
					changeQuestStep(env, 5, 6, false);//6
					npc.getController().onDelete();
					return closeDialogWindow(env);
			}
		}
		return false;
	}

	@Override
	public boolean onKillEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START) {
			return false;
		}
		int targetId = env.getTargetId();
		int var = qs.getQuestVarById(0);
		if (targetId == 216592) {
			if (var == 4) {
				QuestService.addNewSpawn(300150000, player.getInstanceId(), 799341, 561.8763f, 192.25128f, 135.88919f, (byte) 30);
				qs.setQuestVarById(0, var + 1);
				updateQuestStatus(env);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean onMovieEndEvent(QuestEnv env, int movieId) {
		if (movieId != 442) {
			return false;
		}
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START || qs.getQuestVars().getQuestVars() != 4) {
			return false;
		}
		QuestService.addNewSpawn(300150000, player.getInstanceId(), 216592, (float) 561.8763, (float) 192.25128, (float) 135.88919, (byte) 30);
		return true;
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
