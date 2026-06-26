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
import org.lightning.digital.game.database.dao.AbyssRankDAO;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.PlayerQuestListDAO;
import org.lightning.digital.game.database.dao.PlayerSkillListDAO;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.house.House;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class PlayerUpdateTask implements Runnable {

	private static final Logger log = LoggerFactory.getLogger(PlayerUpdateTask.class);
	private final int playerId;

	public PlayerUpdateTask(int playerId) {
		this.playerId = playerId;
	}

	@Override
	public void run() {
		Player player = World.getInstance().findPlayer(playerId);
		if (player != null) {
			try {
				MySQLDataBaseLoader.get(AbyssRankDAO.class).storeAbyssRank(player);
				MySQLDataBaseLoader.get(PlayerSkillListDAO.class).storeSkills(player);
				MySQLDataBaseLoader.get(PlayerQuestListDAO.class).store(player);
				MySQLDataBaseLoader.get(PlayerDAO.class).storePlayer(player);
				for (House house : player.getHouses())
					house.save();
			}
			catch (Exception ex) {
				log.error("Exception during periodic saving of player " + player.getName(), ex);
			}
		}

	}
}
