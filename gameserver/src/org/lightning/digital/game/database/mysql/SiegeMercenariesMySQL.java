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

import org.lightning.digital.game.database.dao.SiegeMercenariesDAO;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.services.MercenariesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;


/**
 * @author ViAl
 *
 */
public class SiegeMercenariesMySQL extends SiegeMercenariesDAO {

	private static final Logger log = LoggerFactory.getLogger(SiegeMercenariesMySQL.class);
	
	private static final String SELECT_QUERY = "SELECT * FROM siege_mercenaries";
	private static final String DELETE_QUERY = "DELETE FROM siege_mercenaries WHERE location_id=? AND zone_id=?";
	private static final String INSERT_QUERY = "INSERT INTO siege_mercenaries(location_id, zone_id, race) VALUES (?,?,?)";
	
	@Override
	public void loadActiveMercenaries() {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(SELECT_QUERY); ResultSet rset = stmt.executeQuery();) {
			while(rset.next()) {
				int locationId = rset.getInt("location_id");
				int zoneId = rset.getInt("zone_id");
				Race race = Race.valueOf(rset.getString("race"));
				MercenariesService.loadMercenaries(locationId, zoneId, race);
			}
		}
		catch(Exception e) {
			log.error("Error while loading mercenaries", e);
		}
	}

	@Override
	public void deleteMercenaries(int locationId, int zoneId) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(DELETE_QUERY);) {
			stmt.setInt(1, locationId);
			stmt.setInt(2, zoneId);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error while deleting mercenaries, location "+locationId+", zone "+zoneId, e);
		}
	}

	@Override
	public void insertMercenaries(int locationId, int zoneId, Race race) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(INSERT_QUERY)) {
			stmt.setInt(1, locationId);
			stmt.setInt(2, zoneId);
			stmt.setString(3, race.toString());
			stmt.execute();
		}
		catch(Exception e) {
			log.error("Error while inserting mercenaries, location "+locationId+", zone "+zoneId+", race "+race, e);
		}
	}
}
