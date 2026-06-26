/*
 * This file is part of aion-lightning <aion-lightning.org>.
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
package org.lightning.digital.game.services.player;

import org.lightning.digital.game.configs.main.EventsConfig;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemId;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.knownlist.Visitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Source
 */
public class PlayerEventService {

	private static final Logger log = LoggerFactory.getLogger(PlayerEventService.class);

	private PlayerEventService() {

		final EventCollector visitor = new EventCollector();
		ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> { World.getInstance().doOnAllPlayers(visitor); }, EventsConfig.EVENT_PERIOD * 60000, EventsConfig.EVENT_PERIOD * 60000);
	}

	private static final class EventCollector implements Visitor<Player> {

		@Override
		public void visit(Player player) {
//			int membership = player.getClientConnection().getAccount().getMembership();
			int membership = 0;
			int rate = EventsConfig.EVENT_REWARD_MEMBERSHIP_RATE ? membership + 1 : 1; 
			long count = EventsConfig.EVENT_ITEM_COUNT * rate;
			if (membership >= EventsConfig.EVENT_REWARD_MEMBERSHIP) {
				try {
					int itemToReward = player.getRace() == Race.ELYOS ? EventsConfig.EVENT_ITEM_ELYOS : EventsConfig.EVENT_ITEM_ASMO;
					if (itemToReward == ItemId.KINAH.value()) {
						player.getInventory().increaseKinah(count);
					}
					else {
						if (player.getInventory().isFull()) {
							log.warn("[EventReward] player " + player.getName() + " tried to receive item with full inventory.");
						}
						else {
							ItemService.addItem(player, itemToReward, count);
						}
					}
				}
				catch (Exception ex) {
					log.error("Exception during event rewarding of player " + player.getName(), ex);
				}
			}
		}

	};

	public static PlayerEventService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {

		protected static final PlayerEventService instance = new PlayerEventService();
	}

}
