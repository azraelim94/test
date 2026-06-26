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

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerEventRatingDAO;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class LadersUpdateTask implements Runnable {

	private static final Logger log = LoggerFactory.getLogger(LadersUpdateTask.class);
	private final Player player;

	public LadersUpdateTask(Player player) {
		this.player = player;
	}

	@Override
	public void run() {
		if (getPlayer() != null) {
			try {
				MySQLDataBaseLoader.get(PlayerEventRatingDAO.class).store(player);
			} catch (Exception ex) {
				log.error("Error in LadersUpdateTask.run", ex);
			}
		}
	}

	public Player getPlayer() {
		return player;
	}
}
