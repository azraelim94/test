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
import java.util.List;

import org.lightning.digital.game.database.dao.LegionWarsRequestsDAO;
import org.lightning.digital.game.services.custom.legionwars.LegionWarRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;


/**
 * @author ViAl
 *
 */
public class LegionWarsRequestsMySQL extends LegionWarsRequestsDAO {

	private static final Logger log = LoggerFactory.getLogger(LegionWarsRequestsMySQL.class);
	private static final String INSERT_QUERY = "INSERT INTO legion_wars_requests(requester_legion_id, responser_legion_id) VALUES (?, ?)";
	private static final String DELETE_QUERY = "DELETE FROM legion_wars_requests WHERE requester_legion_id = ? AND responser_legion_id = ?";
	private static final String SELECT_QUERY = "SELECT * FROM legion_wars_requests";
	private static final String DELETE_ON_DISBAND_QUERY = "DELETE FROM legion_wars_requests WHERE requester_legion_id = ? OR responser_legion_id = ?";
	
	@Override
	public void storeWarDeclareRequest(int requesterLegionId, int responserLegionId) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(INSERT_QUERY)) {
			stmt.setInt(1, requesterLegionId);
			stmt.setInt(2, responserLegionId);
			stmt.execute();
		}
		catch(Exception e) {
			log.error("Error while saving legion war request", e);
		}
	}


	@Override
	public void deleteWarDeclareRequest(int requesterLegionId, int responserLegionId) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(DELETE_QUERY)) {
			stmt.setInt(1, requesterLegionId);
			stmt.setInt(2, responserLegionId);
			stmt.execute();
		}
		catch(Exception e) {
			log.error("Error while deleting legion war request", e);
		}
	}


	@Override
	public List<LegionWarRequest> loadRequests() {
		List<LegionWarRequest> requests = new ArrayList<LegionWarRequest>();
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(SELECT_QUERY); ResultSet rset = stmt.executeQuery()) {
			while(rset.next()) {
				int legionId1 = rset.getInt("requester_legion_id");
				int legionId2 = rset.getInt("responser_legion_id");
				LegionWarRequest req = new LegionWarRequest(legionId1, legionId2);
				requests.add(req);
			}
		}
		catch(Exception e) {
			log.error("Error while loading legion war requests", e);
		}
		return requests;
	}


	@Override
	public void onLegionDisband(int legionId) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(DELETE_ON_DISBAND_QUERY)) {
			stmt.setInt(1, legionId);
			stmt.setInt(2, legionId);
			stmt.execute();
		}
		catch(Exception e) {
			log.error("Error while deleting legion war request", e);
		}
	}

}
