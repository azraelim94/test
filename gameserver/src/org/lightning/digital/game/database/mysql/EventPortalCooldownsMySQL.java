/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.database.dao.EventPortalCooldownsDAO;
import org.lightning.digital.game.engines.events.models.EventPortalCooldown;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author WeRn
 */
public class EventPortalCooldownsMySQL extends EventPortalCooldownsDAO {

	private static final Logger log = LoggerFactory.getLogger(EventPortalCooldownsMySQL.class);

	public static final String SELECT_QUERY = "SELECT * FROM `event_portal_cooldowns` WHERE `player_id`=?, `event_id`=?;";
	public static final String SELECT_QUERY_1 = "SELECT * FROM `event_portal_cooldowns` WHERE `player_id`=?;";
	private static final String UPDATE_DATA_QUERY = "UPDATE `event_portal_cooldowns` SET `enter_сount`=? WHERE `event_id`=? AND `player_id`=?;";
	public static final String DELETE_QUERY = "DELETE FROM `event_portal_cooldowns` WHERE `event_id`=? AND `player_id`=?;";
	public static final String INSERT_QUERY = "INSERT INTO `event_portal_cooldowns` (`player_id`, `event_id`, `reuse_time`, `enter_сount`) VALUES (?,?,?,?);";

	@Override
	public Map<Integer, EventPortalCooldown> load(Player player) {
		Map<Integer, EventPortalCooldown> portalCoolDowns = new HashMap<Integer, EventPortalCooldown>();
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY_1)) {
				stmt.setInt(1, player.getObjectId());
				try (ResultSet rset = stmt.executeQuery()) {
					while (rset.next()) {
						int playerId = rset.getInt("player_id");
						int eventId = rset.getInt("event_id");
						long reuseTime = rset.getLong("reuse_time");
						int enterСount = rset.getInt("enter_сount");
						if (reuseTime > System.currentTimeMillis()) {
							portalCoolDowns.put(eventId, new EventPortalCooldown(playerId, eventId, reuseTime, enterСount));
						}
						else {
							delete(player, eventId);
						}
					}
				}
			}
		}
		catch (SQLException e) {
			log.error("Error EventPortalCooldownsMySQL.load", e);
		}
		return portalCoolDowns;
	}

	@Override
	public void create(Player player, int eventId, long reuseTime, int enterCount) {
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(INSERT_QUERY);
			stmt.setInt(1, player.getObjectId());
			stmt.setInt(2, eventId);
			stmt.setLong(3, reuseTime);
			stmt.setInt(4, enterCount);
			stmt.executeUpdate();
		}
		catch (SQLException e) {
			log.error("Error while inserting achievement data. " + e);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
	}

	@Override
	public void delete(Player player, int cooldownId) {
		Connection con = null;
		PreparedStatement stmt = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			stmt = con.prepareStatement(DELETE_QUERY);
			stmt.setInt(1, cooldownId);
			stmt.setInt(2, player.getObjectId());
			stmt.execute();
		}
		catch (SQLException e) {
			log.error("Error EventPortalCooldownsMySQL.deletePortalCooldowns", e);
		}
		finally {
			
			MySQLDatabaseFactory.close(stmt, con);
		}
	}

	@Override
	public void updateEnterCount(Player player, int eventId) {
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(UPDATE_DATA_QUERY);
			EventPortalCooldown cooldown = player.getEventPortalCooldown().get(eventId);
			stmt.setInt(1, cooldown.getEnterCount());
			stmt.setInt(2, eventId);
			stmt.setInt(3, player.getObjectId());
			stmt.executeUpdate();
		}
		catch (SQLException e) {
			log.error("Error in EventPortalCooldownsMySQL.. " + e);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
	}
}
