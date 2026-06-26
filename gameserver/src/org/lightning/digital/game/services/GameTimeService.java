/*
 * This file is part of aion-unique <aion-unique.org>.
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
package org.lightning.digital.game.services;

import java.util.Iterator;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_GAME_TIME;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.gametime.GameTimeManager;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer
 */
public class GameTimeService {

	private static Logger log = LoggerFactory.getLogger(GameTimeService.class);

	public static final GameTimeService getInstance() {
		return SingletonHolder.instance;
	}

	private final static int GAMETIME_UPDATE = 3 * 60000;

	private GameTimeService() {
		/**
		 * Update players with current game time
		 */
		ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			log.info("Sending current game time to all players");
			Iterator<Player> iterator = World.getInstance().getPlayersIterator();
			while (iterator.hasNext()) {
				Player next = iterator.next();
				PacketSendUtility.sendPacket(next, new SM_GAME_TIME());
			}
			// Save game time.
			GameTimeManager.saveTime();
		}, GAMETIME_UPDATE, GAMETIME_UPDATE);

		log.info("GameTimeService started. Update interval:" + GAMETIME_UPDATE);
	}

	private static class SingletonHolder {

		protected static final GameTimeService instance = new GameTimeService();
	}
}
