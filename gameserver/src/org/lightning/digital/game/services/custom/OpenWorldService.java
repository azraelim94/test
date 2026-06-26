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
package org.lightning.digital.game.services.custom;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Future;

import org.lightning.digital.game.configs.main.OpenWorldConfig;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.world.WorldMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class OpenWorldService {
	
	private static final Logger log = LoggerFactory.getLogger(OpenWorldService.class);
	@SuppressWarnings("unused")
	private Future<?> ratingInfoTask;
	private Map<Integer, Race> players = new HashMap<>();
	
	public OpenWorldService() {
		if (!isEnabled())
			log.info("[OpenWorldService]: The service is disabled.");
		else
			log.info("[OpenWorldService]: Load service.");
	}
	
	private boolean isEnabled() {
		return OpenWorldConfig.OPEN_WORLD_ENABLE;
	}
	
	public void onCreateWorld(WorldMap map) {
		if (!isEnabled()) {
			return;
		}
		
	}
	
	public void onEnterWorld(Player player) {
		if (!isEnabled()) {
			return;
		}
		// Добавление игрока в список игроков OW локации
		if (!this.players.containsKey(player.getObjectId())) {
			players.put(player.getObjectId(), player.getRace());
		}
	}
	
//	private void startRatingTask() {
//		this.ratingInfoTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
//			List<Integer> topPlayers = points.getTopPlayers();
//			for(int i = 0; i < topPlayers.size(); i++) {
//				Player player = instance.getPlayer(topPlayers.get(i));
//				if(player == null)
//					continue;
//				TranslationService.getInstance().sendYellowMessage(player, "Ваше место в рейтинге OW локации: " + (i + 1));
//			}
//		}, RATING_SHOW_INTERVAL, RATING_SHOW_INTERVAL);
//	}
//	
//	private void stopRatingTask() {
//		if(this.ratingInfoTask != null) {
//			this.ratingInfoTask.cancel(false);
//			this.ratingInfoTask = null;
//		}
//	}
	
	public static final OpenWorldService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final OpenWorldService instance = new OpenWorldService();
	}
}
