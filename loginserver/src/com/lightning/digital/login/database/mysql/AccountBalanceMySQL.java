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
package com.lightning.digital.login.database.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.database.dao.AccountBalanceDAO;
import com.lightning.digital.sdk.database.MySQLDatabaseFactory;


/**
 * @author WeRn
 *
 */
public class AccountBalanceMySQL extends AccountBalanceDAO {
	
	private static final Logger log = LoggerFactory.getLogger(AccountBalanceMySQL.class);
	private static final String SELECT_TOLL_QUERY = "SELECT balance FROM login_account_data WHERE id = ?";
	private static final String DECREASE_TOLL_QUERY = "UPDATE login_account_data SET balance = balance - ? WHERE id = ?";
	private static final String INCREASE_TOLL_QUERY = "UPDATE login_account_data SET balance = balance + ? WHERE id = ?";
	
	@Override
	public int getBalance(int accountId) {
		int toll = 0;
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(SELECT_TOLL_QUERY)) {
			stmt.setInt(1, accountId);
			try(ResultSet rset = stmt.executeQuery()) {
				if(rset.next())
					toll = rset.getInt("balance");
			}
		}
		catch(Exception e) {
			log.error("Error while loading balance for account ID: "+accountId, e);
		}
		return toll;
	}

	@Override
	public boolean decreaseBalance(int accountId, int amount) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(DECREASE_TOLL_QUERY)) {
			stmt.setInt(1, amount);
			stmt.setInt(2, accountId);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error while decreasing balance for account ID: "+accountId, e);
			return false;
		}
		return true;
	}

	@Override
	public boolean increaseBalance(int accountId, int amount) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(INCREASE_TOLL_QUERY)) {
			stmt.setInt(1, amount);
			stmt.setInt(2, accountId);
			stmt.executeUpdate();
		}
		catch(Exception e) {
			log.error("Error while increasing balance for account ID: "+accountId, e);
			return false;
		}
		return true;
	}
}
