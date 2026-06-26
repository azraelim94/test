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
package org.lightning.digital.game.services.custom.customStorage;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class PlayerStorageService {
	
	private static final Logger log = LoggerFactory.getLogger(PlayerStorageService.class);
	/*
	 * ItemId - IsEnabled
	 */
	private Map<Integer, Boolean> items = new HashMap<>();
	
	public PlayerStorageService() {
		log.info("[PlayerStorageService]: service load.");
		for (CustomStorageItem csi : DataManager.CUSTOM_STORAGE_ITEMS_DATA.getStorageItems()) {
			items.put(csi.getItemId(), csi.isEnabled());
		}
	}
	
	public Map<Integer, Boolean> getItems(){
		return items;
	}
	
	public boolean checkCustomStorageItem(Player player, Item item, boolean sendMessage) {
		if (getItems().containsKey(item.getItemId()) && PvpServerConfig.UNLIMITED_ITEMS_ENABLED) {
			if (getItems().get(item.getItemId()))
				if (sendMessage) {
					TranslationService.getInstance().sendColorMessage(player, Color.RED, "Невозможно продать или удалить стартовые расходные предметы.",
						"It is not possible to sell or remove starting consumables.");
				}
				return true;
		}
		return false;
	}
	
	public static final PlayerStorageService getInstance() {
		return SingletonHolder.instance;
	}
	
	private static class SingletonHolder {
		protected static final PlayerStorageService instance = new PlayerStorageService();
	}
	
}
