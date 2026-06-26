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

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.BrokerDAO;
import org.lightning.digital.game.database.dao.InventoryDAO;
import org.lightning.digital.game.model.gameobjects.BrokerItem;
import org.lightning.digital.game.model.gameobjects.Item;

/**
 * @author WeRn
 *
 */
public class BrokerOpSaveTask implements Runnable {

	private BrokerItem brokerItem;
	private Item item;
	private Item kinahItem;
	private int playerId;

	public BrokerOpSaveTask(BrokerItem brokerItem, Item item, Item kinahItem, int playerId) {
		this.brokerItem = brokerItem;
		this.item = item;
		this.kinahItem = kinahItem;
		this.playerId = playerId;
	}

	public BrokerOpSaveTask(BrokerItem brokerItem) {
		this.brokerItem = brokerItem;
	}

	@Override
	public void run() {
		// first save item for FK consistency
		if (item != null)
			MySQLDataBaseLoader.get(InventoryDAO.class).store(item, playerId);
		if (brokerItem != null)
			MySQLDataBaseLoader.get(BrokerDAO.class).store(brokerItem);
		if (kinahItem != null)
			MySQLDataBaseLoader.get(InventoryDAO.class).store(kinahItem, playerId);
	}
}
