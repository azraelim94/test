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

import org.lightning.digital.game.database.dao.PlayerStartDAO;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author WeRn
 *
 */
public class PlayerStartMySQL extends PlayerStartDAO {
	
	private static final Logger log = LoggerFactory.getLogger(PlayerStartMySQL.class);
	
	private static final String INSERT_QUERY = "INSERT INTO player_start (player_id, account_id, status) VALUES (?, ?, ?);";
	private static final String SELECT_QUERY = "SELECT status FROM player_start WHERE player_id = ?;";
	private static final String UPDATE_QUERY = "UPDATE player_start SET status = 1 WHERE player_id = ?;";
	
	@Override
	public void add(Player player) {
		if (select(player) != -1) {
			return;
		}
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(INSERT_QUERY)) {
			stmt.setInt(1, player.getObjectId());
			stmt.setInt(2, player.getPlayerAccount().getId());
			stmt.setInt(3, 0);
			stmt.executeUpdate();
		}
		catch(SQLException e) {
			log.error("Error while adding player class changes - player ID: " + player.getObjectId(), e);
		}
	}

	@Override
	public int select(Player player) {
		int status = -1;
		try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY)) {
			stmt.setInt(1, player.getObjectId());
			try (ResultSet rset = stmt.executeQuery()) {
				int pointsResult = 0;
				if (rset.next()) {
					pointsResult = rset.getInt("status");
				}
				status = pointsResult;
			}
		}
		catch (SQLException e) {
			log.error("Could not get player class changes player ID: " + player.getObjectId(), e);
		}
		return status;
	}

	@Override
	public void update(Player player) {
		try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(UPDATE_QUERY)) {
			stmt.setInt(1, player.getObjectId());
			stmt.execute();
		}
		catch (SQLException e) {
			log.error("Error while update player class changes - player ID: " + player.getObjectId(), e);
			return;
		}
		return;
	}
}
