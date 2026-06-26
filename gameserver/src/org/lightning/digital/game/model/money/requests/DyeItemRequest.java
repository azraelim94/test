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
package org.lightning.digital.game.model.money.requests;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_UPDATE_PLAYER_APPEARANCE;
import org.lightning.digital.game.services.item.ItemPacketService;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author ViAl
 *
 */
public class DyeItemRequest extends DecreaseMoneyRequest {
	
	private Player player;
	private String color;
	private Integer bgra;
	
	/**
	 * @param playerId
	 * @param amount
	 * @param color
	 * @param bgra
	 */
	public DyeItemRequest(Player player, int amount, String color, Integer bgra) {
		super(player.getObjectId(), amount);
		this.player = player;
		this.color = color;
		this.bgra = bgra;
	}

	@Override
	public void onSuccess() {
		super.onSuccess();
		for (Item targetItem : player.getEquipment().getEquippedItemsWithoutStigma()) {
			if (color.equals("no")) {
				targetItem.setItemColor(0);
			}
			else {
				targetItem.setItemColor(bgra);
			}
			ItemPacketService.updateItemAfterInfoChange(player, targetItem);
		}
		PacketSendUtility.broadcastPacket(player, new SM_UPDATE_PLAYER_APPEARANCE(player.getObjectId(), player
			.getEquipment().getEquippedForApparence()), true);
		player.getEquipment().setPersistentState(PersistentState.UPDATE_REQUIRED);
		PacketSendUtility.sendMessage(player, "Dyed " + player.getName() + " successfully!");
	}

}
