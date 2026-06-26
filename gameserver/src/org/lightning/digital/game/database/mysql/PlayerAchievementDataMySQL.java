package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.lightning.digital.game.database.dao.PlayerAchievementDataDAO;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.services.AchievementService;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 *
 * @author Source
 */
public class PlayerAchievementDataMySQL extends PlayerAchievementDataDAO {

	private static final Logger log = LoggerFactory.getLogger(PlayerAchievementDataMySQL.class);

	private static final String LOAD_DATA_QUERY = "SELECT `player_id`, `score` FROM `player_achievement_data`";
	private static final String INSERT_DATA_QUERY = "INSERT INTO `player_achievement_data` (`player_id`, `score`, `access`) VALUES (?, ?, ?);";
	private static final String UPDATE_DATA_QUERY = "UPDATE `player_achievement_data` SET `score` = ?, `access` = ? WHERE `player_id` = ?";

	@Override
	public void load() {
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(LOAD_DATA_QUERY);
			ResultSet rset = stmt.executeQuery();
			while (rset.next()) {
				int playerId = rset.getInt("player_id");
				int score = rset.getInt("score");
				AchievementEngine.getScores().put(playerId, score);
			}
			rset.close();
		}
		catch (SQLException e) {
			log.error("Error while loading achievement data. " + e);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
	}

	@Override
	public void store(Player player) {
		int playerId = player.getObjectId();
		int score = AchievementService.getInstance().getPlayerScore(playerId);
		int access = 1 - player.getPlayerSettings().getDeny() & 1;
		PersistentState state = AchievementEngine.getScores().containsKey(playerId) ? PersistentState.UPDATE_REQUIRED : PersistentState.NEW;
		storeTask(playerId, score, access, state);
	}

	@Override
	public void storeTask(int playerId, int score, int access, PersistentState state) {
		switch (state) {
			case NEW:
				insertEntry(playerId, score, access);
				break;
			case UPDATE_REQUIRED:
				updateEntry(playerId, score, access);
		}
	}

	private void insertEntry(int playerId, int score, int access) {
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(INSERT_DATA_QUERY);
			stmt.setInt(1, playerId);
			stmt.setInt(2, score);
			stmt.setInt(3, access);
			stmt.executeUpdate();
			AchievementEngine.getScores().put(playerId, score);
		}
		catch (SQLException e) {
			log.error("Error while inserting achievement data. " + e);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
	}

	private void updateEntry(int playerId, int score, int access) {
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(UPDATE_DATA_QUERY);
			stmt.setInt(1, score);
			stmt.setInt(2, access);
			stmt.setInt(3, playerId);
			stmt.executeUpdate();
		}
		catch (SQLException e) {
			log.error("Error while updating achievement data. " + e);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
	}
}
