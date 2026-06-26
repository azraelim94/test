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
package org.lightning.digital.game.tasks;

import java.util.List;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.InventoryDAO;
import org.lightning.digital.game.model.gameobjects.Item;

/**
 * @author WeRn
 *
 */
public class ExchangeOpSaveTask implements Runnable {

	private int player1Id;
	private int player2Id;
	private List<Item> player1Items;
	private List<Item> player2Items;

	/**
	 * @param player1Id
	 * @param player2Id
	 * @param player1Items
	 * @param player2Items
	 */
	public ExchangeOpSaveTask(int player1Id, int player2Id, List<Item> player1Items, List<Item> player2Items) {
		this.player1Id = player1Id;
		this.player2Id = player2Id;
		this.player1Items = player1Items;
		this.player2Items = player2Items;
	}

	@Override
	public void run() {
		MySQLDataBaseLoader.get(InventoryDAO.class).store(player1Items, player1Id);
		MySQLDataBaseLoader.get(InventoryDAO.class).store(player2Items, player2Id);
	}
}
