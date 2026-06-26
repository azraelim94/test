/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.lightning.digital.login.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.configs.database.AccountMySQLConfig;
import com.lightning.digital.login.database.dao.AccountDAO;
import com.lightning.digital.login.model.Account;
import com.lightning.digital.sdk.database.MySQLDatabaseFactory;

import core.databaseOld.DB;
import core.databaseOld.IUStH;

/**
 * 
 * @author WeRn
 */
public class AccountMySQL extends AccountDAO {

	private static final Logger log = LoggerFactory.getLogger(AccountMySQL.class);
	
	@Override
	public Account getAccount(String name) {
		Account account = null;
		Connection con = null;
		PreparedStatement stmt = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			stmt = con.prepareStatement(AccountMySQLConfig.ACCOUNT_FOR_NAME);
			stmt.setString(1, name);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				account = new Account();
				account.setId(rs.getInt("id"));
				account.setName(rs.getString("name"));
				account.setPasswordHash(rs.getString("password"));
				account.setActivated(rs.getByte("activated"));
				account.setAccessLevel(rs.getByte("access_level"));
				account.setLastServer(rs.getByte("last_server"));
				account.setLastIp(rs.getString("last_ip"));
				account.setLastMac(rs.getString("last_mac"));
				account.setLastHdd(rs.getString("last_hdd"));
				account.setSessionId(rs.getString("session_id"));
				account.setBalance(rs.getInt("balance"));
				account.setUserName(rs.getString("username"));
				account.setControllBan(rs.getInt("is_banned") == 0 ? false : true);
				account.setTwoFactor(rs.getInt("two_factor") == 0 ? false : true);
			}
		}
		catch (Exception e) {
			log.error("Error AccountMySQL.getAccount", e);
		}
		finally {
			DB.close(stmt);
		}
		return account;
	}
	
	@Override
	public Account getAccount(int id) {
		Account account = null;
		Connection con = null;
		PreparedStatement stmt = null;
		try {
			con = MySQLDatabaseFactory.getConnection();
			stmt = con.prepareStatement(AccountMySQLConfig.ACCOUNT_FOR_ID);
			stmt.setInt(1, id);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				account = new Account();
				account.setId(rs.getInt("id"));
				account.setName(rs.getString("name"));
				account.setPasswordHash(rs.getString("password"));
				account.setActivated(rs.getByte("activated"));
				account.setAccessLevel(rs.getByte("access_level"));
				account.setLastServer(rs.getByte("last_server"));
				account.setLastIp(rs.getString("last_ip"));
				account.setLastMac(rs.getString("last_mac"));
				account.setLastHdd(rs.getString("last_hdd"));
				account.setSessionId(rs.getString("session_id"));
				account.setBalance(rs.getInt("balance"));
				account.setUserName(rs.getString("username"));
				account.setControllBan(rs.getInt("is_banned") == 0 ? false : true);
				account.setTwoFactor(rs.getInt("two_factor") == 0 ? false : true);
			}
		}
		catch (Exception e) {
			log.error("Error AccountMySQL.getAccount", e);
		}
		finally {
			DB.close(stmt);
		}
		return account;
	}

	@Override
	public int getAccountId(String name) {
		int id = -1;
		PreparedStatement st = DB.prepareStatement("SELECT `id` FROM login_account_data WHERE `name` = ?");

		try {
			st.setString(1, name);

			ResultSet rs = st.executeQuery();

			rs.next();

			id = rs.getInt("id");
		}
		catch (SQLException e) {
			log.error("Can't select id after account insertion", e);
		}
		finally {
			DB.close(st);
		}

		return id;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public int getAccountCount() {
		PreparedStatement st = DB.prepareStatement("SELECT count(*) AS c FROM login_account_data");
		ResultSet rs = DB.executeQuerry(st);

		try {
			rs.next();

			return rs.getInt("c");
		}
		catch (SQLException e) {
			log.error("Can't get account count", e);
		}
		finally {
			DB.close(st);
		}

		return -1;
	}


	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean updateAccount(Account account) {
		int result = 0;
		PreparedStatement st = DB
			.prepareStatement("UPDATE login_account_data SET `name` = ?, `password` = ?, access_level = ?, last_server = ? WHERE `id` = ?");

		try {
			st.setString(1, account.getName());
			st.setString(2, account.getPasswordHash());
			st.setByte(3, account.getAccessLevel());
			st.setByte(4, account.getLastServer());
			st.executeUpdate();
		}
		catch (SQLException e) {
			log.error("Can't update account");
		}
		finally {
			DB.close(st);
		}

		return result > 0;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean updateLastServer(final int accountId, final byte lastServer) {
		return DB.insertUpdate("UPDATE login_account_data SET last_server = ? WHERE id = ?", new IUStH() {

			@Override
			public void handleInsertUpdate(PreparedStatement preparedStatement) throws SQLException {
				preparedStatement.setByte(1, lastServer);
				preparedStatement.setInt(2, accountId);
				preparedStatement.execute();
			}
		});
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean updateLastIp(final int accountId, final String ip) {
		return DB.insertUpdate("UPDATE login_account_data SET last_ip = ? WHERE id = ?", new IUStH() {

			@Override
			public void handleInsertUpdate(PreparedStatement preparedStatement) throws SQLException {
				preparedStatement.setString(1, ip);
				preparedStatement.setInt(2, accountId);
				preparedStatement.execute();
			}
		});
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String getLastIp(final int accountId) {
		String lastIp = "";
		PreparedStatement st = DB.prepareStatement("SELECT `last_ip` FROM `login_account_data` WHERE `id` = ?");

		try {
			st.setInt(1, accountId);
			ResultSet rs = st.executeQuery();
			if (rs.next()) {
				lastIp = rs.getString("last_ip");
			}
		}
		catch (Exception e) {
			log.error("Can't select last IP of account ID: " + accountId, e);
			return "";
		}
		finally {
			DB.close(st);
		}

		return lastIp;
	}
	
	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean updateLastMac(final int accountId, final String mac) {
		return DB.insertUpdate("UPDATE `login_account_data` SET `last_mac` = ? WHERE `id` = ?", new IUStH() {

			@Override
			public void handleInsertUpdate(PreparedStatement preparedStatement) throws SQLException {
				preparedStatement.setString(1, mac);
				preparedStatement.setInt(2, accountId);
				preparedStatement.execute();
			}
		});
	}
	
	@Override
	public boolean updateLastHDDSerial(final int accountId, final String hddSerial) {
		return DB.insertUpdate("UPDATE `login_account_data` SET `last_hdd` = ? WHERE `id` = ?", new IUStH() {

			@Override
			public void handleInsertUpdate(PreparedStatement preparedStatement) throws SQLException {
				preparedStatement.setString(1, hddSerial);
				preparedStatement.setInt(2, accountId);
				preparedStatement.execute();
			}
		});
	}
	
	@Override
	public boolean updateAllowedHDDSerial(final int accountId, final String hddSerial) {
		return DB.insertUpdate("UPDATE `login_account_data` SET `allowed_hdd` = ? WHERE `id` = ?", new IUStH() {

			@Override
			public void handleInsertUpdate(PreparedStatement preparedStatement) throws SQLException {
				preparedStatement.setString(1, hddSerial);
				preparedStatement.setInt(2, accountId);
				preparedStatement.execute();
			}
		});
	}
	
	@Override
	public boolean updateAllowedIP(final int accountId, final String ip) {
		return DB.insertUpdate("UPDATE `login_account_data` SET `allowed_ip` = ? WHERE `id` = ?", new IUStH() {

			@Override
			public void handleInsertUpdate(PreparedStatement preparedStatement) throws SQLException {
				preparedStatement.setString(1, ip);
				preparedStatement.setInt(2, accountId);
				preparedStatement.execute();
			}
		});
	}
	
	@Override
	public boolean updateSessionID(final int accountId, final String session) {
		return DB.insertUpdate("UPDATE `login_account_data` SET `session_id` = ? WHERE `id` = ?", new IUStH() {

			@Override
			public void handleInsertUpdate(PreparedStatement preparedStatement) throws SQLException {
				preparedStatement.setString(1, session);
				preparedStatement.setInt(2, accountId);
				preparedStatement.execute();
			}
		});
	}
	
	public boolean updateDonat(final int accountId, int value) {
		return DB.insertUpdate("UPDATE login_account_data SET balance = ? WHERE id = ?", new IUStH() {

			@Override
			public void handleInsertUpdate(PreparedStatement preparedStatement) throws SQLException {
				preparedStatement.setInt(1, value);
				preparedStatement.setInt(2, accountId);
				preparedStatement.execute();
			}
		});
	}
}
