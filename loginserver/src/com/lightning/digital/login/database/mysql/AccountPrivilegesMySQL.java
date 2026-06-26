/*
 *   Lightning Digital - Game Server Aion - core Aion emulator emu.
 *   Copyright (C) 2018  WeRn <Lightning-digital.ovh>
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.lightning.digital.login.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.database.dao.AccountPrivilegesDAO;
import com.lightning.digital.sdk.database.MySQLDatabaseFactory;

/**
 * @author WeRn
 *
 */
public class AccountPrivilegesMySQL extends AccountPrivilegesDAO {
	
	private static final Logger log = LoggerFactory.getLogger(AccountPrivilegesMySQL.class);
	
	private static final String SELECT_QUERY = "SELECT end_date FROM `login_account_privileges` WHERE account_id=?;";
	private static final String SELECT_QUERY_2 = "SELECT account_id, end_date FROM `login_account_privileges`;";
	private static final String DELETE_QUERY = "DELETE FROM `login_account_privileges` WHERE account_id=?;";

	@Override
	public Timestamp select(int accountId) {
		Timestamp endDate = null;
		Connection conn = null;
		PreparedStatement stmt = null;
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(SELECT_QUERY);
			stmt.setInt(1, accountId);
			ResultSet rset = stmt.executeQuery();
			if (rset.next())
				endDate = rset.getTimestamp("end_date");
		}
		catch(SQLException e) {
			log.error("Error AccountPrivilegesMySQL.select.", e);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
		return endDate;
	}
	
	@Override
	public Map<Integer, Timestamp> load() {
		Map<Integer, Timestamp> privileges = new HashMap<>();
		Connection conn = null;
		PreparedStatement stmt = null;
		
		try {
			conn = MySQLDatabaseFactory.getConnection();
			stmt = conn.prepareStatement(SELECT_QUERY_2);
			ResultSet rset = stmt.executeQuery();
			while(rset.next()) {
				int accountId = rset.getInt("account_id");
				Timestamp end = rset.getTimestamp("end_date");
				privileges.put(accountId, end);
			}
		}
		catch(SQLException e) {
			log.error("Error AccountPrivilegesMySQL.load.", e);
		}
		finally {
			MySQLDatabaseFactory.close(stmt, conn);
		}
		return privileges;
	}

	@Override
	public void delete(int accountId) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(DELETE_QUERY)) {
			stmt.setInt(1, accountId);
			stmt.executeUpdate();
		}
		catch(SQLException e) {
			log.error("Error in AccountPrivilegesMySQL.delete.", e);
		}
	}
}