/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.lightning.digital.login.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.database.dao.GameServersDAO;
import com.lightning.digital.login.model.GameServerInfo;
import com.lightning.digital.sdk.database.MySQLDatabaseFactory;

import core.databaseOld.DB;
import core.databaseOld.ReadStH;

/**
 * @author WeRn
 */
public class GameServersMySQL extends GameServersDAO {
	
	private static final Logger log = LoggerFactory.getLogger(GameServersMySQL.class);
	
	private static final String SELECT = "SELECT * FROM gameservers WHERE id = ?";
	private static final String SELECT2 = "SELECT * FROM gameservers";
	
	@Override
	public int getAccessLevelGameServer(int serverId) {
		int value = 0;
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(SELECT)) {
			stmt.setInt(1, serverId);
			try(ResultSet rset = stmt.executeQuery()) {
				if(rset.next()) {
					value = rset.getInt("access_level");
				}
			}
		}
		catch(SQLException e) {
			log.error("Error while loading access_level for server ID: " + serverId, e);
		}
		return value;
	}

	@Override
	public Map<Byte, GameServerInfo> getAllGameServers() {

		final Map<Byte, GameServerInfo> result = new HashMap<Byte, GameServerInfo>();
		DB.select(SELECT2, new ReadStH() {

			@Override
			public void handleRead(ResultSet resultSet) throws SQLException {
				while (resultSet.next()) {
					byte id = resultSet.getByte("id");
					String ipMask = resultSet.getString("mask");
					String password = resultSet.getString("password");
					int accessLevel = resultSet.getInt("access_level");
					boolean launcher = false;
					if (resultSet.getInt("launcher") == 1) {
						launcher = true;
					}
					GameServerInfo gsi = new GameServerInfo(id, ipMask, password, accessLevel, launcher);
					result.put(id, gsi);
				}
			}
		});
		return result;
	}
}
