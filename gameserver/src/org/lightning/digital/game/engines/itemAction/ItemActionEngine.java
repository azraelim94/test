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
package org.lightning.digital.game.engines.itemAction;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CountDownLatch;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ItemActionListener;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.GameEngine;

/**
 * @author WeRn
 *
 */
public class ItemActionEngine implements GameEngine {

	private static final Logger log = LoggerFactory.getLogger(ItemActionEngine.class);
	private Map<Integer, GeneralItemActionHandlers> handlers = new HashMap<>();

	@Override
	public void load(CountDownLatch progressLatch) {
		try {
			ItemActionListener ia = new ItemActionListener();
			
			for (Entry<Integer, Class<? extends ItemActionHandler>> i : ia.getItemActionHandlers().entrySet()) {
				if (handlers.containsKey(i.getKey())) {
					log.warn("[ItemActionEngine]: Item action: " + i.getKey().toString() + " is already. Fail load item action.");
					return;
				}
				try {
					GeneralItemActionHandlers action = (GeneralItemActionHandlers) i.getValue().newInstance();
					this.handlers.put(i.getKey(), action);
				} 
				catch (InstantiationException e) {
					throw new GameServerError("[ItemActionEngine]: Failed to initialize ItemActionEngine.", e);
				} 
				catch (IllegalAccessException e) {
					throw new GameServerError("[ItemActionEngine]: Failed to initialize ItemActionEngine.", e);
				}
			}
			log.info("Item Action engine load.");
			log.info("Loaded " + getSize() + " item actions handler.");
        } 
        catch (Exception e) {
            throw new GameServerError("Can't initialize item action handlers.", e);
        } 
        finally {
            if (progressLatch != null)
                progressLatch.countDown();
        }
	}
	  
	@Override
	public void shutdown() {
	    handlers.clear();
	    log.info("Item Action engine shutdown.");
	}

	@Override
	public int getSize() {
		return handlers.size();
	}
	
	private GeneralItemActionHandlers getItemAction(int itemId) {
		GeneralItemActionHandlers action = this.handlers.get(itemId);
		return action;
	}
	
	public void handleItemAction(Player player, Item item) {
		int actionId = DataManager.ITEM_ACTIONS.getItemAction(item.getItemId());
		if (handlers.containsKey(actionId)) {
			GeneralItemActionHandlers action = getItemAction(actionId);
			if (action != null && action instanceof GeneralItemActionHandlers) {
				action.action(player, item);
			} 
			else {
				log.warn("Item Action: " + actionId + ". Fail");
			}
		}

	}
	
	
	public static final ItemActionEngine getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {

		protected static final ItemActionEngine instance = new ItemActionEngine();
	}
	
}
