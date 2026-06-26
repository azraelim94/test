/**
 * This file is part of Aion-Lightning <aion-lightning.org>.
 *
 *  Aion-Lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 2 of the License, or
 *  (at your option) any later version.
 *
 *  Aion-Lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details. *
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Aion-Lightning.
 *  If not, see <http://www.gnu.org/licenses/>.
 *
 *
 * Credits goes to all Open Source Core Developer Groups listed below
 * Please do not change here something, ragarding the developer credits, except the "developed by XXXX".
 * Even if you edit a lot of files in this source, you still have no rights to call it as "your Core".
 * Everybody knows that this Emulator Core was developed by Aion Lightning 
 * @-Aion-Unique-
 * @-Aion-Lightning
 * @Aion-Engine
 * @Aion-Extreme
 * @Aion-NextGen
 * @Aion-Core Dev.
 */
package org.lightning.digital.game.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import org.lightning.digital.game.database.dao.AccountPassportsDAO;
import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.model.account.Passport;
import org.lightning.digital.game.model.account.PassportsList;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.MySQLDatabaseFactory;

/**
 * @author ViAl
 * @rework Luzien
 */
public class AccountPassportsMySQL extends AccountPassportsDAO {

	private static final Logger log = LoggerFactory.getLogger(AccountPassportsMySQL.class);
	public static final String SELECT_QUERY = "SELECT `passportid`, `rewarded`, `arrive_date` FROM `account_passports` WHERE `account_id`=?";
	public static final String UPDATE_QUERY = "UPDATE `account_passports` SET `rewarded`=? WHERE `account_id`=? AND `passportid`=?";
	public static final String RESET_LASTSTAMPS_QUERY = "UPDATE `account_stamps` SET `last_stamp`=NULL";
	public static final String RESET_STAMPS_QUERY = "UPDATE `account_stamps` SET `stamps`=0";
	public static final String INSERT_QUERY = "INSERT INTO `account_passports` (`account_id`, `passportid`, `rewarded`, `arrive_date`) VALUES (?,?,?,?)";
	public static final String DELETE_QUERY = "DELETE FROM `account_passports` WHERE account_id = ? AND passportid = ? and arrive_date = ?";
	public static final String INSERT_STAMPS_QUERY = "INSERT INTO `account_stamps` (`account_id`, `stamps`, `last_stamp`) VALUES (?,?,?)";
	public static final String UPDATE_STAMPS_QUERY = "UPDATE `account_stamps` SET `stamps`= ?, `last_stamp`  = ? WHERE `account_id` = ?";
	public static final String SELECT_STAMPS_QUERY = "SELECT `stamps`, `last_stamp` FROM `account_stamps` WHERE `account_id`=?";
	
	@Override
	public void load(Account account) {
		PassportsList passportList = new PassportsList();
		try {
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_QUERY);) {
				stmt.setInt(1, account.getId());
				try (ResultSet rset = stmt.executeQuery();) {
					while (rset.next()) {
						int passportId = rset.getInt("passportid");
						boolean rewarded = rset.getInt("rewarded") != 0;
						Timestamp arriveDate = rset.getTimestamp("arrive_date");
						Passport pp = new Passport(passportId, rewarded, arriveDate);
						pp.setState(PersistentState.UPDATED);
						passportList.addPassport(pp);
					}
					account.setPassportsList(passportList);
				}
			}
			try (Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = con.prepareStatement(SELECT_STAMPS_QUERY);) {
				stmt.setInt(1, account.getId());
				try (ResultSet rset = stmt.executeQuery();) {
				   int stamps = 0;
				   Timestamp last_stamp = null;
					if (rset.next()) {
						stamps = rset.getInt("stamps");
						last_stamp = rset.getTimestamp("last_stamp");
					}
					else {
					   insertStamps(account.getId());
					}
					account.setPassportStamps(stamps);
					account.setLastStamp(last_stamp);
				}
			}
		}
		catch (Exception e) {
			log.error("Could not restore completed passport data for account: " + account.getId() + " from DB: " + e.getMessage(), e);
		}
	}
	
	@Override
	public void store(int accountId, List<Passport> pList) { 
	   for(Passport passport : pList) {
			switch(passport.getState()) {
				case NEW:
					addPassports(accountId, passport);
					break;
				case UPDATE_REQUIRED:
					updatePassport(accountId, passport);
					break;
				case DELETED:
					deletePassport(accountId, passport);
					break;
			}
			passport.setState(PersistentState.UPDATED);
		}
	}
	
	@Override
	public void store(Account account) { 
	   store(account.getId(), account.getPassportsList().getAllPassports());
	   updateStamps(account);
	}
	
	
	
	private void addPassports(int accountId, Passport passport) {
		try {
			try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = conn.prepareStatement(INSERT_QUERY);) {
				ps.setInt(1, accountId);
				ps.setInt(2, passport.getId());
				ps.setInt(3, passport.isRewarded() ? 1 : 0);
				ps.setTimestamp(4, passport.getArriveDate());
				ps.executeUpdate();
			}
		}
		catch (SQLException e) {
			log.error("Error while adding passports for account "+accountId, e);
		}
	}

	private void updatePassport(int accountId, Passport passport) {
		try {
			try(Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement(UPDATE_QUERY);) {
				ps.setInt(1, passport.isRewarded() ? 1 : 0);
				ps.setInt(2, accountId);
				ps.setInt(3, passport.getId());
				ps.executeUpdate();
			}
		}
		catch (SQLException e) {
			log.error("Failed to update existing passports for account " + accountId, e);
		}
	}
	
	private void deletePassport(int accountId, Passport passport) {
		try {
			try(Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement(DELETE_QUERY);) {
				ps.setInt(1, accountId);
				ps.setInt(2, passport.getId());
				ps.setTimestamp(3, passport.getArriveDate());
				ps.executeUpdate();
			}
		}
		catch (SQLException e) {
			log.error("Failed to delete passports for account " + accountId, e);
		}
	}
	
	private void insertStamps(int accountId) {
		try {
			try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = conn.prepareStatement(INSERT_STAMPS_QUERY);) {
				ps.setInt(1, accountId);
				ps.setInt(2, 0);
				ps.setTimestamp(3, null);
				ps.executeUpdate();
			}
		}
		catch (SQLException e) {
			log.error("Error while adding stamos for account "+accountId, e);
		}
	}
	
	private void updateStamps(Account account) {
		try {
			try(Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement(UPDATE_STAMPS_QUERY);) {
				ps.setInt(1, account.getPassportStamps());
				ps.setTimestamp(2, account.getLastStamp());
				ps.setInt(3, account.getId());
				ps.executeUpdate();
			}
		}
		catch (SQLException e) {
			log.error("Failed to update existing passports for account " + account.getId(), e);
		}
	}

	@Override
	public void resetAllPassports() {
		try {
			try(Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement(RESET_LASTSTAMPS_QUERY);) {
				ps.executeUpdate();
			}
		}
		catch (SQLException e) {
			log.error("Failed to reset all passports", e);
		}
	}

	@Override
	public void resetAllStamps() {
		try {
			try(Connection con = MySQLDatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement(RESET_STAMPS_QUERY);) {
				ps.executeUpdate();
			}
		}
		catch (SQLException e) {
			log.error("Failed to reset all stamps", e);
		}
	}
}
