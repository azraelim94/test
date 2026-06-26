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
package org.lightning.digital.game.model.templates.item.actions;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.configs.main.EnchantsConfig;
import org.lightning.digital.game.configs.main.LoggingConfig;
import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.controllers.observer.ItemUseObserver;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.enchants.TemperingEffect;
import org.lightning.digital.game.model.enchants.TemperingStat;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.enums.ItemGroup;
import org.lightning.digital.game.network.aion.serverpackets.SM_INVENTORY_UPDATE_ITEM;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.PrivilegesService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Rolandas
 */
public class TamperingAction extends AbstractItemAction {

	private static final Logger log = LoggerFactory.getLogger("TAMPERING_LOG");

	@Override
	public boolean canAct(Player player, Item parentItem, Item targetItem) {
		int maxTemp = targetItem.getItemTemplate().getMaxTampering();
		if (!(maxTemp > 0) || targetItem.getTempering() >= maxTemp) {
			return false;
		}
		
		if (targetItem.getItemTemplate().getItemGroup() == ItemGroup.PLUME) {
			if (EnchantsConfig.MAX_TAMPERING_PLUME_LEVEL > 0 && targetItem.getTempering() >= EnchantsConfig.MAX_TAMPERING_PLUME_LEVEL) {
				PacketSendUtility.sendMessage(player, "You've reached max tampering plume level:" + EnchantsConfig.MAX_TAMPERING_PLUME_LEVEL);
				return false;
			}
		}
		else {
			if (EnchantsConfig.MAX_TAMPERING_LEVEL > 0 && targetItem.getTempering() >= EnchantsConfig.MAX_TAMPERING_LEVEL) {
				PacketSendUtility.sendMessage(player, "You've reached max tampering level:" + EnchantsConfig.MAX_TAMPERING_LEVEL);
				return false;
			}
		}
		return true;
	}

