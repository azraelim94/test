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

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.TeleportType;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemId;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
@EventID(8003)
public class AbodeOfTheElements_8003 extends GeneralEventHandler {
	
	private int magmaSpawn = 0;
	private int  typhoon = 0;
	private int rewardsBox = 0;
	
	@Override
	public void onEventCreate(final WorldMapInstance instance) {
		super.onEventCreate(instance);
		openAllDoors();
		ThreadPoolManager.getInstance().schedule(() -> {
			for (Player player : instance.getPlayersInside()) {
				TranslationService.getInstance().sendTranslationMessage(player, 100031);
			}
			super.spawnEventObject(855812, 231.47455f, 424.88065f, 364.6045f, (byte) 8, 0, 0); //вода
			super.spawnEventObject(855835, 208.98578f, 487.62115f, 364.6045f, (byte) 4, 0, 0); //ветер
			super.spawnEventObject(855789, 201.85226f, 552.7029f, 364.6045f, (byte) 1, 0, 0); //огонь
			super.spawnEventObject(855766, 199.19385f, 618.5852f, 364.6045f, (byte) 118, 0, 0); //земля
		}, 20 * 1000);
	}
	
	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
		TeleportService2.teleportTo(player, eventTemplate.getWorldId(), player.getInstanceId(), 
				eventTemplate.getEntryPoints().getPoints().get(0).getX(), 
				eventTemplate.getEntryPoints().getPoints().get(0).getY(),
				eventTemplate.getEntryPoints().getPoints().get(0).getZ(),
				(byte) eventTemplate.getEntryPoints().getPoints().get(0).getH());	
	}
	
	@Override
	public void onEventDestroy() {
		for(Player p : instance.getPlayersInside()) {
			TeleportService2.teleportFromEvent(p);
		}
		super.onEventDestroy();
	}

	@Override
	public void onLeaveEvent(final Player player) {
		super.onLeaveEvent(player);
		player.getInventory().decreaseByItemId(188109971, 1);
		player.getInventory().decreaseByItemId(188109972, 1);
		player.getInventory().decreaseByItemId(188109973, 1);
		player.getInventory().decreaseByItemId(188109974, 1);
		player.getInventory().decreaseByItemId(188109975, 1);
		player.getInventory().decreaseByItemId(188109976, 1);
		player.getInventory().decreaseByItemId(185009980, 1);
	}
	
	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		Player winner = npc.getAggroList().getMostPlayerDamage();
		if (winner == null) {
			return;
		}
		switch(npc.getNpcId()) {
			case 855812:
			case 855835:
				this.typhoon++;
				if (this.typhoon == 2) {
					for (Player player : instance.getPlayersInside()) {
						TranslationService.getInstance().sendTranslationMessage(player, 100032);
					}
					super.spawnEventObject(286642, 211.97021f, 683.1213f, 364.6045f, (byte) 114, 0, 0); //тайфун
				}
				if (npc.getNpcId() == 855812) {
					ItemService.addItem(winner, 186000177, 20);
					ItemService.addItem(winner, 188109971, 1);
					ItemService.addItem(winner, ItemId.KINAH.value(), 182400001);
				}
				if (npc.getNpcId() == 855835) {
					ItemService.addItem(winner, 186000177, 20);
					ItemService.addItem(winner, 188109972, 1);
					ItemService.addItem(winner, ItemId.KINAH.value(), 182400001);
				}
				npc.getController().onDelete();
				break;
			case 855789:
			case 855766:
				this.magmaSpawn++;
				if (this.magmaSpawn == 2) {
					for (Player player : instance.getPlayersInside()) {
						TranslationService.getInstance().sendTranslationMessage(player, 100033);
					}
					super.spawnEventObject(286643, 229.3081f, 747.32434f, 364.6045f, (byte) 111, 0, 0); //магма
				}
				if (npc.getNpcId() == 855789) {
					ItemService.addItem(winner, 186000177, 20);
					ItemService.addItem(winner, 188109973, 1);
					ItemService.addItem(winner, ItemId.KINAH.value(), 182400001);
				}
				if (npc.getNpcId() == 855766) {
					ItemService.addItem(winner, 186000177, 20);
					ItemService.addItem(winner, 188109974, 1);
					ItemService.addItem(winner, ItemId.KINAH.value(), 182400001);
				}
				npc.getController().onDelete();
				break;
			case 286642:
			case 286643:
				if (npc.getNpcId() == 286642) {
					ItemService.addItem(winner, 186000177, 40);
					ItemService.addItem(winner, 188109975, 1);
					ItemService.addItem(winner, ItemId.KINAH.value(), 182400001);
				}
				if (npc.getNpcId() == 286643) {
					ItemService.addItem(winner, 186000177, 40);
					ItemService.addItem(winner, 188109976, 1);
					ItemService.addItem(winner, ItemId.KINAH.value(), 182400001);
				}
				spawnBox();
				npc.getController().onDelete();
				break;
		}
	}
	
	private void spawnBox() {
		this.rewardsBox++;
		if (this.rewardsBox == 2) {
			for (Player player : instance.getPlayersInside()) {
				TranslationService.getInstance().sendTranslationMessage(player, 100034);
			}
			super.spawnEventObject(212338, 484.79984f, 585.61523f, 355.34595f, (byte) 60, 0, 0); //сундук
			for (Npc npc : instance.getNpcs()) {
				if (npc.getNpcId() != 212338)
					npc.getController().onDelete();
			}
		}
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
