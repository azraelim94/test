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

import org.lightning.digital.game.database.dao.PlayerTasksDAO;
import org.lightning.digital.game.services.player.tasks.PlayerTask;
import org.lightning.digital.game.services.player.tasks.PlayerTasksService;
import org.lightning.digital.game.services.player.tasks.TaskType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.DB;
import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author WeRn
 *
 */
public class PlayerTasksMySQL extends PlayerTasksDAO {
	
	private static final Logger log = LoggerFactory.getLogger(PlayerTasksMySQL.class);
	private static final String SELECT_QUERY = "SELECT * FROM player_tasks;";
	private static final String INSERT_QUERY = "INSERT INTO player_tasks (id, player_id, task_type, start_time, end_time) VALUES (?,?,?,?,?)";
	public static final String DELETE_QUERY = "DELETE FROM player_tasks WHERE id=?";

	@Override
	public void loadTasks() {
		try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY);) {
			try (ResultSet rset = stmt.executeQuery();) {
				while (rset.next()) {
					int taskId = rset.getInt("id");
					int playerId = rset.getInt("player_id");
					TaskType taskType = TaskType.valueOf(rset.getString("task_type"));
					Timestamp start = rset.getTimestamp("start_time");
					Timestamp end = rset.getTimestamp("end_time");
					PlayerTasksService.getInstance().loadTask(taskId, playerId, taskType, start, end);
				}
			}
		}
		catch (SQLException e) {
			log.error("Error PlayerTasksMySQL.loadTasks.", e);
		}
	}

	@Override
	public void createTask(PlayerTask pt) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = conn.prepareStatement(INSERT_QUERY);) {
			ps.setInt(1, pt.getId());
			ps.setInt(2, pt.getPlayerId());
			ps.setString(3, pt.getTaskType().toString());
			ps.setTimestamp(4, pt.getStartTime());
			ps.setTimestamp(5, pt.getEndTIme());
			ps.executeUpdate();
		}
		catch (SQLException e) {
			log.error("Error PlayerTasksMySQL.createTask.", e);
		}
	}

	@Override
	public void deleteTask(int taskId) {
		try(Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement(DELETE_QUERY);) {
			ps.setInt(1, taskId);
			ps.executeUpdate();
		}
		catch (SQLException e) {
			log.error("Error PlayerTasksMySQL.deleteTask.", e);
		}
	}
	
	@Override
	public int[] getUsedIDs() {
		PreparedStatement statement = DB.prepareStatement("SELECT id FROM player_tasks", ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
		try {
			ResultSet rs = statement.executeQuery();
			rs.last();
			int count = rs.getRow();
			rs.beforeFirst();
			int[] ids = new int[count];
			for (int i = 0; i < count; i++) {
				rs.next();
				ids[i] = rs.getInt("id");
			}
			return ids;
		}
		catch (SQLException e) {
			log.error("Can't get list of id's from players table", e);
		}
		finally {
			DB.close(statement);
		}

		return new int[0];
	}

}
