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
package org.lightning.digital.game.services.custom;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.item.ItemFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ViAl
 *
 */
public class NonTransferableItemsService {

	private static final Logger log = LoggerFactory.getLogger(NonTransferableItemsService.class);
	private static final String VAR_KEY = "non_transfer_";
	
	public static Item addNonTransferableItem(Player player, int itemId) {
		Item item = ItemFactory.newItem(itemId);
		player.setVar(VAR_KEY+item.getObjectId(), 1, true);
		item.setSoulBound(true);
		//ItemService.addItem(player, item);
		player.getInventory().add(item);
		return item;
	}
	
	public static boolean isNonTransferableItem(Player player, Item item) {
		try {
			if(player.getVarInt(VAR_KEY+item.getObjectId()) == 1)
				return true;
			return false;
		}
		catch(Exception e) {
			log.error("Error in NonTrasferableItemsService.isNonTransferableItem", e);
			return false;
		}
	}
}
