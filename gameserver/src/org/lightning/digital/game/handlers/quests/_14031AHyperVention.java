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
import org.lightning.digital.game.engines.quests.handler.HandlerResult;
import org.lightning.digital.game.engines.quests.handler.QuestHandler;
import org.lightning.digital.game.engines.quests.handler.QuestID;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.actions.NpcActions;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.QuestService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author Artur
 */
@QuestID(14031)
public class _14031AHyperVention extends QuestHandler {
	
	private final static int questId = 14031;
	private final static int[] npc_ids = { 203700, 801216, 790001, 203183, 203989,  };

	
	public _14031AHyperVention() {
		super(questId);
	}


	@Override
	public void register() {
		qe.registerOnLevelUp(questId);		
		qe.registerOnEnterWorld(questId);
		qe.registerQuestItem(182215388, questId);
		qe.registerQuestItem(182215389, questId);
		qe.registerQuestItem(182215390, questId);
		qe.registerQuestNpc(233878).addOnKillEvent(questId);
		for (int npc_id : npc_ids)
			qe.registerQuestNpc(npc_id).addOnTalkEvent(questId);	
			
	}
	
	@Override
	public boolean onDialogEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		int targetId = env.getTargetId();
		DialogAction dialog = env.getDialog();
		if (qs == null)
			return false;
		if (qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVarById(0);
			switch (targetId) {
			case 203700://Fasimedes
				switch(dialog){
				case QUEST_SELECT:{
					return sendQuestDialog(env, 1011);
				}
				case SETPRO1:{
					qs.setQuestVar(1);
					updateQuestStatus(env);
					return closeDialogWindow(env);
				}
				}
				break;
			case 801216://Losthes
				switch(dialog){
				case QUEST_SELECT:{
					return sendQuestDialog(env, 1352);
				}
				case SETPRO2:{
					qs.setQuestVar(2);
					updateQuestStatus(env);
					return closeDialogWindow(env);
				}
				}
				break;
			case 790001://Pernos
				switch(dialog){
				case QUEST_SELECT:{
					return sendQuestDialog(env, 1693);
				}
				case SETPRO3:{
					if (!giveQuestItem(env, 182215388, 1))
						return true;
					qs.setQuestVar(3);
					updateQuestStatus(env);
					return closeDialogWindow(env);
				}
				}
				break;
			case 203183://Khidia
				switch(dialog){
				case QUEST_SELECT:{
					return sendQuestDialog(env, 2375);
				}
				case SETPRO5:{
					if (!giveQuestItem(env, 182215389, 1))
						return true;
					qs.setQuestVar(5);
					updateQuestStatus(env);
					return closeDialogWindow(env);
				}
				}
				break;
			case 203989://Tumblusen
				switch(dialog){
				case QUEST_SELECT:{
					if(var == 6){
						return sendQuestDialog(env, 3057);
					}
					if(var == 8){
						return sendQuestDialog(env, 3739);
					}
					
				}
				case SETPRO7:{
					if (!giveQuestItem(env, 182215390, 1))
						return true;
					qs.setQuestVar(7);
					updateQuestStatus(env);
					return closeDialogWindow(env);
				}
				case SETPRO9:{
					qs.setQuestVar(9);
					updateQuestStatus(env);
					WorldMapInstance newInstance = InstanceService.getNextAvailableInstance(320040000);
					InstanceService.registerPlayerWithInstance(newInstance, player);
					TeleportService2.teleportTo(player, 320040000, newInstance.getInstanceId(), 274, 167, 204);
					return closeDialogWindow(env);
				}
				}
				break;
			case 730888://Large Teleporter			
				switch(dialog){
				case QUEST_SELECT:{
					Npc npc = (Npc) env.getVisibleObject();
					if (targetId == 730888) 
						NpcActions.delete(npc);
					qs.setQuestVar(11);
					updateQuestStatus(env);
					playQuestMovie(env, 888);
					QuestService.addNewSpawn(320040000, player.getInstanceId(), 730898, (float) 257, (float) 257, (float) 226.35, (byte) 95);//Broken Teleporter Device
				}
				}
				break;
			case 730898://Broken Large Teleporter			
				switch(dialog){
				case QUEST_SELECT:{
					Npc npc = (Npc) env.getVisibleObject();
					if (targetId == 730898) 
						NpcActions.delete(npc);
					qs.setStatus(QuestStatus.REWARD);
					updateQuestStatus(env);
					TeleportService2.teleportTo(player, 110010000, 1876.29f, 1511f, 812.675f, (byte) 60, TeleportAnimation.BEAM_ANIMATION);
				}
				}
				break;
			}
			
		}
		if(qs.getStatus() == QuestStatus.REWARD){
			if(targetId == 203700)//Fasimedes
				switch(dialog){
				case USE_OBJECT:{
					return sendQuestDialog(env, 4083);
				}
				case SELECT_QUEST_REWARD:{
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
	public HandlerResult onItemUseEvent(final QuestEnv env, Item item) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if(qs == null)
			return HandlerResult.UNKNOWN;
		
		int var = qs.getQuestVarById(0);
		if (qs.getStatus() == QuestStatus.START) {
			if (player.isInsideItemUseZone(ZoneName.get("LF1_ITEMUSEAREA_Q14031"))) {				
				if (var == 3) {
					playQuestMovie(env, 21);
					return HandlerResult.fromBoolean(useQuestItem(env, item, 3, 4, false));//3-4
				}
			}
		
			if (player.isInsideItemUseZone(ZoneName.get("LF1A_ITEMUSEAREA_Q14031"))) {
				if (var == 5) {
					return HandlerResult.fromBoolean(useQuestItem(env, item, 5, 6, false));//5-6
				}
			}
			if (player.isInsideItemUseZone(ZoneName.get("LF2_ITEMUSEAREA_Q14031"))) {
				if (var == 7) {
					return HandlerResult.fromBoolean(useQuestItem(env, item, 7, 8, false));//7-8
				}
			}
		}
		return HandlerResult.SUCCESS;
	}
	
	@Override
	public boolean onEnterWorldEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.START) {
			int var = qs.getQuestVars().getQuestVars();
			if (var == 9 && player.getWorldId() == 320040000) {
				QuestService.addNewSpawn(320040000, player.getInstanceId(), 730888, 257f, 257f, 226.35f, (byte) 95);//Shattered Large Teleporter
				QuestService.addNewSpawn(320040000, player.getInstanceId(), 233878, 262.9f, 224.5f, 211.348f, (byte) 95);//Captain Tarbana
				QuestService.addNewSpawn(320040000, player.getInstanceId(), 233886, 217.015f, 221.694f, 207.49455f, (byte) 97);//Baranath Sentinel
				QuestService.addNewSpawn(320040000, player.getInstanceId(), 233886, 239.732f, 211.250f, 209.19f, (byte) 97);//Baranath Sentinel
				QuestService.addNewSpawn(320040000, player.getInstanceId(), 233886, 257.065f, 204.49f, 209.094f, (byte) 97);//Baranath Sentinel
				QuestService.addNewSpawn(320040000, player.getInstanceId(), 233886, 274.899f, 199.398f, 208.83487f, (byte) 97);//Baranath Sentinel
				QuestService.addNewSpawn(320040000, player.getInstanceId(), 233886, 282.878f, 223.742f, 208.252f, (byte) 97);//Baranath Sentinel
			}
		}
		return false;
	}
	
	@Override
	public boolean onKillEvent(QuestEnv env) {
		Player player = env.getPlayer();
		QuestState qs = player.getQuestStateList().getQuestState(questId);
		if (qs != null && qs.getStatus() == QuestStatus.START) {
			Npc npc = (Npc) env.getVisibleObject();
			int targetId = env.getTargetId();
			if (targetId == 233878) {
				NpcActions.delete(npc);
			return defaultOnKillEvent(env, 233878, 9, 10);
		}
		}
	return false;
	}
	
	
	@Override
	public boolean onLvlUpEvent(QuestEnv env) {
		return defaultOnLvlUpEvent(env);
	}
}
