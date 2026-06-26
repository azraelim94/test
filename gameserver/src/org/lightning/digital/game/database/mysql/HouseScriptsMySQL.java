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
import java.sql.Types;

import org.lightning.digital.game.database.dao.HouseScriptsDAO;
import org.lightning.digital.game.model.gameobjects.player.PlayerScripts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author Rolandas
 */
public class HouseScriptsMySQL extends HouseScriptsDAO {

	private static Logger log = LoggerFactory.getLogger(HouseScriptsMySQL.class);

	public static final String INSERT_QUERY = "INSERT INTO `house_scripts` (`house_id`,`index`,`script`) VALUES (?,?,?)";
	public static final String UPDATE_QUERY = "UPDATE `house_scripts` SET `script`=? WHERE `house_id`=? AND `index`=?";
	public static final String DELETE_QUERY = "DELETE FROM `house_scripts` WHERE `house_id`=? AND `index`=?";
	private static final String SELECT_QUERY = "SELECT `index`,`script` FROM `house_scripts` WHERE `house_id`=?";

	@Override
	public void addScript(int houseId, int position, String scriptXML) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(INSERT_QUERY)) {
				stmt.setInt(1, houseId);
				stmt.setInt(2, position);
				if (scriptXML == null)
					stmt.setNull(3, Types.LONGNVARCHAR);
				else
					stmt.setString(3, scriptXML);
				stmt.executeUpdate();
			}
		}
		catch (Exception e) {
			log.error("Could not save script data for houseId: " + houseId + " from DB: " + e.getMessage(), e);
		}
	}

	@Override
	public PlayerScripts getPlayerScripts(int houseId) {
		PlayerScripts scripts = new PlayerScripts(houseId);
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY)) {
				stmt.setInt(1, houseId);
				try (ResultSet rset = stmt.executeQuery()) {
					while (rset.next()) {
						int position = rset.getInt("index");
						String scriptXML = rset.getString("script");
						scripts.addScript(position, scriptXML);
					}
				}
			}
		}
		catch (Exception e) {
			log.error("Could not restore script data for houseId: " + houseId + " from DB: " + e.getMessage(), e);
		}
		return scripts;
	}

	@Override
	public void updateScript(int houseId, int position, String scriptXML) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(UPDATE_QUERY)) {
				if (scriptXML == null)
					stmt.setNull(1, Types.LONGNVARCHAR);
				else
					stmt.setString(1, scriptXML);
				stmt.setInt(2, houseId);
				stmt.setInt(3, position);
				stmt.executeUpdate();
			}
		}
		catch (Exception e) {
			log.error("Could not save script data for houseId: " + houseId + " from DB: " + e.getMessage(), e);
		}
	}

	@Override
	public void deleteScript(int houseId, int position) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(DELETE_QUERY)) {
				stmt.setInt(1, houseId);
				stmt.setInt(2, position);
				stmt.executeUpdate();
			}
		}
		catch (Exception e) {
			log.error("Could not delete script for houseId: " + houseId + " from DB: " + e.getMessage(), e);
		}
	}
}
