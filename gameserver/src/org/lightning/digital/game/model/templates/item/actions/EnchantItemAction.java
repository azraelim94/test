/*
 * This file is part of aion-unique <aion-unique.com>.
 *
 *     Aion-unique is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Aion-unique is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.templates.item.actions;

import java.util.Iterator;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.configs.main.EnchantsConfig;
import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.controllers.observer.StartMovingListener;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.item.enums.ItemGroup;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.EnchantService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author Nemiroff, Wakizashi, vlog
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "EnchantItemAction")
public class EnchantItemAction extends AbstractItemAction {

	// Count of required supplements
	@XmlAttribute(name = "count")
	private int count;
	// Min level of enchantable item
	@XmlAttribute(name = "min_level")
	private Integer min_level;
	// Max level of enchantable item
	@XmlAttribute(name = "max_level")
	private Integer max_level;
	@XmlAttribute(name = "manastone_only")
	private boolean manastone_only;
	@XmlAttribute(name = "chance")
	private float chance;

	@Override
	public boolean canAct(Player player, Item parentItem, Item targetItem) {
		if (isSupplementAction())
			return false;
		if (targetItem == null) { // no item selected.
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_ITEM_COLOR_ERROR);
			return false;
		}
		if (parentItem == null) {
			return false;
		}
		
		if (targetItem.getItemTemplate().getName().contains("Nether Dragon") || targetItem.getItemTemplate().getName().contains("Nether Dragon's"))
			return false;
		
		if (parentItem.getItemTemplate().getItemGroup() == ItemGroup.ENCHANTMENT) {
			if (targetItem.getItemTemplate().getMaxEnchantLevel() == 0 && !targetItem.getItemTemplate().canExceedEnchant()) {
				PacketSendUtility.sendPacket(player,
						SM_SYSTEM_MESSAGE.STR_GIVE_ITEM_OPTION_IT_CAN_NOT_BE_GIVEN_OPTION(new DescriptionId(targetItem.getItemTemplate().getNameId()), parentItem.getItemTemplate().getNameId()));
				return false;
			}
			else if (!targetItem.isAmplified() && targetItem.getEnchantLevel() >= targetItem.getMaxEnchantLevel()) {
				PacketSendUtility.sendPacket(player,
						SM_SYSTEM_MESSAGE.STR_GIVE_ITEM_OPTION_IT_CAN_NOT_BE_GIVEN_OPTION_MORE_TIME(new DescriptionId(targetItem.getItemTemplate().getNameId()), parentItem.getItemTemplate().getNameId()));
				return false;
			}
			else if (targetItem.getEnchantLevel() >= EnchantsConfig.MAX_AMPLIFICATION_LEVEL) {
					PacketSendUtility.sendPacket(player,
							SM_SYSTEM_MESSAGE.STR_GIVE_ITEM_OPTION_IT_CAN_NOT_BE_GIVEN_OPTION_MORE_TIME(new DescriptionId(targetItem.getItemTemplate().getNameId()), parentItem.getItemTemplate().getNameId()));
					return false;
			}
			else if (targetItem.isAmplified() && parentItem.getItemId() != 166020000) { //only omega enchantment stone
			   PacketSendUtility.sendPacket(player,
						SM_SYSTEM_MESSAGE.STR_MSG_EXCEED_CANNOT_02(new DescriptionId(parentItem.getItemTemplate().getNameId())));
				return false;
			}
		}
		switch(targetItem.getItemId()) {
			//шмот военкома
			case 110101568:
			case 110101636:
			case 110301465:
			case 110301628:
			case 110501426:
			case 110501478:
			case 110601401:
			case 110601459:
			case 111101413:
			case 111101477:
			case 111301405:
			case 111301569:
			case 111501383:
			case 111501435:
			case 111601363:
			case 111601421:
			case 112101367:
			case 112101430:
			case 112301349:
			case 112301508:
			case 112501325:
			case 112501377:
			case 112601345:
			case 112601402:
			case 113101431:
			case 113101486:
			case 113301430:
			case 113301594:
			case 113501400:
			case 113501451:
			case 113601353:
			case 113601404:
			case 114101460:
			case 114101524:
			case 114301466:
			case 114301633:
			case 114501408:
			case 114501460:
			case 114601351:
			case 114601409:
			case 115001553:
			case 115001554:
				PacketSendUtility.sendPacket(player,
						SM_SYSTEM_MESSAGE.STR_GIVE_ITEM_OPTION_IT_CAN_NOT_BE_GIVEN_OPTION_MORE_TIME(new DescriptionId(targetItem.getItemTemplate().getNameId()), parentItem.getItemTemplate().getNameId()));
				return false;
			case 100001509:
			case 100101156:
			case 100201320:
			case 100501162:
			case 100601244:
			case 100901172:
			case 101301107:
			case 101501188:
			case 101701206:
			case 101800968:
			case 101900955:
			case 102001011:
			case 102100797:
				if(targetItem.getEnchantLevel() >= 5) {
					PacketSendUtility.sendPacket(player,
							SM_SYSTEM_MESSAGE.STR_GIVE_ITEM_OPTION_IT_CAN_NOT_BE_GIVEN_OPTION_MORE_TIME(new DescriptionId(targetItem.getItemTemplate().getNameId()), parentItem.getItemTemplate().getNameId()));
					return false;
				}
		}
		int msID = parentItem.getItemTemplate().getTemplateId() / 1000000;
		int tID = targetItem.getItemTemplate().getTemplateId() / 1000000;
		return (msID == 167 || msID == 166) && tID < 120;
	}

	@Override
	public void act(final Player player, final Item parentItem, final Item targetItem) {
		act(player, parentItem, targetItem, null, 1);
	}

	// necessary overloading to not change AbstractItemAction
	public void act(final Player player, final Item parentItem, final Item targetItem, final Item supplementItem, final int targetWeapon) {
		
		final boolean stoneType = parentItem.getItemTemplate().getItemGroup() == ItemGroup.ENCHANTMENT;
		
		if (supplementItem != null && !checkSupplementLevel(player, supplementItem.getItemTemplate(), targetItem.getItemTemplate()))
			return;

		final StartMovingListener move = new StartMovingListener() {

			@Override
			public void moved() {
				super.moved();
				player.getObserveController().removeObserver(this);
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(stoneType ? 1300457 : 1300464, new DescriptionId(targetItem.getNameId())));
				if (player.getMoveController().isInMove()) {
					player.getMoveController().abortMove();
					player.getController().cancelUseItem();
				}
			}

		};

		player.getObserveController().attach(move);

		// Current enchant level
		final int currentEnchant = targetItem.getEnchantLevel();
		final boolean isSuccess = isSuccess(player, parentItem, targetItem, supplementItem, targetWeapon);
		// Item template
		PacketSendUtility.broadcastPacketAndReceive(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), targetItem.getObjectId(),
				parentItem.getObjectId(), parentItem.getItemTemplate().getTemplateId(), EnchantsConfig.ENCHANT_TIME, 0, 0, 1, 0, 0));
		
		player.getController().addTask(TaskId.ITEM_USE, ThreadPoolManager.getInstance().schedule(() -> {
			player.getObserveController().removeObserver(move);
			
			if (player.getInventory().getItemByObjId(targetItem.getObjectId()) == null && !targetItem.isEquipped()) {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300452));
				PacketSendUtility.broadcastPacketAndReceive(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parentItem.getObjectId(), parentItem.getItemTemplate().getTemplateId(), 0, 2, 0));
				return;
			}

			// Enchantment stone
			if (stoneType)
				EnchantService.enchantItemAct(player, parentItem, targetItem, supplementItem, currentEnchant, isSuccess);
			// Manastone
			else
				EnchantService.socketManastoneAct(player, parentItem, targetItem, supplementItem, targetWeapon, isSuccess);

			PacketSendUtility.broadcastPacketAndReceive(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parentItem.getObjectId(),
					parentItem.getItemTemplate().getTemplateId(), 0, isSuccess ? 1 : 2, 0));
			if (CustomConfig.ENABLE_ENCHANT_ANNOUNCE) {
				if (stoneType && (targetItem.getEnchantLevel() == 15 || targetItem.getEnchantLevel() == 20) && isSuccess) {
					Iterator<Player> iter = World.getInstance().getPlayersIterator();
					while (iter.hasNext()) {
						Player player2 = iter.next();
						if (player2.getRace() != player.getRace() && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE)
							return;
						
						if(targetItem.getEnchantLevel() == 15){
							PacketSendUtility.sendPacket(player2,
								SM_SYSTEM_MESSAGE.STR_MSG_ENCHANT_ITEM_SUCCEEDED_15(player.getName(), targetItem.getItemTemplate().getNameId()));
						}else if(targetItem.getEnchantLevel() == 20){
							PacketSendUtility.sendPacket(player2,
								SM_SYSTEM_MESSAGE.STR_MSG_ENCHANT_ITEM_SUCCEEDED_20(player.getName(), targetItem.getItemTemplate().getNameId()));
						}
					}
				}
			}
		}, EnchantsConfig.ENCHANT_TIME));
	}

	/**
	 * Check, if the item enchant will be successful
	 *
	 * @param player
	 * @param parentItem the enchantment-/manastone to insert
	 * @param targetItem the current item to enchant
	 * @param supplementItem the item to increase the enchant chance (if exists)
	 * @param targetWeapon the fused weapon (if exists)
	 * @param currentEnchant current enchant level
	 * @return true if successful
	 */
	private boolean isSuccess(final Player player, final Item parentItem, final Item targetItem, final Item supplementItem,
			final int targetWeapon) {
		if (parentItem.getItemTemplate() != null) {
			// Item template
			ItemTemplate itemTemplate = parentItem.getItemTemplate();
			// Enchantment stone
			if (itemTemplate.getItemGroup() == ItemGroup.ENCHANTMENT) {
				return EnchantService.enchantItem(player, parentItem, targetItem, supplementItem);
			}
			// Manastone
			return EnchantService.socketManastone(player, parentItem, targetItem, supplementItem, targetWeapon);
		}
		return false;
	}

	public int getCount() {
		return count;
	}

	public int getMaxLevel() {
		return max_level != null ? max_level : 0;
	}

	public int getMinLevel() {
		return min_level != null ? min_level : 0;
	}

	public boolean isManastoneOnly() {
		return manastone_only;
	}

	public float getChance() {
		return chance;
	}

	boolean isSupplementAction() {
		return getMinLevel() > 0 || getMaxLevel() > 0 || getChance() > 0 || isManastoneOnly();
	}

	private boolean checkSupplementLevel(final Player player, final ItemTemplate supplementTemplate, final ItemTemplate targetItemTemplate) {
		// Is item manastone? True - check if player can use supplement
		if (supplementTemplate.getItemGroup() != ItemGroup.ENCHANTMENT) {
			// Check if max item level is ok for the enchant
			int minEnchantLevel = targetItemTemplate.getLevel();
			int maxEnchantLevel = targetItemTemplate.getLevel();

			EnchantItemAction action = supplementTemplate.getActions().getEnchantAction();
			if (action != null) {
				if (action.getMinLevel() != 0)
					minEnchantLevel = action.getMinLevel();
				if (action.getMaxLevel() != 0)
					maxEnchantLevel = action.getMaxLevel();
			}

			if (minEnchantLevel <= targetItemTemplate.getLevel() && maxEnchantLevel >= targetItemTemplate.getLevel())
				return true;

			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_ITEM_ENCHANT_ASSISTANT_NO_RIGHT_ITEM);
			return false;
		}
		return true;
	}

}
