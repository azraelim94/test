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
package org.lightning.digital.game.model.money;

import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.money.requests.DecreaseMoneyRequest;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.item.ItemPacketService;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author ViAl
 * Sends request on money decrease, and if it's success remodels item.
 */
public class RemodelItemRequest extends DecreaseMoneyRequest {
	
	private Player player;
	private Item keepItem;
	private Item extractItem;
	private ItemTemplate skin;
	private long remodelCost;
	/**
	 * @param player
	 * @param reqId
	 * @param amount
	 * @param keepItem
	 * @param extractItem
	 * @param skin
	 * @param remodelCost
	 */
	public RemodelItemRequest(Player player, int amount, Item keepItem, Item extractItem, ItemTemplate skin, long remodelCost) {
		super(player.getObjectId(), amount);
		this.player = player;
		this.keepItem = keepItem;
		this.extractItem = extractItem;
		this.skin = skin;
		this.remodelCost = remodelCost;
	}
	
	@Override
	public void onSuccess() {
		super.onSuccess();
		// Remove Money
		player.getInventory().decreaseKinah(remodelCost);
		// Remove Item
		player.getInventory().decreaseItemCount(extractItem, 1);
		// REMODEL ITEM
		keepItem.setItemSkinTemplate(skin);
		// Transfer Dye
		keepItem.setItemColor(extractItem.getItemColor());
		// Notify Player
		ItemPacketService.updateItemAfterInfoChange(player, keepItem);
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300483, new DescriptionId(keepItem.getItemTemplate().getNameId())));
	}

}
