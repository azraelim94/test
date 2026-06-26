/*
 * This file is part of aion-lightning <aion-lightning.com>.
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
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.database.dao.TownDAO;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.town.Town;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author ViAl
 */
public class TownMySQL extends TownDAO {

	private static final Logger log = LoggerFactory.getLogger(TownMySQL.class);
	private static final String SELECT_QUERY = "SELECT * FROM `towns` WHERE `race` = ?";
	private static final String INSERT_QUERY = "INSERT INTO `towns`(`id`,`level`,`points`, `race`) VALUES (?,?,?,?)";
	private static final String UPDATE_QUERY = "UPDATE `towns` SET `level` = ?, `points` = ?, `level_up_date` = ? WHERE `id` = ?";

	@Override
	public Map<Integer, Town> load(Race race) {
		Map<Integer, Town> towns = new HashMap<Integer, Town>();
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY)) {
				stmt.setString(1, race.toString());
				try (ResultSet rset = stmt.executeQuery()) {
					while (rset.next()) {
						int id = rset.getInt("id");
						int level = rset.getInt("level");
						int points = rset.getInt("points");
						Timestamp levelUpDate = rset.getTimestamp("level_up_date");
						Town town = new Town(id, level, points, race, levelUpDate);
						towns.put(town.getId(), town);
					}
				}
			}
		}
		catch (SQLException e) {
			log.error("Can't load towns info. " + e);
		}
		return towns;
	}

	@Override
	public void store(Town town) {
		switch (town.getPersistentState()) {
			case NEW:
				insertTown(town);
				break;
			case UPDATE_REQUIRED:
				updateTown(town);
				break;
		}
	}

	private void insertTown(Town town) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(INSERT_QUERY)) {
				stmt.setInt(1, town.getId());
				stmt.setInt(2, town.getLevel());
				stmt.setInt(3, town.getPoints());
				stmt.setString(4, town.getRace().toString());
				stmt.executeUpdate();
				town.setPersistentState(PersistentState.UPDATED);
			}
		}
		catch (SQLException e) {
			log.error("Can insert new town into database! Town id:" + town.getId() + ". " + e);
		}
	}

	private void updateTown(Town town) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(UPDATE_QUERY)) {
				stmt.setInt(1, town.getLevel());
				stmt.setInt(2, town.getPoints());
				stmt.setTimestamp(3, town.getLevelUpDate());
				stmt.setInt(4, town.getId());
				stmt.executeUpdate();
				town.setPersistentState(PersistentState.UPDATED);
			}
		}
		catch (SQLException e) {
			log.error("Can insert new town into database! Town id:" + town.getId() + ". " + e);
		}
	}
}
