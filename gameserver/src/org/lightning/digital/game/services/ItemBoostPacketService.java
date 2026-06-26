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
package org.lightning.digital.game.services;

import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author WeRn
 *
 */
public class ItemBoostPacketService {
	
	public static final ItemBoostPacketService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final ItemBoostPacketService instance = new ItemBoostPacketService();
	}
	
	public ItemBoostPacketService() {
		LoggerManager.info("[ItemBoostPacketService]: load service", LoggerType.CONSOLE);
	}
	
	public void usagePremiumPack(Player player, Item item, int day) {
		LoggerManager.info("[ItemBoostPacketService]: test usage premium pack. ItemID: " + item.getItemId() + " PlayerName: " + player.getName(), LoggerType.CONSOLE);
	}
	
	public boolean canUsagePremiumPack(Player player, Item item, int day) {
		return true;
	}
}
