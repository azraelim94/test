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
package org.lightning.digital.game.services.player;

import java.sql.Timestamp;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class PlayerReturningService {

	private static final Logger log = LoggerFactory.getLogger(PlayerReturningService.class);
	private static final PlayerReturningService instance = new PlayerReturningService();
	
	public PlayerReturningService() {
		log.info("[PlayerReturningService]: Load service.");
	}
	
	public void onEnterWorld(Player player) {
		Timestamp lastOnline = player.getCommonData().getLastOnline();
		long needOffline = 7 * 24 * 60 * 60 * 1000;
		
		if (lastOnline.getTime() + needOffline < System.currentTimeMillis()) {
			ItemService.addItem(player, 188090044, 1);
			TranslationService.getInstance().sendTranslationMessage(player, 100042);
		}
	}
	
	
	public static PlayerReturningService getInstance() {
		return instance;
	}
}
