/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.lightning.digital.game.database.dao.PlayerEventRatingDAO;
import org.lightning.digital.game.engines.events.models.EventRating;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author WeRn
 *
 */
public class PlayerEventRatingMySQL extends PlayerEventRatingDAO {

	private static final Logger log = LoggerFactory.getLogger(PlayerEventRatingMySQL.class);	
	private static final String INSERT_QUERY = "INSERT INTO players (id, solo_points, group_points, ow_points, mix_points, ffa_points) VALUES (?, ?, ?, ?, ?, ?);";	
	private static final String UPDATE_QUERY = "UPDATE players SET solo_points =?, group_points =?, ow_points =?, mix_points =?, ffa_points =? WHERE id = ?;";	
	private static final String SELECT = "SELECT * FROM players WHERE id = ?";	


	@Override	
	public EventRating loadRating(Player player) {	
		EventRating rating = new EventRating(player);
		 try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT)) {	
			stmt.setInt(1, player.getObjectId());	
			try (ResultSet rset = stmt.executeQuery()) {	
				while (rset.next()) {	
					rating.setRatingBgSoloPoint(rset.getInt("solo_points"));
					rating.setRatingBgGroupPoint(rset.getInt("group_points"));
					rating.setRatingOwPoint(rset.getInt("ow_points"));
					rating.setRatingMixPoint(rset.getInt("mix_points"));
					rating.setRatingFfaPoint(rset.getInt("ffa_points"));
				}	
			}	
		}	
		catch (SQLException e) {	
			log.error("Error in PlayerEventRatingMySQL.loadRating", e);	
		}	
		return rating;	
	}	

	@Override	
	public void add(Player player, EventRating er) {	
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(INSERT_QUERY)) {	
			stmt.setInt(1, player.getObjectId());	
			stmt.setInt(2, player.getEventRating().getRatingBgSoloPoint());	
			stmt.setInt(3, player.getEventRating().getRatingBgGroupPoint());	
			stmt.setInt(4, player.getEventRating().getRatingOwPoint());	
			stmt.setInt(5, player.getEventRating().getRatingMixPoint());	
			stmt.setInt(6, player.getEventRating().getRatingFfaPoint());	
			stmt.execute();	
		}	
		catch(SQLException e) {	
			log.error("Error in PlayerEventRatingMySQL.add", e);	
		}	
	}	

	@Override	
	public void store(Player player) {	
		try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(UPDATE_QUERY)) {	
			stmt.setInt(1, player.getEventRating().getRatingBgSoloPoint());	
			stmt.setInt(2, player.getEventRating().getRatingBgGroupPoint());	
			stmt.setInt(3, player.getEventRating().getRatingOwPoint());	
			stmt.setInt(4, player.getEventRating().getRatingMixPoint());	
			stmt.setInt(5, player.getEventRating().getRatingFfaPoint());		
			stmt.setInt(6, player.getObjectId());	
			stmt.execute();	
		}	
		catch (SQLException e) {	
			log.error("Error in PlayerEventRatingMySQL.store", e);	
		}	
	}
}
