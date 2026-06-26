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
import java.util.Set;
import java.util.TreeSet;

import org.lightning.digital.game.database.dao.LegionWarsDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;


/**
 * @author ViAl
 *
 */
public class LegionWarsMySQL extends LegionWarsDAO {

	private static final Logger log = LoggerFactory.getLogger(LegionWarsMySQL.class);
	private static final String SELECT_QUERY = "SELECT legion_id1, legion_id2 FROM legion_wars WHERE legion_id1 = ? OR legion_id2=?";
	private static final String INSERT_QUERY = "INSERT INTO legion_wars(legion_id1, legion_id2) VALUES (?, ?)";
	private static final String DELETE_QUERY = "DELETE FROM legion_wars WHERE legion_id1 = ? AND legion_id2 = ?";
	private static final String SELECT_COUNT_QUERY = "SELECT COUNT(*) AS count FROM legion_wars";
	private static final String DELETE_ON_DISBAND_QUERY = "DELETE FROM legion_wars WHERE legion_id1 = ? OR legion_id2 = ?";
	
	@Override
	public Set<Integer> loadLegionWars(int legionId) {
		Set<Integer> wars = new TreeSet<Integer>();
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(SELECT_QUERY)) {
			stmt.setInt(1, legionId);
			stmt.setInt(2, legionId);
			try(ResultSet rset = stmt.executeQuery()) {
				while(rset.next()) {
					int legionId1 = rset.getInt("legion_id1");
					int legionId2 = rset.getInt("legion_id2");
					if(legionId1 != legionId)
						wars.add(legionId1);
					if(legionId2 != legionId)
						wars.add(legionId2);
				}
			}
		}
		catch(Exception e) {
			log.error("Error while loading legion wars for legion:"+legionId, e);
		}
		return wars;
	}

	@Override
	public void insertLegionWar(int legionId1, int legionId2) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(INSERT_QUERY)) {
			stmt.setInt(1, legionId1);
			stmt.setInt(2, legionId2);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error while inserting legion war, legionId1:"+legionId1+", legionId2"+legionId2, e);
		}
	}

	@Override
	public void deleteLegionWar(int legionId1, int legionId2) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(DELETE_QUERY)) {
			stmt.setInt(1, legionId1);
			stmt.setInt(2, legionId2);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error while deleting legion war, legionId1:"+legionId1+", legionId2"+legionId2, e);
		}
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(DELETE_QUERY)) {
			stmt.setInt(1, legionId2);
			stmt.setInt(2, legionId1);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error while deleting legion war, legionId1:"+legionId1+", legionId2"+legionId2, e);
		}
	}
	
	@Override
	public void onLegionDisband(int legionId) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(DELETE_ON_DISBAND_QUERY)) {
			stmt.setInt(1, legionId);
			stmt.setInt(2, legionId);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error while disbanding legion war, legionId:"+legionId);
		}
	}

	@Override
	public int getWarsCount() {
		int count = 0;
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(SELECT_COUNT_QUERY)) {
			try(ResultSet rset = stmt.executeQuery()) {
				if(rset.next()) {
					count = rset.getInt("count");
				}
			}
		}
		catch(Exception e) {
			log.error("Error while selecting legion wars count.", e);
		}
		return count;
	}

}
