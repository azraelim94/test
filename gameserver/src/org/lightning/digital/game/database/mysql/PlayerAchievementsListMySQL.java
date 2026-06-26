package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.Collection;

import javax.annotation.Nullable;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerAchievementDataDAO;
import org.lightning.digital.game.database.dao.PlayerAchievementsListDAO;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.AchievementsStateList;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;
import com.aionemu.commons.utils.GenericValidator;
import com.google.common.base.Predicate;
import com.google.common.collect.Collections2;

/**
 *
 * @author Source
 */
public class PlayerAchievementsListMySQL extends PlayerAchievementsListDAO {

	private static final Logger log = LoggerFactory.getLogger(PlayerQuestListMySQL.class);
	public static final String SELECT_QUERY = "SELECT `achievement_id`, `status`, `achievement_vars`, `flags`, `reward`, `complete_time` FROM `player_achievements` WHERE `player_id`=?";
	public static final String UPDATE_QUERY = "UPDATE `player_achievements` SET `status`=?, `achievement_vars`=?, `flags`=?, `reward`=?, `complete_time`=? WHERE `player_id`=? AND `achievement_id`=?";
	public static final String DELETE_QUERY = "DELETE FROM `player_achievements` WHERE `player_id`=? AND `achievement_id`=?";
	public static final String INSERT_QUERY = "INSERT INTO `player_achievements` (`player_id`, `achievement_id`, `status`, `achievement_vars`, `flags`, `reward`, `complete_time`) VALUES (?,?,?,?,?,?,?)";

	private static final Predicate<AchievementState> achievementsToAddPredicate = new Predicate<AchievementState>() {

		@Override
		public boolean apply(@Nullable AchievementState input) {
			return input != null && PersistentState.NEW == input.getPersistentState();
		}

	};

	private static final Predicate<AchievementState> achievementsToUpdatePredicate = new Predicate<AchievementState>() {

		@Override
		public boolean apply(@Nullable AchievementState input) {
			return input != null && PersistentState.UPDATE_REQUIRED == input.getPersistentState();
		}

	};

	private static final Predicate<AchievementState> achievementsToDeletePredicate = new Predicate<AchievementState>() {

		@Override
		public boolean apply(@Nullable AchievementState input) {
			return input != null && PersistentState.DELETED == input.getPersistentState();
		}

	};

	@Override
	public AchievementsStateList load(final Player player) {
		AchievementsStateList achievementsStateList = new AchievementsStateList();
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(SELECT_QUERY);
			stmt.setInt(1, player.getObjectId());
			ResultSet rset = stmt.executeQuery();
			while (rset.next()) {
				int achievementId = rset.getInt("achievement_id");
				int achievementVars = rset.getInt("achievement_vars");
				int flags = rset.getInt("flags");
				Integer reward = rset.getInt("reward");
				if (rset.wasNull())
					reward = 0;
				Timestamp completeTime = rset.getTimestamp("complete_time");
				AchievementStatus status = AchievementStatus.valueOf(rset.getString("status"));
				AchievementState achievementState = new AchievementState(achievementId, status, achievementVars, flags, reward, completeTime);
				achievementState.setPersistentState(PersistentState.UPDATED);
				achievementsStateList.addAchievement(achievementId, achievementState);
			}
			rset.close();
		}
		catch (Exception e) {
			log.error("Could not restore AchievementsStateList data for player: " + player.getObjectId() + " from DB: " + e.getMessage(), e);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
		return achievementsStateList;
	}

	@Override
	public void store(Player player) {

		Collection<AchievementState> list = player.getAchievementsStateList().getAllAchievementState();
		if (GenericValidator.isBlankOrNull(list)) {
			return;
		}

		Connection con = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			con.setAutoCommit(false);

			deleteAchievements(con, player.getObjectId(), list);

			addAchievements(con, player.getObjectId(), list);
			updateAchievements(con, player.getObjectId(), list);
		}
		catch (SQLException e) {
			log.error("Can't save achievements for player " + player.getObjectId(), e);
		}
		finally {
			MySQLDatabaseFactory.close(con);
		}

		for (AchievementState state : list) {
			state.setPersistentState(PersistentState.UPDATED);
		}
		//as well data save
		MySQLDataBaseLoader.get(PlayerAchievementDataDAO.class).store(player);
	}

	private void addAchievements(Connection con, int playerId, Collection<AchievementState> states) {

		states = Collections2.filter(states, achievementsToAddPredicate);

		if (GenericValidator.isBlankOrNull(states)) {
			return;
		}

		PreparedStatement ps = null;
		try {
			ps = con.prepareStatement(INSERT_QUERY);

			for (AchievementState state : states) {
				ps.setInt(1, playerId);
				ps.setInt(2, state.getAchievementId());
				ps.setString(3, state.getStatus().toString());
				ps.setInt(4, state.getAchievementVars().getAchievementVars());
				ps.setInt(5, state.getFlags());
				if (state.getReward() == null) {
					ps.setNull(6, Types.INTEGER);
				}
				else {
					ps.setInt(6, state.getReward());
				}
				if (state.getCompleteTime() == null)
					ps.setNull(7, Types.TIMESTAMP);
				else
					ps.setTimestamp(7, state.getCompleteTime());
				ps.addBatch();
			}

			ps.executeBatch();
			con.commit();
		}
		catch (SQLException e) {
			log.error("Failed to insert new achievements for player " + playerId, e);
		}
		finally {
			MySQLDatabaseFactory.close(ps);
		}
	}

	private void updateAchievements(Connection con, int playerId, Collection<AchievementState> states) {

		states = Collections2.filter(states, achievementsToUpdatePredicate);

		if (GenericValidator.isBlankOrNull(states)) {
			return;
		}

		PreparedStatement ps = null;
		try {
			ps = con.prepareStatement(UPDATE_QUERY);

			for (AchievementState state : states) {
				ps.setString(1, state.getStatus().toString());
				ps.setInt(2, state.getAchievementVars().getAchievementVars());
				ps.setInt(3, state.getFlags());
				if (state.getReward() == null) {
					ps.setNull(4, Types.SMALLINT);
				}
				else {
					ps.setInt(4, state.getReward());
				}
				if (state.getCompleteTime() == null)
					ps.setNull(5, Types.TIMESTAMP);
				else
					ps.setTimestamp(5, state.getCompleteTime());
				ps.setInt(6, playerId);
				ps.setInt(7, state.getAchievementId());
				ps.addBatch();
			}

			ps.executeBatch();
			con.commit();
		}
		catch (SQLException e) {
			log.error("Failed to update existing achievements for player " + playerId);
		}
		finally {
			MySQLDatabaseFactory.close(ps);
		}
	}

	private void deleteAchievements(Connection con, int playerId, Collection<AchievementState> states) {

		states = Collections2.filter(states, achievementsToDeletePredicate);

		if (GenericValidator.isBlankOrNull(states)) {
			return;
		}

		PreparedStatement ps = null;
		try {
			ps = con.prepareStatement(DELETE_QUERY);

			for (AchievementState state : states) {
				ps.setInt(1, playerId);
				ps.setInt(2, state.getAchievementId());
				ps.addBatch();
			}

			ps.executeBatch();
			con.commit();
		}
		catch (SQLException e) {
			log.error("Failed to delete existing achievements for player " + playerId);
		}
		finally {
			MySQLDatabaseFactory.close(ps);
		}
	}
}
