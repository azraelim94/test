/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.lightning.digital.game.configs.main.RankingConfig;
import org.lightning.digital.game.database.dao.AbyssRankDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.AGPoint;
import org.lightning.digital.game.model.AbyssRankingResult;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.AbyssRank;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;

import com.aionemu.commons.database.DB;
import com.aionemu.commons.database.MySQLDatabaseFactory;
import com.aionemu.commons.database.ParamReadStH;

/**
 * @author ATracer, Divinity, nrg
 */
public class AbyssRankMySQL extends AbyssRankDAO {

	public static final String SELECT_QUERY = "SELECT `daily_ap`, `daily_gp`, `weekly_ap`, `weekly_gp`, `ap`, `gp`, `rank`, `top_ranking`, `daily_kill`, `weekly_kill`, `all_kill`, `max_rank`, `last_kill`, `last_ap`, `last_gp`, `last_update` FROM abyss_rank WHERE `player_id` = ?";
	public static final String INSERT_QUERY = "INSERT INTO abyss_rank (`player_id`, `daily_ap`, `daily_gp`, `weekly_ap`, `weekly_gp`, `ap`, `gp`, `rank`, `top_ranking`, `daily_kill`, `weekly_kill`, `all_kill`, `max_rank`, `last_kill`, `last_ap`, `last_gp`, `last_update`) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	public static final String UPDATE_QUERY = "UPDATE abyss_rank SET `daily_ap`=?, `daily_gp`=?, `weekly_ap`=?, `weekly_gp`=?, `ap`=?, `gp`=?, `rank`=?, `top_ranking`=?, `daily_kill`=?, `weekly_kill`=?, `all_kill`=?, `max_rank`=?, `last_kill`=?, `last_ap`=?, `last_gp`=?, `last_update`=? WHERE `player_id`=?";
	public static final String SELECT_PLAYERS_RANKING = "SELECT abyss_rank.rank, abyss_rank.ap, abyss_rank.gp, abyss_rank.old_rank_pos, abyss_rank.rank_pos, players.name, legions.name, players.id, players.title_id, players.player_class, players.exp FROM abyss_rank INNER JOIN players ON abyss_rank.player_id = players.id LEFT JOIN legion_members ON legion_members.player_id = players.id LEFT JOIN legions ON legions.id = legion_members.legion_id WHERE players.race=? AND abyss_rank.gp > ? ORDER BY abyss_rank.gp DESC LIMIT 0, 40";
	public static final String SELECT_PLAYERS_RANKING_ACTIVE_ONLY = "SELECT abyss_rank.rank, abyss_rank.ap, abyss_rank.gp, abyss_rank.old_rank_pos, abyss_rank.rank_pos, players.name, legions.name, players.id, players.title_id, players.player_class, players.exp FROM abyss_rank INNER JOIN players ON abyss_rank.player_id = players.id LEFT JOIN legion_members ON legion_members.player_id = players.id LEFT JOIN legions ON legions.id = legion_members.legion_id WHERE players.race=? AND abyss_rank.gp > ? AND UNIX_TIMESTAMP(CURDATE())-UNIX_TIMESTAMP(players.last_online) <= ? * 24 * 60 * 60 ORDER BY abyss_rank.gp DESC LIMIT 0, 40";
	public static final String SELECT_LEGIONS_RANKING = "SELECT legions.id, legions.name, legions.contribution_points, legions.level AS `lvl`, legions.old_rank_pos, legions.rank_pos FROM legions, legion_members, players WHERE players.race=? AND legion_members.rank = 'BRIGADE_GENERAL' AND legion_members.player_id = players.id AND legion_members.legion_id = legions.id AND legions.contribution_points > 0 GROUP BY id ORDER BY legions.contribution_points DESC LIMIT 0,50";
	public static final String SELECT_AP_PLAYER = "SELECT abyss_rank.player_id, abyss_rank.ap, abyss_rank.gp FROM abyss_rank INNER JOIN players ON abyss_rank.player_id = players.id WHERE players.race=? AND abyss_rank.ap > ? ORDER BY abyss_rank.ap DESC";
	public static final String SELECT_AP_PLAYER_ACTIVE_ONLY = "SELECT abyss_rank.player_id, abyss_rank.ap, abyss_rank.gp FROM abyss_rank INNER JOIN players ON abyss_rank.player_id = players.id WHERE players.race=? AND abyss_rank.ap > ? AND UNIX_TIMESTAMP(CURDATE())-UNIX_TIMESTAMP(players.last_online) <= ? * 24 * 60 * 60 ORDER BY abyss_rank.ap DESC";
	public static final String SELECT_GP_PLAYER = "SELECT abyss_rank.player_id, abyss_rank.ap, abyss_rank.gp FROM abyss_rank INNER JOIN players ON abyss_rank.player_id = players.id WHERE players.race=? AND abyss_rank.gp > ? ORDER BY abyss_rank.gp DESC;";
	public static final String SELECT_GP_PLAYER_ACTIVE_ONLY = "SELECT abyss_rank.player_id, abyss_rank.ap, abyss_rank.gp FROM abyss_rank INNER JOIN players ON abyss_rank.player_id = players.id WHERE players.race=? AND abyss_rank.gp > ? AND UNIX_TIMESTAMP(CURDATE())-UNIX_TIMESTAMP(players.last_online) <= ? * 24 * 60 * 60 ORDER BY abyss_rank.gp DESC";
	public static final String UPDATE_RANK = "UPDATE abyss_rank SET `rank`=?, `top_ranking`=? WHERE `player_id`=?";
	public static final String SELECT_LEGION_COUNT = "SELECT COUNT(player_id) as players FROM legion_members WHERE `legion_id`=?";
	public static final String SELECT_WEEKLY_REWARD = "SELECT `player_id` FROM abyss_rank WHERE `rank` > ?";
	public static final String UPDATE_WEEKLY_REWARD = "UPDATE abyss_rank SET `gp`=? WHERE `player_id`=?";	
	public static final String UPDATE_PLAYER_RANK_LIST = "UPDATE abyss_rank SET abyss_rank.old_rank_pos = abyss_rank.rank_pos, abyss_rank.rank_pos = @a:=@a+1 WHERE `player_id` IN (SELECT `id` FROM players WHERE `race`=?) ORDER BY `gp` desc" + (RankingConfig.TOP_RANKING_SMALL_CACHE ? " limit 300" : ""); // only 300 positions are relevant later, so we
	public static final String UPDATE_PLAYER_RANK_LIST_ACTIVE_ONLY = "UPDATE abyss_rank SET abyss_rank.old_rank_pos = abyss_rank.rank_pos, abyss_rank.rank_pos = @a:=@a+1 WHERE `player_id` IN (SELECT `id` FROM players WHERE `race`=? AND UNIX_TIMESTAMP(CURDATE())-UNIX_TIMESTAMP(players.last_online) <= ? * 24 * 60 * 60) ORDER BY gp DESC" + (RankingConfig.TOP_RANKING_SMALL_CACHE ? " limit 300" : ""); // only 300 positions are relevant later, so we
	public static final String UPDATE_LEGION_RANK_LIST = "UPDATE legions SET legions.old_rank_pos = legions.rank_pos, legions.rank_pos = @a:=@a+1 WHERE `id` IN (SELECT `legion_id` FROM legion_members, players WHERE `rank` = 'BRIGADE_GENERAL' AND players.id = legion_members.player_id AND players.race=?) ORDER BY legions.contribution_points DESC"  + (RankingConfig.TOP_RANKING_SMALL_CACHE ? " limit 50" : ""); // only 50 positions are relevant later, so we update

