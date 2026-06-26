package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

import org.lightning.digital.game.database.dao.HouseBidsDAO;
import org.lightning.digital.game.model.house.PlayerHouseBid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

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

/**
 * @author Rolandas
 */
public class HouseBidsMySQL extends HouseBidsDAO {

	private static final Logger log = LoggerFactory.getLogger(HouseBidsMySQL.class);

	public static final String LOAD_QUERY = "SELECT * FROM `house_bids`";
	public static final String INSERT_QUERY = "INSERT INTO `house_bids` (`player_id`,`house_id`, `bid`, `bid_time`) VALUES (?, ?, ?, ?)";
	public static final String DELETE_QUERY = "DELETE FROM `house_bids` WHERE `house_id` = ?";
	public static final String UPDATE_QUERY = "UPDATE `house_bids` SET bid = ?, bid_time = ? WHERE player_id = ? AND house_id = ?";

	@Override
	public Set<PlayerHouseBid> loadBids() {
		Set<PlayerHouseBid> results = new HashSet<PlayerHouseBid>();
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(LOAD_QUERY)) {
				try (ResultSet rset = stmt.executeQuery()) {
					while (rset.next()) {
						int playerId = rset.getInt("player_id");
						int houseId = rset.getInt("house_id");
						long bidOffer = rset.getLong("bid");
						Timestamp time = rset.getTimestamp("bid_time");
						PlayerHouseBid bid = new PlayerHouseBid(playerId, houseId, bidOffer, time);
						results.add(bid);
					}
				}
			}
		}
		catch (Exception e) {
			log.error("Cannot read house bids", e);
		}
		return results;
	}

	@Override
	public boolean addBid(int playerId, int houseId, long bidOffer, Timestamp time) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(INSERT_QUERY)) {
				stmt.setInt(1, playerId);
				stmt.setInt(2, houseId);
				stmt.setLong(3, bidOffer);
				stmt.setTimestamp(4, time);
				stmt.execute();
			}
		}
		catch (Exception e) {
			log.error("Cannot insert house bid", e);
			return false;
		}
		return true;
	}

	@Override
	public void changeBid(int playerId, int houseId, long newBidOffer, Timestamp time) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(UPDATE_QUERY)) {
				stmt.setLong(1, newBidOffer);
				stmt.setTimestamp(2, time);
				stmt.setInt(3, playerId);
				stmt.setInt(4, houseId);
				stmt.execute();
			}
		}
		catch (Exception e) {
			log.error("Cannot update house bid", e);
		}
	}

	@Override
	public void deleteHouseBids(int houseId) {
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(DELETE_QUERY)) {
				stmt.setInt(1, houseId);
				stmt.execute();
			}
		}
		catch (Exception e) {
			log.error("Cannot delete house bids", e);
		}
	}

}
