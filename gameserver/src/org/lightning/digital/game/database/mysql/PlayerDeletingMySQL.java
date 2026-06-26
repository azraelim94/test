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
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.database.dao.PlayerDeletingDAO;
import org.lightning.digital.game.model.account.PlayerDeleting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.DB;
import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author WeRn
 *
 */
public class PlayerDeletingMySQL extends PlayerDeletingDAO {
	
	private static final Logger log = LoggerFactory.getLogger(AccountPassportsMySQL.class);
	private static final String SELECT_QUERY = "SELECT * FROM player_deleting WHERE status=0;";
	private static final String INSERT_QUERY = "INSERT INTO `player_deleting` (player_id, status, start_time, end_time) VALUES (?,?,?,?)";
	public static final String UPDATE_QUERY = "UPDATE player_deleting SET status=1 WHERE player_id=?";
	public static final String DELETE_QUERY = "DELETE FROM player_deleting WHERE player_id=?";
	private static final String SELECT_DELETE_QUERY = "SELECT count(id) as cnt FROM player_deleting WHERE player_id=? AND status=1;";

	@Override
	public Map<Integer, PlayerDeleting> loadRequests() {
		Map<Integer, PlayerDeleting> tmp = new HashMap<>();
		try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY);) {
			try (ResultSet rset = stmt.executeQuery();) {
				while (rset.next()) {
					
					int playerId = rset.getInt("player_id");
					int status = rset.getInt("status");
					Timestamp start = rset.getTimestamp("start_time");
					Timestamp end = rset.getTimestamp("end_time");
					
					PlayerDeleting pd = new PlayerDeleting(playerId, status, start, end);
					tmp.put(playerId, pd);
				}
			}
		}
		catch (SQLException e) {
			log.error("Error PlayerDeletingMySQL.loadRequests.", e);
		}
		return tmp;
	}
	
	@Override
	public boolean isDelete(int playerId) {
		PreparedStatement s = DB.prepareStatement(SELECT_DELETE_QUERY);
		try {
			s.setInt(1, playerId);
			ResultSet rs = s.executeQuery();
			rs.next();
			return rs.getInt("cnt") == 1;
		}
		catch (SQLException e) {
			log.error("Error PlayerDeletingMySQL.isDelete.", e);
			return true;
		}
		finally {
			DB.close(s);
		}
	}

	@Override
	public void createRequest(PlayerDeleting pd) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = conn.prepareStatement(INSERT_QUERY);) {
			ps.setInt(1, pd.getPlayerId());
			ps.setInt(2, pd.getStatus());
			ps.setTimestamp(3, pd.getStartTime());
			ps.setTimestamp(4, pd.getEndTime());
			ps.executeUpdate();
		}
		catch (SQLException e) {
			log.error("Error PlayerDeletingMySQL.createRequest.", e);
		}
	}

	@Override
	public void updateRequest(int playerId) {
		try(Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement(UPDATE_QUERY);) {
			ps.setInt(1, playerId);
			ps.executeUpdate();
		}
		catch (SQLException e) {
			log.error("Error PlayerDeletingMySQL.updateRequest.", e);
		}
	}

	@Override
	public void deleteRequest(PlayerDeleting pd) {
		try(Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement(DELETE_QUERY);) {
			ps.setInt(1, pd.getPlayerId());
			ps.executeUpdate();
		}
		catch (SQLException e) {
			log.error("Error PlayerDeletingMySQL.deleteRequest.", e);
		}
	}

}