	@Override
	public AbyssRank loadAbyssRank(int playerId) {
		AbyssRank abyssRank = null;
		Connection con = null;

		try {
			con = MySQLDatabaseFactory.getConnection();
			PreparedStatement stmt = con.prepareStatement(SELECT_QUERY);

			stmt.setInt(1, playerId);

			ResultSet resultSet = stmt.executeQuery();

			if (resultSet.next()) {
				int daily_ap = resultSet.getInt("daily_ap");
				int daily_gp = resultSet.getInt("daily_gp");
				int weekly_ap = resultSet.getInt("weekly_ap");
				int weekly_gp = resultSet.getInt("weekly_gp");
				int ap = resultSet.getInt("ap");
				int gp = resultSet.getInt("gp");
				int rank = resultSet.getInt("rank");
				int top_ranking = resultSet.getInt("top_ranking");
				int daily_kill = resultSet.getInt("daily_kill");
				int weekly_kill = resultSet.getInt("weekly_kill");
				int all_kill = resultSet.getInt("all_kill");
				int max_rank = resultSet.getInt("max_rank");
				int last_kill = resultSet.getInt("last_kill");
				int last_ap = resultSet.getInt("last_ap");
				int last_gp = resultSet.getInt("last_gp");
				long last_update = resultSet.getLong("last_update");

				abyssRank = new AbyssRank(daily_ap, daily_gp, weekly_ap, weekly_gp, ap, gp, rank, top_ranking, daily_kill, weekly_kill, all_kill, max_rank, last_kill, last_ap, last_gp,
					last_update);
				abyssRank.setPersistentState(PersistentState.UPDATED);
			}
			else {
				abyssRank = new AbyssRank(0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, System.currentTimeMillis());
				abyssRank.setPersistentState(PersistentState.NEW);
			}

			resultSet.close();
			stmt.close();
		}
		catch (SQLException e) {
			LoggerManager.error("loadAbyssRank", e, LoggerType.CONSOLE);
		}
		finally {
			MySQLDatabaseFactory.close(con);
		}
		return abyssRank;
	}

