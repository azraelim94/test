/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.events.instance;

import java.util.Map;

import org.lightning.digital.game.controllers.effect.PlayerEffectController;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.TeleportType;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.StaticDoor;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author Interlude
 *
 */
@EventID(8008)
public class RentusBaseEventHandler_8008 extends GeneralEventHandler {

	private Map<Integer, StaticDoor> doors;
	private boolean isInstanceDestroyed;

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		if (isInstanceDestroyed) {
			return;
		}

		switch (npc.getNpcId()) {
                        case 217315 :
                            if (isDeadNpc(217316 )) {
					doors.get(145).setOpen(true);
                                        despawnNpc(instance.getNpc(701156));
				}
                            break;
                        case 217316 :
                            if (isDeadNpc(217315 )) {
					doors.get(145).setOpen(true);
                                        despawnNpc(instance.getNpc(701156));
				}
                            break;
                        case 217311: // Kuhara
            				super.spawnEventObject(219215, 141.54f, 255.06f, 213f, (byte) 25);
                            break;
                        case 217317: // Archmagus Upadi
                    		super.openAllDoors();
                            break;
			case 217313: // Brigade General Vasharti
				Npc ariana = (Npc) super.spawnEventObject(799670, 183.736f, 391.392f, 260.571f, (byte) 26);
				NpcShoutsService.getInstance().sendMsg(ariana, 1500417, ariana.getObjectId(), 0, 5000);
				NpcShoutsService.getInstance().sendMsg(ariana, 1500418, ariana.getObjectId(), 0, 8000);
				NpcShoutsService.getInstance().sendMsg(ariana, 1500419, ariana.getObjectId(), 0, 11000);
				spawnEndEvent(800227, "3002800003", 2000);
				spawnEndEvent(800227, "3002800004", 2000);
				spawnEndEvent(800228, "3002800007", 4000);
				spawnEndEvent(800227, "3002800005", 6000);
				spawnEndEvent(800228, "3002800006", 8000);
				spawnEndEvent(800229, "3002800008", 10000);
				spawnEndEvent(800229, "3002800009", 10000);
				spawnEndEvent(800230, "30028000010", 12000);
				spawnEndEvent(800230, "30028000011", 12000);
				break;
			case 283000:
			case 283001:
				despawnNpc(npc);
				break;
			case 217299:
				final float x = npc.getX();
				final float y = npc.getY();
				final float z = npc.getZ();
				final byte h = npc.getHeading();
				ThreadPoolManager.getInstance().schedule(new Runnable() {

					@Override
					public void run() {
						if (!isInstanceDestroyed) {
							if (x > 0 && y > 0 && z > 0) {
								spawn(217300, x, y, z, h);
							}
						}
					}

				}, 4000);
				ThreadPoolManager.getInstance().schedule(new Runnable() {

					@Override
					public void run() {
						despawnNpc(npc);
					}

				}, 2000);
				break;
		}
	}

	private void stopWalk(Npc npc) {
		npc.getSpawn().setWalkerId(null);
		WalkManager.stopWalking((NpcAI2) npc.getAi2());
	}

	private void spawnEndEvent(int npcId, String walkern, int time) {
		sp(npcId, 193.39548f, 435.56158f, 260.57135f, (byte) 86, time, walkern);
	}

        @Override
	public void onEventCreate(WorldMapInstance instance) {
		super.onEventCreate(instance);
	}

	@Override
	public void onLeaveEvent(Player player) {
		removeEffects(player);
	}

	@Override
	public void onPlayerLogOut(Player player) {
		removeEffects(player);
	}

	private void removeEffects(Player player) {
		PlayerEffectController effectController = player.getEffectController();
		effectController.removeEffect(21806);
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		switch (npc.getNpcId()) {
                        case 702677:
                        case 702678:
                        case 702679:
                        case 702680:
                        case 702681:
                        case 702682:
                                SkillEngine.getInstance().getSkill(npc, 21806, 60, player).useNoAnimationSkill(); //mortar
                                despawnNpc(npc);
                                break;
			case 701097:
				despawnNpc(npc);
				break;
			case 701100:
				if (instance.getNpc(799543) == null) {
					spawn(799543, 506.303f, 613.902f, 158.179f, (byte) 0);
				}
				break;
		}
	}

	protected void sp(final int npcId, final float x, final float y, final float z, final byte h, final int time,
		final String walkern) {
		ThreadPoolManager.getInstance().schedule(new Runnable() {

			@Override
			public void run() {
				if (!isInstanceDestroyed) {
					Npc npc = (Npc) spawn(npcId, x, y, z, h);
					npc.getSpawn().setWalkerId(walkern);
					startEndWalker(npc);
					unSetEndWalker(npc);
				}
			}

		}, time);
	}

	protected VisibleObject spawn(int npcId, float x, float y, float z, byte heading) {
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(mapId, npcId, x, y, z, heading);
		return SpawnEngine.spawnObject(template, instanceId);
	}

	protected VisibleObject spawn(int npcId, float x, float y, float z, byte heading, int staticId) {
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(mapId, npcId, x, y, z, heading);
		template.setStaticId(staticId);
		return SpawnEngine.spawnObject(template, instanceId);
	}
	
	protected VisibleObject spawnAndSetReaspawn(int npcId, float x, float y, float z, byte heading, int respawnTime) {
		SpawnTemplate template = SpawnEngine.addNewSpawn(mapId, npcId, x, y, z, heading, respawnTime);
		return SpawnEngine.spawnObject(template, instanceId);
	}
	
	private void startEndWalker(final Npc npc) {
		ThreadPoolManager.getInstance().schedule(new Runnable() {

			@Override
			public void run() {
				if (!isInstanceDestroyed) {
					WalkManager.startWalking((NpcAI2) npc.getAi2());
					npc.setState(1);
					PacketSendUtility.broadcastPacket(npc, new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
				}
			}

		}, 3000);
	}

	private void unSetEndWalker(final Npc npc) {
		ThreadPoolManager.getInstance().schedule(new Runnable() {

			@Override
			public void run() {
				if (!isInstanceDestroyed) {
					stopWalk(npc);
				}
			}

		}, 8000);
	}

	public void despawnNpc(Npc npc) {
		if (npc != null) {
			npc.getController().onDelete();
		}
	}

        private boolean isDeadNpc(int npcId) {
		return (getNpc(npcId) == null || getNpc(npcId).getLifeStats().isAlreadyDead());
	}
        
    	@Override
    	public boolean onRevive(Player player, int skillId) {
    		PlayerReviveService.revive(player, 100, 100, false, skillId);
    		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
     		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
     		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
     		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
     		super.teleportToEvent(player, TeleportType.NORMAL);
    		player.getKnownList().doUpdate();
    		return true;
    	}
    	
    	@Override
    	public boolean onDie(final Player player, Creature lastAttacker) {
    		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0, player.equals(lastAttacker) ? 0
    				: lastAttacker.getObjectId()), true);

    		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
    		return true;
    	}
    	
    	@Override
    	public boolean canUseSkill(Player player, Skill skill) {
    		if(skill.getSkillTemplate().hasReturnEffect() || skill.getSkillTemplate().hasSummonGroupGate()
    			||	skill.getSkillTemplate().hasEscape()) {
    			return false;
    		}
    		return true;
    	}
	
	
}
