/*
 * This file is part of aion-emu <aion-emu.com>.
 *
 * aion-emu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-emu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import org.lightning.digital.game.database.dao.PlayerSkillListDAO;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.skill.PlayerSkillEntry;
import org.lightning.digital.game.model.skill.PlayerSkillList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;
import com.aionemu.commons.utils.GenericValidator;
import com.google.common.base.Predicate;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;

/**
 * @author SoulKeeper
 * @author IceReaper, orfeo087, Avol, AEJTester, bobobear
 */
public class PlayerSkillListMySQL extends PlayerSkillListDAO {

	private static final Logger log = LoggerFactory.getLogger(PlayerSkillListMySQL.class);
	public static final String INSERT_QUERY = "REPLACE INTO `player_skills` (`player_id`, `skill_id`, `skill_level`, `skill_type`) VALUES (?,?,?,?)";
	public static final String UPDATE_QUERY = "UPDATE `player_skills` set skill_level=? where player_id=? AND skill_id=?";
	public static final String DELETE_QUERY = "DELETE FROM `player_skills` WHERE `player_id`=? AND skill_id=?";
	public static final String SELECT_QUERY = "SELECT `skill_id`, `skill_level`, `skill_type` FROM `player_skills` WHERE `player_id`=?";

	private static final Predicate<PlayerSkillEntry> skillsToInsertPredicate = new Predicate<PlayerSkillEntry>() {

		@Override
		public boolean apply(@Nullable PlayerSkillEntry input) {
			return input != null && PersistentState.NEW == input.getPersistentState();
		}
	};

	private static final Predicate<PlayerSkillEntry> skillsToUpdatePredicate = new Predicate<PlayerSkillEntry>() {

		@Override
		public boolean apply(@Nullable PlayerSkillEntry input) {
			return input != null && PersistentState.UPDATE_REQUIRED == input.getPersistentState();
		}
	};

	private static final Predicate<PlayerSkillEntry> skillsToDeletePredicate = new Predicate<PlayerSkillEntry>() {

		@Override
		public boolean apply(@Nullable PlayerSkillEntry input) {
			return input != null && PersistentState.DELETED == input.getPersistentState();
		}
	};

	@Override
	public PlayerSkillList loadSkillList(int playerId) {
		List<PlayerSkillEntry> skills = new ArrayList<PlayerSkillEntry>();
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY)) {
				stmt.setInt(1, playerId);
				try (ResultSet rset = stmt.executeQuery()) {
					while (rset.next()) {
						int id = rset.getInt("skill_id");
						int lv = rset.getInt("skill_level");
						int skillType = rset.getInt("skill_type");
						skills.add(new PlayerSkillEntry(id, lv, skillType, PersistentState.UPDATED));
					}
				}
			}
		}
		catch (Exception e) {
			log.error("Could not restore SkillList data for player: " + playerId + " from DB: " + e.getMessage(), e);
		}
		return new PlayerSkillList(skills);
	}

	/**
	 * Stores all player skills according to their persistence state
	 */
	@Override
	public boolean storeSkills(Player player) {
		List<PlayerSkillEntry> skillsDeleted = Lists.newArrayList(player.getSkillList().getDeletedSkills());
		List<PlayerSkillEntry> skillsActive = Lists.newArrayList(player.getSkillList().getAllSkills());
		store(player, skillsDeleted);
		store(player, skillsActive);

		return true;
	}

	private void store(Player player, List<PlayerSkillEntry> skills) {
		Connection con = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			con.setAutoCommit(false);

			deleteSkills(con, player, skills);
			addSkills(con, player, skills);
			updateSkills(con, player, skills);

		}
		catch (SQLException e) {
			log.error("Failed to open connection to database while saving SkillList for player " + player.getObjectId());
		}
		finally {
			MySQLDatabaseFactory.close(con);
		}

		for (PlayerSkillEntry skill : skills) {
			skill.setPersistentState(PersistentState.UPDATED);
		}
	}

	private void addSkills(Connection con, Player player, List<PlayerSkillEntry> skills) {

		Collection<PlayerSkillEntry> skillsToInsert = Collections2.filter(skills, skillsToInsertPredicate);
		if (GenericValidator.isBlankOrNull(skillsToInsert)) {
			return;
		}

		PreparedStatement ps = null;
		try {
			ps = con.prepareStatement(INSERT_QUERY);

			for (PlayerSkillEntry skill : skillsToInsert) {
				ps.setInt(1, player.getObjectId());
				ps.setInt(2, skill.getSkillId());
				ps.setInt(3, skill.getSkillLevel());
				ps.setInt(4, skill.getSkillType());
				ps.addBatch();
			}

			ps.executeBatch();
			con.commit();
		}
		catch (SQLException e) {
			log.error("Can't add skills for player: " + player.getObjectId(), e);
		}
		finally {
			MySQLDatabaseFactory.close(ps);
		}
	}

	private void updateSkills(Connection con, Player player, List<PlayerSkillEntry> skills) {

		Collection<PlayerSkillEntry> skillsToUpdate = Collections2.filter(skills, skillsToUpdatePredicate);
		if (GenericValidator.isBlankOrNull(skillsToUpdate)) {
			return;
		}

		PreparedStatement ps = null;
		try {
			ps = con.prepareStatement(UPDATE_QUERY);

			for (PlayerSkillEntry skill : skillsToUpdate) {
				ps.setInt(1, skill.getSkillLevel());
				ps.setInt(2, player.getObjectId());
				ps.setInt(3, skill.getSkillId());
				ps.addBatch();
			}

			ps.executeBatch();
			con.commit();
		}
		catch (SQLException e) {
			log.error("Can't update skills for player: " + player.getObjectId());
		}
		finally {
			MySQLDatabaseFactory.close(ps);
		}
	}

	private void deleteSkills(Connection con, Player player, List<PlayerSkillEntry> skills) {

		Collection<PlayerSkillEntry> skillsToDelete = Collections2.filter(skills, skillsToDeletePredicate);
		if (GenericValidator.isBlankOrNull(skillsToDelete)) {
			return;
		}

		PreparedStatement ps = null;
		try {
			ps = con.prepareStatement(DELETE_QUERY);

			for (PlayerSkillEntry skill : skillsToDelete) {
				ps.setInt(1, player.getObjectId());
				ps.setInt(2, skill.getSkillId());
				ps.addBatch();
			}

			ps.executeBatch();
			con.commit();
		}
		catch (SQLException e) {
			log.error("Can't delete skills for player: " + player.getObjectId());
		}
		finally {
			MySQLDatabaseFactory.close(ps);
		}
	}
}
