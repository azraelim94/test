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

import javax.xml.bind.annotation.XmlAttribute;

import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_INVENTORY_UPDATE_ITEM;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.NonTransferableItemsService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Rolandas
 */
public class PackAction extends AbstractItemAction {

	@XmlAttribute
	protected UseTarget target;

	@Override
	public boolean canAct(Player player, Item parentItem, Item targetItem) {
		if (targetItem == null) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_PACK_ITEM_NO_TARGET_ITEM());
			return false;
		}
		if(NonTransferableItemsService.isNonTransferableItem(player, targetItem)) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_PACK_ITEM_CANNOT(new DescriptionId(targetItem.getNameId())));
			return false;
		}
		if (targetItem.getItemTemplate().getPackCount() == 0 && targetItem.getEnchantLevel() < 20) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_PACK_ITEM_CANNOT(new DescriptionId(targetItem.getNameId())));
			return false;
		}
		if (targetItem.isEquipped()) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_PACK_ITEM_WRONG_EQUIPED());
			return false;
		}
		if (targetItem.getItemTemplate().isTradeable()) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_PACK_ITEM_WRONG_EXCHANGE());
			return false;
		}
		if (targetItem.getFusionedItemId() != 0) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_PACK_ITEM_WRONG_COMPOSITION());
			return false;
		}
		if (targetItem.getItemTemplate().getItemQuality() != parentItem.getItemTemplate().getItemQuality()) {
			PacketSendUtility.sendPacket(
				player,
				SM_SYSTEM_MESSAGE.STR_MSG_PACK_ITEM_WRONG_QUALITY(new DescriptionId(targetItem.getNameId()),
					new DescriptionId(parentItem.getNameId())));
			return false;
		}
		if (targetItem.getItemTemplate().getLevel() > parentItem.getItemTemplate().getLevel()) {
			PacketSendUtility
				.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_PACK_ITEM_WRONG_LEVEL(new DescriptionId(targetItem.getNameId()), targetItem
					.getItemTemplate().getLevel()));
			return false;
		}
		UseTarget type = null;
		switch (targetItem.getItemTemplate().getItemGroup()) {
			case SWORD:
			case DAGGER:
			case MACE:
			case ORB:
			case SPELLBOOK:
			case BOW:
			case GREATSWORD:
			case POLEARM:
			case STAFF:
			case HARP:
			case GUN:
			case CANNON:
			case KEYBLADE:
				type = UseTarget.WEAPON;
				break;
			case SHIELD:
			case RB_TORSO:
			case RB_PANTS:
			case RB_SHOULDER:
			case RB_GLOVE:
			case RB_SHOES:
			case CL_TORSO:
			case CL_PANTS:
			case CL_SHOULDER:
			case CL_GLOVE:
			case CL_SHOES:
			case CH_TORSO:
			case CH_PANTS:
			case CH_SHOULDER:
			case CH_GLOVE:
			case CH_SHOES:
			case LT_TORSO:
			case LT_PANTS:
			case LT_SHOULDER:
			case LT_GLOVE:
			case LT_SHOES:
			case PL_TORSO:
			case PL_PANTS:
			case PL_SHOULDER:
			case PL_GLOVE:
			case PL_SHOES:
				type = UseTarget.ARMOR;
				break;
			case NECKLACE:
			case EARRING:
			case RING:
			case BELT:
			case HEAD:
				type = UseTarget.ACCESSORY;
				break;
			default:
				return false;
		}
		int packCount = targetItem.getPackCount();
		if (packCount > 0) { // only negative unpacked
			return false;
		}
		if (packCount < 0) {
			packCount *= -1;
		}
		if ((packCount >= targetItem.getItemTemplate().getPackCount() && targetItem.getEnchantLevel() < 20) || targetItem.isEquipped()) {
			return false;
		}
		return target == type;
	}

	@Override
	public void act(Player player, Item parentItem, Item targetItem) {
		final int parentItemId = parentItem.getItemId();
		final int parentObjectId = parentItem.getObjectId();
		int packCount = targetItem.getPackCount();
		PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), parentObjectId, parentItemId, 0, 1, 1),
			true);
		if (!player.getInventory().decreaseByObjectId(parentObjectId, 1)) {
			return;
		}
		if (packCount < 0) {
			packCount *= -1;
		}
		targetItem.setPackCount(++packCount);
		targetItem.setPersistentState(PersistentState.UPDATE_REQUIRED);
		PacketSendUtility.sendPacket(player, new SM_INVENTORY_UPDATE_ITEM(player, targetItem));
	}

	public UseTarget getTarget() {
		return target;
	}
}
