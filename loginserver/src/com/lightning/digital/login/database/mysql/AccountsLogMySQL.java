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
import java.sql.Timestamp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.database.dao.AccountsLogDAO;
import com.lightning.digital.sdk.database.MySQLDatabaseFactory;


/**
 * @author ViAl
 *
 */
public class AccountsLogMySQL extends AccountsLogDAO {

	private static final Logger log = LoggerFactory.getLogger(AccountsLogDAO.class);
	private static final String INSERT_QUERY = "INSERT INTO accounts_log(account_id, gameserver_id, date, ip, mac, hdd_serial) VALUES (?, ?, ?, ?, ?, ?)";
	
	@Override
	public void addRecord(int accountId, int gameserverId, long time, String ip, String mac, String hddSerial) {
		try(Connection conn = MySQLDatabaseFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(INSERT_QUERY)) {
			stmt.setInt(1, accountId);
			stmt.setInt(2, gameserverId);
			stmt.setTimestamp(3, new Timestamp(time));
			stmt.setString(4, ip);
			stmt.setString(5, mac);
			stmt.setString(6, hddSerial);
			stmt.execute();
		}
		catch(Exception e) {
			log.error("Error while inserting account login log.", e);
		}
	}
}
