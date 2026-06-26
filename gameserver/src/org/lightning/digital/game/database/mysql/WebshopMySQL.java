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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.database.dao.WebshopDAO;
import org.lightning.digital.game.services.webshop.WebshopRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;


/**
 * @author ViAl
 *
 */
public class WebshopMySQL extends WebshopDAO {

	private static final Logger log = LoggerFactory.getLogger(WebshopDAO.class);
	private static final String SELECT_QUERY = "SELECT * FROM web_shop_requests WHERE status = 0";
	private static final String UPDATE_QUERY = "UPDATE web_shop_requests SET status = 1, end_date = ? WHERE id = ?";

	@Override
	public List<WebshopRequest> loadRequests() {
		List<WebshopRequest> requests = new ArrayList<WebshopRequest>();
		try {
			try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(SELECT_QUERY); ResultSet rset = stmt.executeQuery()) {
				while(rset.next()) {
					int id = rset.getInt("id");
					int playerId = rset.getInt("player_id");
					int itemId = rset.getInt("item_id");
					long itemCount = rset.getLong("item_count");
					
					WebshopRequest request = new WebshopRequest(id, playerId, itemId, itemCount);
					requests.add(request);
				}
			}
		}
		catch(Exception e) {
			log.error("Error while loading webshop requests.", e);
		}
		return requests;
	}

	@Override
	public void updateRequest(int id) {
		try {
			try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(UPDATE_QUERY)) {
				stmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
				stmt.setInt(2, id);
				stmt.executeUpdate();
			}
		}
		catch(Exception e) {
			log.error("Error while changing webshop request status, request id "+ id, e);
		}
	}

}
