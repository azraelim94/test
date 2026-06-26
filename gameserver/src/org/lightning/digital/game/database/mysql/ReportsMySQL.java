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
import java.sql.Timestamp;

import org.lightning.digital.game.database.dao.ReportsDAO;
import org.lightning.digital.game.services.custom.report.ReportAction;
import org.lightning.digital.game.services.custom.report.ReportReason;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;


/**
 * @author ViAl
 *
 */
public class ReportsMySQL extends ReportsDAO {

	private static final Logger log = LoggerFactory.getLogger(ReportsMySQL.class);
	
	private static final String INSERT_QUERY = "INSERT INTO reports(reporter_id, reported_id, action, reason, description, date) VALUES (?, ?, ?, ?, ?, ?)";

	@Override
	public void store(int reporterId, int reportedId, ReportAction action, ReportReason reason, String description, Timestamp time) {
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(INSERT_QUERY);
			stmt.setInt(1, reporterId);
			stmt.setInt(2, reportedId);
			stmt.setString(3, action.toString());
			stmt.setString(4, reason.toString());
			stmt.setString(5, description.toString());
			stmt.setTimestamp(6, time);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error in MySQL5ReportsDAO.store", e);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
	}

}
