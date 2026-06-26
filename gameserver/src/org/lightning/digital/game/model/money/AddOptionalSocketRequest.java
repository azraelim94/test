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

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.InventoryDAO;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.money.requests.DecreaseMoneyRequest;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemPacketService;
import org.lightning.digital.game.utils.ChatUtil;


/**
 * @author ViAl
 * Sends request on money decrease, and if it's success increases sockets count.
 */
public class AddOptionalSocketRequest extends DecreaseMoneyRequest {
	
	private Player player;
	private Item targetItem;
	/**
	 * @param player
	 * @param keepItem

	 */
	public AddOptionalSocketRequest(Player player, int tollsPrice, Item keepItem) {
		super(player.getObjectId(), tollsPrice);
		this.player = player;
		this.targetItem = keepItem;
	}
	
	@Override
	public void onSuccess() {
		super.onSuccess();
		targetItem.setOptionalSocket(targetItem.getItemTemplate().getOptionSlotBonus());
		targetItem.setPersistentState(PersistentState.UPDATE_REQUIRED);
		MySQLDataBaseLoader.get(InventoryDAO.class).store(targetItem, playerId);
		ItemPacketService.updateItemAfterInfoChange(player, targetItem);
		TranslationService.getInstance().sendBrightYellowMessage(player, ChatUtil.item(targetItem.getItemId())+": кол-во сокетов увеличено до максимального",
			ChatUtil.item(targetItem.getItemId())+": sockets count increased to max");
	}

}