	@Override
	public void act(final Player player, final Item parentItem, final Item targetItem) {
		final int parentItemId = parentItem.getItemId();
		final int parntObjectId = parentItem.getObjectId();
		PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parentItem.getObjectId(), parentItemId,
				EnchantsConfig.TEMPERING_TIME, 0, 0), true);
		
		final ItemUseObserver observer = new ItemUseObserver() {

			@Override
			public void abort() {
				player.getController().cancelTask(TaskId.ITEM_USE);
				player.removeItemCoolDown(parentItem.getItemTemplate().getUseLimits().getDelayId());
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402147, new DescriptionId(targetItem.getNameId())));
				PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parntObjectId, parentItemId, 0, 3, 0),
					true);
				player.getObserveController().removeObserver(this);
			}
		};
		player.getObserveController().attach(observer);
		player.getController().addTask(TaskId.ITEM_USE, ThreadPoolManager.getInstance().schedule(() -> {
			player.getObserveController().removeObserver(observer);

			if (player.getInventory().getItemByObjId(targetItem.getObjectId()) == null && !targetItem.isEquipped()) {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300452));
				PacketSendUtility.broadcastPacketAndReceive(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parntObjectId,
					parentItemId, 0, 2, 0));
				return;
			}

			if (!player.getInventory().decreaseByObjectId(parntObjectId, 1)) {
				PacketSendUtility.broadcastPacketAndReceive(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parntObjectId,
					parentItemId, 0, 2, 0));
				return;
			}

			int maxTemp = targetItem.getItemTemplate().getMaxTampering();
			if (targetItem.getTempering() < maxTemp) {
				if (targetItem.getTemperingEffect() != null) {
					targetItem.getTemperingEffect().endEffect(player);
					targetItem.setTemperingEffect(null);
				}

				double temperingChance = calculateChance(player, targetItem);
				if (Rnd.get(1, 100) <= temperingChance) {
					targetItem.setTempering(targetItem.getTempering() + 1);
					if (targetItem.isEquipped()) {
						// TODO: stats should be hardcoded in the parser and no constructor would be needed
						if (targetItem.getItemTemplate().getItemGroup() == ItemGroup.PLUME) {
							targetItem.setTemperingEffect(new TemperingEffect(player, targetItem));
						}
						else {
							HashMap<Integer, List<TemperingStat>> tempering = DataManager.TEMPERING_DATA.getTemplates(targetItem.getItemTemplate());
							if (tempering != null) {
								targetItem.setTemperingEffect(new TemperingEffect(player, tempering.get(targetItem.getTempering())));
							}
						}
					}
					PacketSendUtility.sendPacket(player,
						new SM_SYSTEM_MESSAGE(1402148, new DescriptionId(targetItem.getNameId()), targetItem.getTempering()));
					PacketSendUtility.broadcastPacketAndReceive(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parntObjectId,
						parentItemId, 0, 1, 0));

					if (CustomConfig.ENABLE_ENCHANT_ANNOUNCE && targetItem.getTempering() == 10) {
						Iterator<Player> iter = World.getInstance().getPlayersIterator();
						while (iter.hasNext()) {
							Player player2 = iter.next();
							if (player2.getRace() != player.getRace() && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE)
								return;
								
							PacketSendUtility.sendPacket(player2,
								SM_SYSTEM_MESSAGE.STR_MSG_ITEM_AUTHORIZE_SUCCEEDED_MAX(player.getName(), targetItem.getItemTemplate().getNameId()));
							
						}
					}

					if (LoggingConfig.LOG_TAMPERING)
						log.info("Player " + player.getName() + " successfully tampered item " + targetItem.getItemId() + "("
							+ targetItem.getObjectId() + ") to level " + targetItem.getTempering());
				}
				else {
					targetItem.setTempering(0);
					if (targetItem.getItemTemplate().getItemGroup() == ItemGroup.PLUME) {
						PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402447, new DescriptionId(targetItem.getNameId())));
						PacketSendUtility.broadcastPacketAndReceive(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parntObjectId,
							parentItemId, 0, 2, 0));
						/*if (targetItem.isEquipped())
							player.getEquipment().decreaseEquippedItemCount(targetItem.getObjectId(), 1);
						else
							player.getInventory().decreaseByObjectId(targetItem.getObjectId(), 1);*/
					}
					else {
						PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402149, new DescriptionId(targetItem.getNameId())));
						PacketSendUtility.broadcastPacketAndReceive(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parntObjectId,
							parentItemId, 0, 2, 0));
					}

					if (LoggingConfig.LOG_TAMPERING)
						log.info("Player " + player.getName() + " failed to tamper item " + targetItem.getItemId() + "(" + targetItem.getObjectId()
							+ ").");
				}
				if (targetItem.getPersistentState() != PersistentState.DELETED) {
					targetItem.setPersistentState(PersistentState.UPDATE_REQUIRED);

					if (targetItem.isEquipped())
						player.getEquipment().setPersistentState(PersistentState.UPDATE_REQUIRED);
					else
						player.getInventory().setPersistentState(PersistentState.UPDATE_REQUIRED);

					PacketSendUtility.sendPacket(player, new SM_INVENTORY_UPDATE_ITEM(player, targetItem));
				}
			}
		}, EnchantsConfig.TEMPERING_TIME));
	}
	
	private double calculateChance(Player player, Item target) {
		double chance = 0;
		if (target.getItemTemplate().getItemGroup() == ItemGroup.PLUME) {
			double curTemp = target.getTempering();
			if (EnchantsConfig.USE_HARD_TAMPERING_FORMULA_FOR_PLUME) {
				if (curTemp < 10)
					chance = 100 - (curTemp * 10);
				else
					chance = 10 * Math.pow(0.5, curTemp - 10);
			}
			else {
				chance = PrivilegesService.getInstance().setPremiunTemperinPlumeChance(player, EnchantsConfig.TAMPERING_PLUME_CHANCE);
			}
		}
		else {
			chance = PrivilegesService.getInstance().setPremiunTemperinChance(player, EnchantsConfig.TAMPERING_CHANCE);
		}
		return chance;
	}
}
