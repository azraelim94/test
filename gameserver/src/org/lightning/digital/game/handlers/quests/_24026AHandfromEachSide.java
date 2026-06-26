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

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.engines.ai.AbstractAI;
import org.lightning.digital.game.engines.ai.models.AIState;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * Talk with Aegir (204301). Meet Taisan (204403). Pass through Morheim Abyss Gate and talk with Kargate (204423).
 * Protect Kargate from the Balaur: <spawnpos: 254.21326, 256.9302, 226.6418, 93>. Draconute Scout (280818), Crusader
 * (211624), Chandala Scaleguard (213578), Chandala Fangblade (213579). Speak to Kargate. Report back to Aegir.
 * 
 * @author Ritsu
 */
@QuestID(24026)
public class _24026AHandfromEachSide extends QuestHandler {

	private final static int questId = 24026;
	private final static int[] npcIds = { 204301, 204403, 204432 };
	private final static int[] mobIds = { 280818, 211624, 213578, 213579 };

	public _24026AHandfromEachSide() {
		super(questId);
	}

	@Override
	public void register() {
		qe.registerOnEnterZoneMissionEnd(questId);
		qe.registerOnLevelUp(questId);
		for (int mob : mobIds)
			qe.registerQuestNpc(mob).addOnKillEvent(questId);
		qe.registerOnQuestTimerEnd(questId);
		qe.registerOnDie(questId);
		for (int npcId : npcIds)
			qe.registerQuestNpc(npcId).addOnTalkEvent(questId);
	}

