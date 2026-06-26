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
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.services.teleport.TeleportService2;
/**
 * @Author Majka
 * @Description
 * Talk with Brunte at Aequis Outpost.
 * Talk with Noep at Perennial Mosswood.
 * Look for the Beritra Invasion Corridor.
 * Eliminate Beritra Invasion Spelltongues (2).
 * Use the Beritra Invasion Corridor to pursue Beritra.
 * It's a trap! Use the Beritra Invasion Corridor to escape and talk with Noep.
 * Subdue Noep's Ego (1).
 * Talk with Noep.
 * Report the outcome to Brunte.
 * 
 * Assist Brunte by meeting with Investigator Noep and then pursue Beritra.
 * @ToCheck: correct behaviour of Corridor and spawn.
 */
@QuestID(10506)
public class _10506MindOverMatter extends QuestHandler {

	private final static int questId = 10506;

	public _10506MindOverMatter() {
		super(questId);
	}

	@Override
	public void register() {
		// Beritra Invasion Corridor 702666, 702667 (fake)
		// Brunte 804709
		// Noep 804710
		int[] npcs = { 702666, 804709, 804710 };
		for (int npc : npcs) {
			qe.registerQuestNpc(npc).addOnTalkEvent(questId);
		}
		int[] mobs = { 236259, 236263 };
		for (int mob : mobs) {
			qe.registerQuestNpc(mob).addOnKillEvent(questId);
		}
		qe.registerOnEnterZone(ZoneName.get("LF5_SENSORYAREA_Q10506_206365_5_210070000"), questId); // Beritra Invasion Corridor zone
		qe.registerOnEnterZoneMissionEnd(questId);
		qe.registerOnLevelUp(questId);
		qe.registerOnInvisibleTimerEnd(questId);
		qe.registerOnLogOut(questId);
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
			case 804709: // Brunte
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 0) { // Step 0: Talk with Brunte at Aequis Outpost.
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 1011);
						}

						if (dialog == DialogAction.SETPRO1) {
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
			case 804710: // Noep
				if (qs.getStatus() == QuestStatus.START) {
					if(var == 1) {
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 1352);
						}
						
						if (dialog == DialogAction.SETPRO2) {
							return defaultCloseDialog(env, var, var+1);
						}
					}
					
					if(var == 5) {
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 2716);
						}
						
						if (dialog == DialogAction.SETPRO6) {
							// Spawn Noep's Ego [ID: 236263]
							Npc npc = (Npc) env.getVisibleObject();
							if (npc != null) {
								QuestService.addNewSpawn(210070000, player.getInstanceId(), 236263, npc.getPosition().getX(), npc.getPosition().getY(), npc.getPosition().getZ(), npc.getPosition().getHeading(), 2);
								QuestService.invisibleTimerStart(env, 120);
								return defaultCloseDialog(env, var, var+1);
							}
						}
					}
					
					if(var == 7) {
						if (dialog == DialogAction.QUEST_SELECT) {
							return sendQuestDialog(env, 3398);
						}
						
						if (dialog == DialogAction.SET_SUCCEED) {
							qs.setStatus(QuestStatus.REWARD);
							qs.setQuestVar(var+1);
							updateQuestStatus(env);
							return closeDialogWindow(env);
						}
					}
				}
				break;
			case 702666: // Beritra Invasion Corridor
				if (qs.getStatus() == QuestStatus.START) {
					if (dialog == DialogAction.USE_OBJECT) {
						if(var == 4) {
							TeleportService2.teleportTo(player, 210070000, 2837f, 2991f, 680f, (byte) 67, TeleportAnimation.BEAM_ANIMATION);
							qs.setQuestVar(var+1);
							updateQuestStatus(env);
						}
					}
				}
				return true;
		}
		return false;
	}
	
	@Override
	public boolean onEnterZoneEvent(QuestEnv env, ZoneName zoneName) { // Step 2: Look for the Beritra Invasion Corridor.

		if (zoneName == ZoneName.get("LF5_SENSORYAREA_Q10506_206365_5_210070000")) {

			Player player = env.getPlayer();
			if (player == null) {
				return false;
			}

			QuestState qs = player.getQuestStateList().getQuestState(questId);
			if (qs != null && qs.getStatus() == QuestStatus.START) {
				int var = qs.getQuestVarById(0);

				if (var == 2) {
					qs.setQuestVar(var+1);
					updateQuestStatus(env);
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
	
		switch(targetId) {
			case 236259:
				if (var == 3) { // Step 3: Eliminate Beritra Invasion Spelltongues (2).
					int varKill = qs.getQuestVarById(1); // Kill counter
					qs.setQuestVarById(1, varKill+1); // 1-2 with varNum 1
					if(varKill >= 1) {
						qs.setQuestVar(var+1);
					}
					updateQuestStatus(env);
					return true;
				}
			case 236263:
				if (var == 6) { // Step 6: Subdue Noep's Ego (1).
					qs.setQuestVarById(1, 1);
					updateQuestStatus(env);
					
					qs.setQuestVar(var+1);
					updateQuestStatus(env);
					return true;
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
		if(var == 6) {
			qs.setQuestVar(var-1);
			updateQuestStatus(env);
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
