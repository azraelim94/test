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

import java.util.Iterator;
import java.util.List;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.InventoryDAO;
import org.lightning.digital.game.database.dao.ItemStoneListDAO;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.team.legion.Legion;
import org.lightning.digital.game.services.LegionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class LegionStorageUpdateTask implements Runnable {
	
	private static final Logger log = LoggerFactory.getLogger(LegionStorageUpdateTask.class);

	@Override
	public void run() {
		log.info("Legion WH update task started.");
		long startTime = System.currentTimeMillis();
		Iterator<Legion> legionsIterator = LegionService.getInstance().getCachedLegionIterator();
		int legionWhUpdated = 0;
		while (legionsIterator.hasNext()) {
			Legion legion = legionsIterator.next();
			List<Item> allItems = legion.getLegionWarehouse().getItemsWithKinah();
			allItems.addAll(legion.getLegionWarehouse().getDeletedItems());
			try {
				/**
				 * 1. save items first
				 */
				MySQLDataBaseLoader.get(InventoryDAO.class).store(allItems, null, null, legion.getLegionId());

				/**
				 * 2. save item stones
				 */
				MySQLDataBaseLoader.get(ItemStoneListDAO.class).save(allItems);
			}
			catch (Exception ex) {
				log.error("Exception during periodic saving of legion WH", ex);
			}

			legionWhUpdated++;
		}
		long workTime = System.currentTimeMillis() - startTime;
		log.info("Legion WH update: " + workTime + " ms, legions: " + legionWhUpdated + ".");
	}
}
