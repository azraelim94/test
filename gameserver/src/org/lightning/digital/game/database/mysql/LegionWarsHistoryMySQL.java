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

import org.lightning.digital.game.database.dao.LegionWarsHistoryDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;


/**
 * @author ViAl
 *
 */
public class LegionWarsHistoryMySQL extends LegionWarsHistoryDAO {

	private static final Logger log = LoggerFactory.getLogger(LegionWarsHistoryMySQL.class);
	private static final String INSERT_QUERY = "INSERT INTO legion_wars_history(legion_id1, legion_id2, action, action_date) VALUES (?,?,?,?)";
	
	@Override
	public void storeHistory(int legion1Id, int legion2Id, String action) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(INSERT_QUERY)) {
			stmt.setInt(1, legion1Id);
			stmt.setInt(2, legion2Id);
			stmt.setString(3, action);
			stmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
			stmt.execute();
		}
		catch(Exception e) {
			log.error("Error while inserting legion wars history", e);
		}
	}

}