	@Override
	public boolean onZoneMissionEndEvent(QuestEnv env) {
		int[] quests = { 24025, 24024, 24023, 24022, 24021, 24020 };
		return defaultOnZoneMissionEndEvent(env, quests);
	}

	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		int[] quests = { 24025, 24024, 24023, 24022, 24021, 24020 };
		return defaultOnLvlUpEvent(env, quests, false);
	}

	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null)
			return false;
		int var = qs.getQuestVarById(0);
		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();

		if (qs.getStatus() == QuestStatus.REWARD) {
			if (targetId == 204301) { // Aegir
				if (dialog == DialogAction.USE_OBJECT)
					return sendQuestDialog(env, 2375);
				else
					return sendQuestEndDialog(env);
			}
		}
		else if (qs.getStatus() == QuestStatus.START) {
			switch (targetId) {
				case 204301: { // Aegir
					switch (dialog) {
						case QUEST_SELECT:
							if (var == 0)
								return sendQuestDialog(env, 1011);
						case SETPRO1:
							return defaultCloseDialog(env, 0, 1); // 1
					}
					break;
				}
				case 204403: { // Taisan
					switch (dialog) {
						case QUEST_SELECT:
							if (var == 1)
								return sendQuestDialog(env, 1352);
						case SETPRO2:
							TeleportService2.teleportTo(player, 220020000, 1, 3025.127f, 869.893f, 363.0f, (byte) 15, TeleportAnimation.BEAM_ANIMATION);
							return defaultCloseDialog(env, 1, 2); // 2
					}
					break;
				}
				case 204432: { // Kargate
					switch (dialog) {
						case QUEST_SELECT:
							if (var == 2)
								return sendQuestDialog(env, 1693);
							else if (var == 4)
								return sendQuestDialog(env, 2034);
						case SETPRO3: {
							boolean areSpawned = false;
							if (player.isInGroup2()) {
								PlayerGroup playerGroup = player.getPlayerGroup2();
								for (Player p : playerGroup.getMembers()) {
									QuestState qs1 = p.getQuestStateList().getQuestState(questId);
									if (qs1 != null && qs1.getStatus() == QuestStatus.START && qs1.getQuestVarById(0) == 3) {
										areSpawned = true;
									}
								}
							}
							if (!areSpawned) {
								List<Npc> mobs = new ArrayList<Npc>();
								// Crusader (2)
								mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 211624, 254.21326f,
									256.9302f, 226.6418f, (byte) 93));
								mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 211624, 254.21326f,
									256.9302f, 226.6418f, (byte) 93));
								// Draconute Scout (2)
								mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 280818, 254.21326f,
									256.9302f, 226.6418f, (byte) 93));
								mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 280818, 254.21326f,
									256.9302f, 226.6418f, (byte) 93));

								for (Npc mob : mobs) {
									mob.setTarget(player);
									((AbstractAI) mob.getAi2()).setStateIfNot(AIState.WALKING);
									mob.setState(1);
									mob.getMoveController().moveToTargetObject();
									PacketSendUtility.broadcastPacket(mob, new SM_EMOTION(mob, EmotionType.START_EMOTE2, 0, mob.getObjectId()));
								}
							}
							QuestService.questTimerStart(env, 240); // 4 minutes
							return defaultCloseDialog(env, 2, 3); // 3
						}
						case SETPRO4:
							if (var == 4) {
								TeleportService2.teleportTo(player, 220020000, 3030.8676f, 875.6538f, 363.2065f);
								return defaultCloseDialog(env, 4, 4, true, false); // reward
							}
					}
					break;
				}
			}
		}
		return false;
	}

	@Override
	public boolean onKillEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START)
			return false;

		int var = qs.getQuestVarById(0);
		if (var != 3)
			return false;

		int var1 = qs.getQuestVarById(1); // first flow
		int var2 = qs.getQuestVarById(2); // second flow
		int var3 = qs.getQuestVarById(3); // third flow
		int var4 = qs.getQuestVarById(4); // fourth flow
		int targetId = env.getTargetId();

		switch (targetId) {
			case 211624:
			case 280818:
				if (var1 >= 0 || var1 < 3) {
					switch (targetId) {
						case 211624:
						case 280818:
							qs.setQuestVarById(1, var1 + 1); // 1: 1, 2, 3
							return true;
					}
				}
				else if (var1 == 3) {
					switch (targetId) {
						case 211624:
						case 280818:
							List<Npc> mobs = new ArrayList<Npc>();
							qs.setQuestVarById(1, 4); // 1: 4
							// Draconute Scout (2)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 280818, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 280818, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));
							// Crusader (1)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 211624, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));
							// Chandala Scaleguard (1)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 213578, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));

							for (Npc mob : mobs) {
								mob.getAggroList().addHate(player, 1);
							}

							return true;
					}
				}
				else if (var1 == 4 && var2 >= 0 && var2 < 3) {
					switch (targetId) {
						case 211624:
						case 280818:
						case 213578:
							qs.setQuestVarById(2, var2 + 1); // 2: 1, 2, 3
							return true;
					}
				}
				else if (var1 == 4 && var2 == 3) {
					switch (targetId) {
						case 211624:
						case 280818:
						case 213578:
							List<Npc> mobs = new ArrayList<Npc>();
							qs.setQuestVarById(2, 4); // 2: 4
							// Draconute Scout (1)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 280818, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));
							// Crusader (1)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 211624, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));
							// Chandala Scaleguard (1)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 213578, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));
							// Chandala Fangblade (1)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 213579, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));

							for (Npc mob : mobs) {
								mob.getAggroList().addHate(player, 1);
							}

							return true;
					}
				}
				else if (var1 == 4 && var2 == 4 && var3 >= 0 && var3 < 3) {
					switch (targetId) {
						case 211624:
						case 280818:
						case 213578:
						case 213579:
							qs.setQuestVarById(3, var3 + 1); // 3: 1, 2, 3
							return true;
					}
				}
				else if (var1 == 4 && var2 == 4 && var3 == 3) {
					switch (targetId) {
						case 211624:
						case 280818:
						case 213578:
						case 213579:
							List<Npc> mobs = new ArrayList<Npc>();
							qs.setQuestVarById(3, 4); // 3: 4
							// Draconute Scout (1)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 280818, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));
							// Crusader (1)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 211624, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));
							// Chandala Scaleguard (2)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 213578, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 213578, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));
							// Chandala Fangblade (1)
							mobs.add((Npc) QuestService.spawnQuestNpc(320040000, player.getInstanceId(), 213579, 254.21326f, 256.9302f,
								226.6418f, (byte) 93));

							for (Npc mob : mobs) {
								mob.getAggroList().addHate(player, 1);
							}

							return true;
					}
				}
				else if (var1 == 4 && var2 == 4 && var3 == 4 && var4 >= 0 && var4 < 4) {
					switch (targetId) {
						case 211624:
						case 280818:
						case 213578:
						case 213579:
							qs.setQuestVarById(4, var4 + 1); // 4: 1, 2, 3, 4
							return true;
					}
				}
				else if (var1 == 4 && var2 == 4 && var3 == 4 && var4 == 4) {
					switch (targetId) {
						case 211624:
						case 280818:
						case 213578:
						case 213579:
							qs.setQuestVar(4); // 4
							updateQuestStatus(env);
							QuestService.questTimerEnd(env);
							return true;
					}
				}
		}
		return false;
	}

	@Override
	public boolean onQuestTimerEndEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START)
			return false;
		if (qs.getQuestVarById(0) == 3) {
			qs.setQuestVar(4); // 4
			updateQuestStatus(env);
			return true;
		}
		return false;
	}

	@Override
	public boolean onDieEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs == null || qs.getStatus() != QuestStatus.START)
			return false;
		if (qs.getQuestVarById(0) == 3) {
			QuestService.questTimerEnd(env);
			qs.setQuestVar(2); // 2
			updateQuestStatus(env);
			return true;
		}
		return false;
	}
}
