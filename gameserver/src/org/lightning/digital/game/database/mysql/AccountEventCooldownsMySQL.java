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

import org.lightning.digital.game.database.dao.AccountEventCooldownsDAO;
import org.lightning.digital.game.engines.events.models.AccountEventCooldown;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author WeRn
 */
public class AccountEventCooldownsMySQL extends AccountEventCooldownsDAO {

	private static final Logger log = LoggerFactory.getLogger(AccountEventCooldownsMySQL.class);

	private static final String SELECT_QUERY = "SELECT * FROM `account_event_cooldowns` WHERE `account_id`=?;";
	private static final String UPDATE_QUERY = "UPDATE `account_event_cooldowns` SET `enter_сount`=? WHERE `event_id`=? AND `account_id`=?;";
	private static final String DELETE_QUERY = "DELETE FROM `account_event_cooldowns` WHERE `event_id`=? AND `account_id`=?;";
	private static final String INSERT_QUERY = "INSERT INTO `account_event_cooldowns` (`account_id`, `event_id`, `reuse_time`, `enter_сount`) VALUES (?,?,?,?);";
	private static final String DELETE_QUERY_2 = "DELETE FROM `account_event_cooldowns` WHERE event_id=8000 OR event_id=8001 OR event_id=8002 OR event_id=8003;";
	
	@Override
	public Map<Integer, AccountEventCooldown> load(Player player) {
		Map<Integer, AccountEventCooldown> portalCoolDowns = new HashMap<Integer, AccountEventCooldown>();
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY)) {
				stmt.setInt(1, player.getPlayerAccount().getId());
				try (ResultSet rset = stmt.executeQuery()) {
					while (rset.next()) {
						int accountId = rset.getInt("account_id");
						int eventId = rset.getInt("event_id");
						long reuseTime = rset.getLong("reuse_time");
						int enterСount = rset.getInt("enter_сount");
						if (reuseTime > System.currentTimeMillis()) {
							portalCoolDowns.put(eventId, new AccountEventCooldown(accountId, eventId, reuseTime, enterСount));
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
			stmt.setInt(1, player.getPlayerAccount().getId());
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
			stmt.setInt(2, player.getPlayerAccount().getId());
			stmt.execute();
		}
		catch (SQLException e) {
			log.error("Error EventPortalCooldownsMySQL.delete", e);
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
			stmt = conn.prepareStatement(UPDATE_QUERY);
			AccountEventCooldown cooldown = player.getAccountEventCooldown().get(eventId);
			stmt.setInt(1, cooldown.getEnterCount());
			stmt.setInt(2, eventId);
			stmt.setInt(3, player.getPlayerAccount().getId());
			stmt.executeUpdate();
		}
		catch (SQLException e) {
			log.error("Error in EventPortalCooldownsMySQL.. " + e);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
	}

	@Override
	public void deleteDailyCooldown() {
		Connection con = null;
		PreparedStatement stmt = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			stmt = con.prepareStatement(DELETE_QUERY_2);
			stmt.execute();
		}
		catch (SQLException e) {
			log.error("Error EventPortalCooldownsMySQL.deleteDailyCooldown", e);
		}
		finally {
			
			MySQLDatabaseFactory.close(stmt, con);
		}
	}
}
