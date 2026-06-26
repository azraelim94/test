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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.database.dao.BannedAccountDAO;

import core.databaseOld.DB;

/**
 * @author WeRn
 *
 */
public class BannedAccountMySQL extends BannedAccountDAO {
	
	private static final Logger log = LoggerFactory.getLogger(BannedAccountMySQL.class);
	
	@Override
	public boolean update(int accountID, long time) {
		boolean success = false;
		PreparedStatement ps = DB.prepareStatement("REPLACE INTO `login_banned_account` (`account_id`) VALUES (?)");
		try {
			ps.setInt(1, accountID);
			success = ps.executeUpdate() > 0;
		}
		catch (SQLException e) {
			log.error("Error storing account id ban " + accountID, e);
		}
		finally {
			DB.close(ps);
		}
		return success;
	}

	@Override
	public boolean remove(int accountID) {
		boolean success = false;
		PreparedStatement ps = DB.prepareStatement("DELETE FROM `login_banned_account` WHERE account_id=?");
		try {
			ps.setInt(1, accountID);
			success = ps.executeUpdate() > 0;
		}
		catch (SQLException e) {
			log.error("Error removing account ID serial " + accountID, e);
		}
		finally {
			DB.close(ps);
		}
		return success;
	}

	@Override
	public Map<Integer, Timestamp> load() {
		Map<Integer, Timestamp> map = new HashMap<>();
		PreparedStatement ps = DB.prepareStatement("SELECT * FROM `login_banned_account`");
		try {
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				int accountID = rs.getInt("account_id");
				Timestamp time = rs.getTimestamp("date_end");
				map.put(accountID, time);
			}
		}
		catch (SQLException e) {
			log.error("Error loading last saved server time", e);
		}
		finally {
			DB.close(ps);
		}
		return map;
	}


	@Override
	public void cleanExpiredBans() {
		DB.insertUpdate("DELETE FROM `login_banned_account` WHERE date_end < current_date");
	}
}