	@Override
	public void loadAbyssRank(final Player player) {
		AbyssRank rank = loadAbyssRank(player.getObjectId());
		player.setAbyssRank(rank);
	}

	@Override
	public boolean storeAbyssRank(Player player) {
		AbyssRank rank = player.getAbyssRank();
		boolean result = false;
		switch (rank.getPersistentState()) {
			case NEW:
				result = addRank(player.getObjectId(), rank);
				break;
			case UPDATE_REQUIRED:
				result = updateRank(player.getObjectId(), rank);
				break;
		default:
			break;
		}
		rank.setPersistentState(PersistentState.UPDATED);
		return result;
	}

	/**
	 * @param objectId
	 * @param rank
	 * @return
	 */
	private boolean addRank(final int objectId, final AbyssRank rank) {
		Connection con = null;

		try {
			con = MySQLDatabaseFactory.getConnection();
			PreparedStatement stmt = con.prepareStatement(INSERT_QUERY);

			stmt.setInt(1, objectId);
			stmt.setInt(2, rank.getDailyAP());
			stmt.setInt(3, rank.getDailyGP());
			stmt.setInt(4, rank.getWeeklyAP());
			stmt.setInt(5, rank.getWeeklyGP());
			stmt.setInt(6, rank.getAp());
			stmt.setInt(7, rank.getGp());
			stmt.setInt(8, rank.getRank().getId());
			stmt.setInt(9, rank.getTopRanking());
			stmt.setInt(10, rank.getDailyKill());
			stmt.setInt(11, rank.getWeeklyKill());
			stmt.setInt(12, rank.getAllKill());
			stmt.setInt(13, rank.getMaxRank());
			stmt.setInt(14, rank.getLastKill());
			stmt.setInt(15, rank.getLastAP());
			stmt.setInt(16, rank.getLastGP());
			stmt.setLong(17, rank.getLastUpdate());
			stmt.execute();
			stmt.close();

			return true;
		}
		catch (SQLException e) {
			LoggerManager.error("addRank", e, LoggerType.CONSOLE);
			return false;
		}
		finally {
			MySQLDatabaseFactory.close(con);
		}
	}

