/*
 * This file is part of Lightning-Digital <aion.lightning-digital.org>.
 *
 *  Lightning-Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning-Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services.custom.playerSet;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerEquipmentSetsDAO;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.enums.ItemGroup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class PlayerEquipmentSetService {

	private static final Logger log = LoggerFactory.getLogger(PlayerEquipmentSetService.class);
	private static final int SPEAK_COOLDOWN_SECONDS = 1;
	private Map<Integer,Long> visitedPlayersCD = new HashMap<Integer, Long>();
	
	public static final PlayerEquipmentSetService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final PlayerEquipmentSetService instance = new PlayerEquipmentSetService();
	}
	
	public PlayerEquipmentSetService() {
		log.info("[PlayerSetServices]: load service");
	}
	
	public void onLogin(Player player) {
		MySQLDataBaseLoader.get(PlayerEquipmentSetsDAO.class).select(player);
	}
	
	public boolean createSet(Player player, String name) {
		if (!player.getEquipmentSets().containsKey(name)) {
			StringBuilder set = new StringBuilder();
			if (player.getEquipment().getEquippedItemsWithoutStigma() == null) {
				return false;
			}
			for(Item i : player.getEquipment().getEquippedItemsWithoutStigma()) {
				if(i.getItemTemplate().getItemGroup() != null && i.getItemTemplate().getItemGroup() == ItemGroup.POWER_SHARDS)
					continue;
				if (player.getEquipment().getEquippedSetItems().size() == 0) {
					return false;
				}
				set.append(i.getEquipmentSlot() + "/" + i.getObjectId() + ",");
			}
			if (MySQLDataBaseLoader.get(PlayerEquipmentSetsDAO.class).add(player, name, set.toString())) {
				EquipmentSet tmpSet = new EquipmentSet(player, name, parseString(set.toString()));
				player.addEquiomentSet(name, tmpSet);
				return true;
			}
		}
		return false;
	}
	
	public boolean deleteSet(Player player, String name) {
		if (player.getEquipmentSets().containsKey(name)) {
			if (MySQLDataBaseLoader.get(PlayerEquipmentSetsDAO.class).delete(player, name)) {
				player.deleteEquiomentSet(name);
				return true;
			}
			else
				return false;
		}
		return false;
	}
	
	public Map<Integer, Integer> parseString(String string) {
		Map<Integer, Integer> tmpMap = new HashMap<>();
		if (string == null || string.equalsIgnoreCase("")) {
			return tmpMap;
		}
		for (String i : string.split(",")) {
			String[] j = i.split("/");
			int itemSlot = Integer.parseInt(j[0]);
			int itemId = Integer.parseInt(j[1]);
			tmpMap.put(itemSlot, itemId);
		}
		return tmpMap;
	}
	
	public boolean canUse(Player player) {
		if(!this.visitedPlayersCD.containsKey(player.getObjectId()))
			return true;
		Long expireTime = this.visitedPlayersCD.get(player.getObjectId());
		if(System.currentTimeMillis() >= expireTime) {
			this.visitedPlayersCD.remove(player.getObjectId());
			return true;
		}
		else
			return false;
	}
	
	public void addCoolDownUse(Player player) {
		if(this.visitedPlayersCD.containsKey(player.getObjectId())) {
			return;
		}
		this.visitedPlayersCD.put(player.getObjectId(), System.currentTimeMillis() + SPEAK_COOLDOWN_SECONDS * 1000);
	}
}
