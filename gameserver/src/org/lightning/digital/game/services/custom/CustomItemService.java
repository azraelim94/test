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
package org.lightning.digital.game.services.custom;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_INVENTORY_UPDATE_ITEM;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.item.ItemFactory;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
public class CustomItemService {

	public CustomItemService() {
		LoggerManager.info("[CustomItemService]: load service.", LoggerType.CONSOLE);
	}
	
	public void addItem(Player player, int itemId, int count, int temperingLevel, int enchantLevel, long lifeTime) {
		ItemTemplate itemTemplate = DataManager.ITEM_DATA.getItemTemplate(itemId);
		if (count <= 0 || itemTemplate == null) {
			return;
		}
		if (player.getInventory().isFull(itemTemplate.getExtraInventoryId()) && count > 0) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_DICE_INVEN_ERROR);
		}
		Item item = ItemFactory.newItem(itemId);
		player.getInventory().add(item);
		if (item.getItemTemplate().getMaxTampering() != 0) {
			item.setTempering(temperingLevel);
		}
		if (item.getItemTemplate().getMaxEnchantLevel() != 0) {
			item.setEnchantLevel(enchantLevel);
			if (item.getEnchantLevel() >= item.getMaxEnchantLevel() && item.getItemTemplate().canExceedEnchant()) {
				item.setAmplified(true);
			}
		}
		if (lifeTime != 0) {
			int expireTime = (int) (System.currentTimeMillis() / 1000 + lifeTime);
			item.setExpireTime(expireTime);
		}
		if (item.getPersistentState() != PersistentState.DELETED) {
			if (item.isEquipped())
				player.getEquipment().setPersistentState(PersistentState.UPDATE_REQUIRED);
			else
				player.getInventory().setPersistentState(PersistentState.UPDATE_REQUIRED);
		}
		PacketSendUtility.sendPacket(player, new SM_INVENTORY_UPDATE_ITEM(player, item));
		//log
	}
	
	public void addTemperingItem(Player player, int itemId, int count, int temperingLevel) {
		addItem(player, itemId, count, temperingLevel, 0, 0);
	}
	
	public void addEnchantItem(Player player, int itemId, int count, int enchantLevel) {
		addItem(player, itemId, count, 0, enchantLevel, 0);
	}
	
	public void addExpireItem(Player player, int itemId, int count, long lifeTime) {
		addItem(player, itemId, count, 0, 0, lifeTime);
	}
	
	public void addExpireEnchantItem(Player player, int itemId, int count, int enchantLevel, long lifeTime) {
		addItem(player, itemId, count, 0, enchantLevel, lifeTime);
	}
	
	public void addExpireTemperingItem(Player player, int itemId, int count, int temperingLevel, long lifeTime) {
		addItem(player, itemId, count, temperingLevel, 0, lifeTime);
	}
	
	public void temperingItem(Player player, int itemId, int temperingLevel) {
		Item item = player.getInventory().getItemStorage().getFirstItemById(itemId);
		ItemTemplate it = DataManager.ITEM_DATA.getItemTemplate(item.getItemId());
		if (it.getMaxTampering() != 0) {
			item.setTempering(temperingLevel);
		}
		if (item.getPersistentState() != PersistentState.DELETED) {
			if (item.isEquipped())
				player.getEquipment().setPersistentState(PersistentState.UPDATE_REQUIRED);
			else
				player.getInventory().setPersistentState(PersistentState.UPDATE_REQUIRED);
		}
		PacketSendUtility.sendPacket(player, new SM_INVENTORY_UPDATE_ITEM(player, item));
	}
	
	public void enchantItem(Player player, int itemId, int enchantLevel) {
		Item item = player.getInventory().getItemStorage().getFirstItemById(itemId);
		ItemTemplate it = DataManager.ITEM_DATA.getItemTemplate(item.getItemId());
		if (it.getMaxEnchantLevel() != 0) {
			item.setEnchantLevel(enchantLevel);
			if (item.getEnchantLevel() >= item.getMaxEnchantLevel() && it.canExceedEnchant()) {
				item.setAmplified(true);
				if (enchantLevel - item.getMaxEnchantLevel() > 0) {
					item.setEnchantLevel(enchantLevel - item.getMaxEnchantLevel());
				}
			}
		}
		PacketSendUtility.sendPacket(player, new SM_INVENTORY_UPDATE_ITEM(player, item));
		if (item.isAmplified()) {
			item.setEnchantLevel(enchantLevel);
		}
		
		if (item.getPersistentState() != PersistentState.DELETED) {
			if (item.isEquipped())
				player.getEquipment().setPersistentState(PersistentState.UPDATE_REQUIRED);
			else
				player.getInventory().setPersistentState(PersistentState.UPDATE_REQUIRED);
		}
		PacketSendUtility.sendPacket(player, new SM_INVENTORY_UPDATE_ITEM(player, item));
	}
	
	private static CustomItemService instance = new CustomItemService();

	public static CustomItemService getInstance() {
		return instance;
	}
}