	/**
	 * @param objectId
	 * @param rank
	 * @return
	 */
	private boolean updateRank(final int objectId, final AbyssRank rank) {
		Connection con = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			PreparedStatement stmt = con.prepareStatement(UPDATE_QUERY);

			stmt.setInt(1, rank.getDailyAP());
			stmt.setInt(2, rank.getDailyGP());
			stmt.setInt(3, rank.getWeeklyAP());
			stmt.setInt(4, rank.getWeeklyGP());
			stmt.setInt(5, rank.getAp());
			stmt.setInt(6, rank.getGp());
			stmt.setInt(7, rank.getRank().getId());
			stmt.setInt(8, rank.getTopRanking());
			stmt.setInt(9, rank.getDailyKill());
			stmt.setInt(10, rank.getWeeklyKill());
			stmt.setInt(11, rank.getAllKill());
			stmt.setInt(12, rank.getMaxRank());
			stmt.setInt(13, rank.getLastKill());
			stmt.setInt(14, rank.getLastAP());
			stmt.setInt(15, rank.getLastGP());
			stmt.setLong(16, rank.getLastUpdate());
			stmt.setInt(17, objectId);
			stmt.execute();
			stmt.close();

			return true;
		}
		catch (SQLException e) {
			LoggerManager.error("updateRank", e, LoggerType.CONSOLE);

			return false;
		}
		finally {
			MySQLDatabaseFactory.close(con);
		}
	}

	@Override
	public ArrayList<AbyssRankingResult> getAbyssRankingPlayers(final Race race, final int lowerApLimit, final int maxOfflineDays) {
		final ArrayList<AbyssRankingResult> results = new ArrayList<AbyssRankingResult>();
		DB.select(maxOfflineDays > 0 ? SELECT_PLAYERS_RANKING_ACTIVE_ONLY : SELECT_PLAYERS_RANKING, new ParamReadStH() {

			@Override
			public void handleRead(ResultSet rset) throws SQLException {
				while (rset.next()) {
					String name = rset.getString("players.name");
					int playerAbyssRank = rset.getInt("abyss_rank.rank");
					int ap = rset.getInt("abyss_rank.ap");
					int gp = rset.getInt("abyss_rank.gp");
					int playerTitle = rset.getInt("players.title_id");
					int playerId = rset.getInt("players.id");
					String playerClassStr = rset.getString("players.player_class");
					int playerLevel = DataManager.PLAYER_EXPERIENCE_TABLE.getLevelForExp(rset.getLong("players.exp"));
					String playerLegion = rset.getString("legions.name");
					int oldRankPos = rset.getInt("old_rank_pos");
					int rankPos = rset.getInt("rank_pos");
					PlayerClass playerClass = PlayerClass.getPlayerClassByString(playerClassStr);
					if (playerClass == null) {
						continue;
					}
					AbyssRankingResult rsl = new AbyssRankingResult(name, playerAbyssRank, playerId, ap, gp, playerTitle, playerClass, playerLevel, playerLegion, oldRankPos, rankPos);
					results.add(rsl);
				}
			}

			@Override
			public void setParams(PreparedStatement stmt) throws SQLException {
				stmt.setString(1, race.toString());
				stmt.setInt(2, lowerApLimit);
				if (maxOfflineDays > 0) {
					stmt.setInt(3, maxOfflineDays);
				}
			}
		});
		return results;
	}

	@Override
	public ArrayList<AbyssRankingResult> getAbyssRankingLegions(final Race race) {
		final ArrayList<AbyssRankingResult> results = new ArrayList<AbyssRankingResult>();
		DB.select(SELECT_LEGIONS_RANKING, new ParamReadStH() {

			@Override
			public void handleRead(ResultSet arg0) throws SQLException {
				while (arg0.next()) {
					String name = arg0.getString("legions.name");
					long cp = arg0.getLong("legions.contribution_points");
					int legionId = arg0.getInt("legions.id");
					int legionLevel = arg0.getInt("lvl");
					int legionMembers = getLegionMembersCount(legionId);
					int oldRankPos = arg0.getInt("old_rank_pos");
					int rankPos = arg0.getInt("rank_pos");
					AbyssRankingResult rsl = new AbyssRankingResult(cp, name, legionId, legionLevel, legionMembers, oldRankPos, rankPos);
					results.add(rsl);
				}
			}

			@Override
			public void setParams(PreparedStatement arg0) throws SQLException {
				arg0.setString(1, race.toString());
			}
		});
		return results;
	}

	private int getLegionMembersCount(final int legionId) {
		final int[] result = new int[1];
		DB.select(SELECT_LEGION_COUNT, new ParamReadStH() {

			@Override
			public void handleRead(ResultSet arg0) throws SQLException {
				while (arg0.next()) {
					result[0] += arg0.getInt("players");
				}
			}

			@Override
			public void setParams(PreparedStatement arg0) throws SQLException {
				arg0.setInt(1, legionId);
			}
		});
		return result[0];
	}

	@Override
	public void loadPlayersGp(final Race race, final int lowerApLimit, final int maxOfflineDays, final Map<Integer, AGPoint> results) {
		DB.select(maxOfflineDays > 0 ? SELECT_GP_PLAYER_ACTIVE_ONLY : SELECT_GP_PLAYER, new ParamReadStH() {

			@Override
			public void handleRead(ResultSet rs) throws SQLException {
				while (rs.next()) {
					int playerId = rs.getInt("player_id");
					int ap = rs.getInt("ap");
					int gp = rs.getInt("gp");
					if (!results.containsKey(playerId)) {
						AGPoint agPoint = new AGPoint(ap, gp);
						results.put(playerId, agPoint);
					}
				}
			}

			@Override
			public void setParams(PreparedStatement ps) throws SQLException {
				ps.setString(1, race.toString());
				ps.setInt(2, lowerApLimit);
				if (maxOfflineDays > 0) {
					ps.setInt(3, maxOfflineDays);
				}
			}
		});
	}

	@Override
	public void loadPlayersAp(final Race race, final int lowerApLimit, final int maxOfflineDays, final Map<Integer, AGPoint> results) {
		DB.select(maxOfflineDays > 0 ? SELECT_AP_PLAYER_ACTIVE_ONLY : SELECT_AP_PLAYER, new ParamReadStH() {

			@Override
			public void handleRead(ResultSet rs) throws SQLException {
				while (rs.next()) {
					int playerId = rs.getInt("player_id");
					int ap = rs.getInt("ap");
					int gp = rs.getInt("gp");
					if (!results.containsKey(playerId)) {
						AGPoint agPoint = new AGPoint(ap, gp);
						results.put(playerId, agPoint);
					}
				}
			}

			@Override
			public void setParams(PreparedStatement ps) throws SQLException {
				ps.setString(1, race.toString());
				ps.setInt(2, lowerApLimit);
				if (maxOfflineDays > 0) {
					ps.setInt(3, maxOfflineDays);
				}
			}
		});
	}

	@Override
	public void updateAbyssRank(int playerId, AbyssRankEnum rankEnum) {
		Connection con = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			PreparedStatement stmt = con.prepareStatement(UPDATE_RANK);
			stmt.setInt(1, rankEnum.getId());
			stmt.setInt(2, rankEnum.getQuota());
			stmt.setInt(3, playerId);
			stmt.execute();
			stmt.close();
		}
		catch (SQLException e) {
			LoggerManager.error("updateAbyssRank", e, LoggerType.CONSOLE);
		}
		finally {
			MySQLDatabaseFactory.close(con);
		}
	}
	

	@Override
	public void updateRankList(final int maxOfflineDays) {

		Connection con = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			PreparedStatement stmt = con.prepareStatement(maxOfflineDays > 0 ? UPDATE_PLAYER_RANK_LIST_ACTIVE_ONLY : UPDATE_PLAYER_RANK_LIST);
			stmt.addBatch("SET @a:=0;");
			stmt.setString(1, "ELYOS");
			if (maxOfflineDays > 0) {
				stmt.setInt(2, maxOfflineDays);
			}
			stmt.addBatch();
			stmt.addBatch("SET @a:=0;");
			stmt.setString(1, "ASMODIANS");
			if (maxOfflineDays > 0) {
				stmt.setInt(2, maxOfflineDays);
			}
			stmt.addBatch();
			stmt.executeBatch();
			stmt.close();
			stmt = con.prepareStatement(UPDATE_LEGION_RANK_LIST);
			stmt.addBatch("SET @a:=0;");
			stmt.setString(1, "ELYOS");
			stmt.addBatch();
			stmt.addBatch("SET @a:=0;");
			stmt.setString(1, "ASMODIANS");
			stmt.addBatch();
			stmt.executeBatch();
		}
		catch (SQLException e) {
			LoggerManager.error("updateRank", e, LoggerType.CONSOLE);
		}
		finally {
			MySQLDatabaseFactory.close(con);
		}
	}
	
	@Override
	public List<Integer> loadWeeklyRewardPlayers(int rank) {
		List<Integer> players = new ArrayList<Integer>();
		Connection con = null;
		PreparedStatement stmt = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			stmt = con.prepareStatement(SELECT_WEEKLY_REWARD);
			stmt.setInt(1, rank);
			ResultSet resultSet = stmt.executeQuery();
			while (resultSet.next()) {
				int playerId = resultSet.getInt("player_id");
				if (!players.contains(playerId))
					players.add(playerId);
			}
		}
		catch (Exception e) {
			LoggerManager.error(e.getMessage(), e, LoggerType.CONSOLE);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, con);
		}
		return players;
	}
	
	@Override
	public void updateGp(int playerId, final AbyssRank rank) {
		Connection con = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			PreparedStatement stmt = con.prepareStatement(UPDATE_WEEKLY_REWARD);
			stmt.setInt(1, rank.getGp());
			stmt.setInt(2, playerId); // Default
			stmt.execute();
			stmt.close();
		}
		catch (SQLException e) {
			LoggerManager.error("updateGp", e, LoggerType.CONSOLE);
		}
		finally {
			MySQLDatabaseFactory.close(con);
		}
	}
}
