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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lightning.digital.game.database.dao.CommandsAccessDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;


/**
 * @author ViAl
 *
 */
public class CommandsAccessMySQL extends CommandsAccessDAO {

	private static final Logger log = LoggerFactory.getLogger(CommandsAccessMySQL.class);
	
	private static final String LOAD_QUERY = "SELECT * FROM commands_access";
	private static final String INSERT_QUERY = "INSERT INTO commands_access(player_id, command) VALUES (?,?)";
	private static final String DELETE_QUERY = "DELETE FROM commands_access WHERE player_id = ? AND command = ?";
	private static final String DELETE_ALL_QUERY = "DELETE FROM commands_access WHERE player_id = ?";
	
	@Override
	public Map<Integer, List<String>> loadAccesses() {
		Map<Integer, List<String>> accesses = new HashMap<Integer, List<String>>();
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(LOAD_QUERY); ResultSet rset = stmt.executeQuery()) {
			while(rset.next()) {
				int playerId = rset.getInt("player_id");
				String command = rset.getString("command");
				if(!accesses.containsKey(playerId)) {
					accesses.put(playerId, new ArrayList<String>());
				}
				accesses.get(playerId).add(command);
			}
		}
		catch(Exception e) {
			log.error("Error while loading commands accesses.", e);
		}
		return accesses;
	}

	@Override
	public void addAccess(int playerId, String commandName) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(INSERT_QUERY)) {
			stmt.setInt(1, playerId);
			stmt.setString(2, commandName);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error while adding access on command "+commandName+" to player "+playerId, e);
		}
	}

	@Override
	public void removeAccess(int playerId, String commandName) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(DELETE_QUERY)) {
			stmt.setInt(1, playerId);
			stmt.setString(2, commandName);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error while removing access on command "+commandName+" from player "+playerId, e);
		}
	}

	@Override
	public void removeAllAccesses(int playerId) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(DELETE_ALL_QUERY)) {
			stmt.setInt(1, playerId);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error while removing all accesses from player "+playerId, e);
		}
	}

}
