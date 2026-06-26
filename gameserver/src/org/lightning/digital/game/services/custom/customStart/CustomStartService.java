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
package org.lightning.digital.game.services.custom.customStart;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemId;
import org.lightning.digital.game.model.money.MoneyController;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class CustomStartService {

	private static final Logger log = LoggerFactory.getLogger(CustomStartService.class);
	
	public CustomStartService() {
		log.info("[CustomStartService]: load service.");
	}
	
	public void onLoad(Player player) {
		if (player.getRace() == Race.ELYOS) {
			CustomStart cs = DataManager.CUSTOM_START_DATA.getElyosCustomStart(player.getPlayerClass());
			if (cs == null)
				return;
			
			for (CustomItem ci : cs.getCustomItem()) {
				ItemService.addItem(player, ci.getId(), ci.getCount());
			}
			
			if (cs.getKinah() != 0)
				ItemService.addItem(player, ItemId.KINAH.value(), cs.getKinah());
			
			if (cs.getToll() != 0)
				MoneyController.increaseMoney(player, cs.getToll());
			
			if (cs.getAp() != 0)
				AbyssPointsService.getInstance().increase(player, cs.getAp());
			
			if (cs.getGp() != 0)
				GloryPointsService.getInstance().increase(player, cs.getGp());
			
			log.info("Player: " + player.getName() + "added novice items and other points");
		}
		if (player.getRace() == Race.ASMODIANS) {
			CustomStart cs = DataManager.CUSTOM_START_DATA.getAsmodiansCustomStart(player.getPlayerClass());
			if (cs == null)
				return;
			
			for (CustomItem ci : cs.getCustomItem()) {
				ItemService.addItem(player, ci.getId(), ci.getCount());
			}
			
			if (cs.getKinah() != 0)
				ItemService.addItem(player, ItemId.KINAH.value(), cs.getKinah());
			
			if (cs.getToll() != 0)
				MoneyController.increaseMoney(player, cs.getToll());
			
			if (cs.getAp() != 0)
				AbyssPointsService.getInstance().increase(player, cs.getAp());
			
			if (cs.getGp() != 0)
				GloryPointsService.getInstance().increase(player, cs.getGp());
			
			log.info("Player: " + player.getName() + "added novice items and other points");
		}
	}
	
	public static final CustomStartService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final CustomStartService instance = new CustomStartService();
	}
}
