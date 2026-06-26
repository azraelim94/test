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

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.instance.services.InstanceService;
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
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.network.aion.SystemMessageId;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author Enomine
 */
@QuestID(24030)
public class _24030ShowdownWithDestiny extends QuestHandler {

	private final static int questId = 24030;
	private final static int[] mobs = { 214591, 798346, 798344, 798342, 798345, 798343 };
	private final static int[] npc_ids = {204206, 204207, 203550, 700551, 205020, 204052};
	
	public _24030ShowdownWithDestiny() {
		super(questId);
	}
	
	@Override
	public void register() {
		qe.registerOnLogOut(questId);
		qe.registerOnEnterWorld(questId);
		qe.registerOnLevelUp(questId);
		for (int npc : mobs) {
			qe.registerQuestNpc(npc).addOnKillEvent(questId);
		}
		for (int npc_id : npc_ids) {
			qe.registerQuestNpc(npc_id).addOnTalkEvent(questId);
	}
	}
	
	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();
		if (qs == null) {
			return false;
		}
		if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			switch (targetId) {
				case 204206:// Cavalorn
					switch (dialog) {
						case QUEST_SELECT: {
							if (var == 0) {
								return sendQuestDialog(env, 1011);					
						}
						}
						case SETPRO1: {
							return defaultCloseDialog(env, 0, 1); // 1
						}
					}
					break;			
				case 204207:// Kasir
					switch(dialog) {
						case QUEST_SELECT:{
							if (var == 1) {
								return sendQuestDialog(env, 1352);
						}
						}
						case SETPRO2:{
							qs.setQuestVar(2);
							updateQuestStatus(env);
							PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(env.getVisibleObject().getObjectId(), 10));
							return true;
						}				
					}
					break;
				case 203550:// Munin
					switch(dialog){
					case QUEST_SELECT:{
							if (var == 2) {
							return sendQuestDialog(env, 1693);
							}
						if(var == 3){
							return sendQuestDialog(env, 2034);
						}
						if(var == 4){
							return sendQuestDialog(env, 2375);
						}
						if(var == 8){
							return sendQuestDialog(env, 3739);
						}
					}
					case SETPRO3:{
						return defaultCloseDialog(env, 2, 3);
					}
					case CHECK_USER_HAS_QUEST_ITEM:{
						if(var == 3 && player.getInventory().getItemCountByItemId(182215391) == 1){							
							removeQuestItem(env, 182215391, 1);
							qs.setQuestVar(4);
							updateQuestStatus(env);
							return sendQuestDialog(env, 10000);
							} else {
							return sendQuestDialog(env, 10001);
						}
					}
					case SETPRO5:{
							return defaultCloseDialog(env, 4, 5);
							//qs.setQuestVar(5);
							//updateQuestStatus(env);
							//return true;
					}
					case SET_SUCCEED: {
						if (var == 8) {
							qs.setStatus(QuestStatus.REWARD);
							updateQuestStatus(env);
							return sendQuestSelectionDialog(env);
						}
					}
					}
					break;
				case 700551: { // Fissure of Destiny
					if (env.getDialog() == DialogAction.USE_OBJECT && var == 5) {
						WorldMapInstance newInstance = InstanceService.getNextAvailableInstance(320140000);
						InstanceService.registerPlayerWithInstance(newInstance, player);
						TeleportService2.teleportTo(player, 320140000, newInstance.getInstanceId(), 52, 174, 229, (byte) 29, TeleportAnimation.BEAM_ANIMATION);
						return true;
					}
					break;
				}
				case 205020://Hagen
					switch(dialog){
					case QUEST_SELECT:{
						return sendQuestDialog(env, 2716);
					}
					case SETPRO6:{
						//TODO: Find out, if any effect or so is getting applied to player
						player.setState(CreatureState.FLIGHT_TELEPORT);
						player.unsetState(CreatureState.ACTIVE);
						player.setFlightTeleportId(1001);
						PacketSendUtility.sendPacket(player, new SM_EMOTION(player, EmotionType.START_FLYTELEPORT, 1001, 0));
						qs.setQuestVar(6);
						updateQuestStatus(env);
						return true;
					}
					}
					break;			
				}		
			}
		if(targetId == 204052 && qs.getStatus() == QuestStatus.REWARD){//Vidar
			switch(dialog){
			case USE_OBJECT: {
				return sendQuestDialog(env, 10002);
			}
			case SELECT_QUEST_REWARD:{
				updateQuestStatus(env);
				return sendQuestDialog(env, 5);			
			}
			default: {
				return sendQuestEndDialog(env);
			}
			}
			
		}
		return false;
	}
	
	@Override
	public boolean onKillEvent(QuestEnv env){
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			int var1 = qs.getQuestVarById(1);
			int targetId = env.getTargetId();

			if (var == 6) {
				if (var1 != 49) {
					return defaultOnKillEvent(env, mobs, 0, 49, 1);
				} else if (var1 == 49) {
					qs.setQuestVar(7);
					updateQuestStatus(env);
					Npc mob = (Npc) QuestService.spawnQuestNpc(320140000, player.getInstanceId(), 798346, 240f, 257f, 208.53946f, (byte) 68);
					mob.getAggroList().addHate(player, 100);
					return true;
				}
			}
			if (var == 7 && targetId == 798346) {
				qs.setQuestVar(8);
				updateQuestStatus(env);
				TeleportService2.teleportTo(player, 220010000, (float) 385, (float) 1895, (float) 327, (byte) 58, TeleportAnimation.BEAM_ANIMATION);
				return true;
			}
		}
		return false;
	}
		
	@Override
	public boolean onLogOutEvent(QuestEnv env) {
		return resetQuest(env);
	}

	@Override
	public boolean onEnterWorldEvent(QuestEnv env) {
		return resetQuest(env);
	}

	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		return defaultOnLvlUpEvent(env);
	}
	
	private boolean resetQuest(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (player.getWorldId() != 320140000) {
			if (qs != null && qs.getStatus() == QuestStatus.START) {
				int var = qs.getQuestVarById(0);
				if (var > 5 && var < 8) {
					qs.setQuestVar(5);
					updateQuestStatus(env);
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(SystemMessageId.QUEST_FAILED_$1, DataManager.QUEST_DATA.getQuestById(questId).getName()));
					return true;
				}
			}
		}
		return false;
	}
}
