package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.database.dao.RewardServiceDAO;
import org.lightning.digital.game.model.templates.rewards.RewardEntryItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author KID
 */
public class RewardServiceMySQL extends RewardServiceDAO {

	private static final Logger log = LoggerFactory.getLogger(RewardServiceMySQL.class);
	public static final String UPDATE_QUERY = "UPDATE `web_reward` SET `rewarded`=?, received=NOW() WHERE `unique`=?";
	public static final String SELECT_QUERY = "SELECT * FROM `web_reward` WHERE `item_owner`=? AND `rewarded`=?";

	@Override
	public List<RewardEntryItem> getAvailable(int playerId) {
		List<RewardEntryItem> list = new ArrayList<>();
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY)) {
				stmt.setInt(1, playerId);
				stmt.setInt(2, 0);
				try (ResultSet rset = stmt.executeQuery()) {
					while (rset.next()) {
						int unique = rset.getInt("unique");
						int item_id = rset.getInt("item_id");
						long count = rset.getLong("item_count");
						list.add(new RewardEntryItem(unique, item_id, count));
					}
				}
			}
		}
		catch (Exception e) {
			log.warn("getAvailable() for " + playerId + " from DB: " + e.getMessage(), e);
		}
		return list;
	}

	@Override
	public void uncheckAvailable(List<Integer> ids) {
		Connection con = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			PreparedStatement stmt;
			for (int uniqid : ids) {
				stmt = con.prepareStatement(UPDATE_QUERY);
				stmt.setInt(1, 1);
				stmt.setInt(2, uniqid);
				stmt.execute();
				stmt.close();
			}
		}
		catch (Exception e) {
			log.error("uncheckAvailable", e);
		}
		finally {
			MySQLDatabaseFactory.close(con);
		}
	}
}
