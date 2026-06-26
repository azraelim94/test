/*
 * This file is part of aion-unique <aionu-unique.com>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.database.dao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Equipment;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.model.items.storage.StorageType;

import com.aionemu.commons.database.IDFactoryAwareDAO;

/**
 * @author ATracer
 */
public abstract class InventoryDAO implements IDFactoryAwareDAO {

	/**
	 * @param playerId
	 * @param storageType
	 * @return IStorage
	 */
	public abstract Storage loadStorage(int playerId, StorageType storageType);
	public abstract List<Item> loadStorageDirect(int playerId, StorageType storageType);
	/**
	 * @param player
	 * @return Equipment
	 */
	public abstract Equipment loadEquipment(Player player);

	/**
	 * @param playerId
	 * @return
	 */
	public abstract List<Item> loadEquipment(int playerId);

	public abstract boolean store(Player player);

	public abstract boolean store(Item item, Player player);

	public boolean store(Item item, int playerId){
		return store(Collections.singletonList(item), playerId);
	}

	public abstract boolean store(List<Item> items, int playerId);

	/**
	 * @param item
	 */
	public boolean store(Item item, Integer playerId, Integer accountId, Integer legionId){
		List<Item> temp = new ArrayList<>();
		temp.add(item);
		return store(temp, playerId, accountId, legionId);
	}

	public abstract boolean store(List<Item> items, Integer playerId, Integer accountId, Integer legionId);

	/**
	 * @param playerId
	 */
	public abstract boolean deletePlayerItems(int playerId);
	
	public abstract void deleteAccountWH(int accountId);

	@Override
	public String getClassName() {
		return InventoryDAO.class.getName();
	}
}
