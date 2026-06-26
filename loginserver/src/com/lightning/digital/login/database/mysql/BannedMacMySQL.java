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

import com.lightning.digital.login.database.dao.BannedMacDAO;

import core.databaseOld.DB;

/**
 * @author WeRn
 *
 */
public class BannedMacMySQL extends BannedMacDAO {
	
	private static final Logger log = LoggerFactory.getLogger(BannedMacMySQL.class);
	
	@Override
	public boolean update(String mac, long time) {
		boolean success = false;
		PreparedStatement ps = DB.prepareStatement("REPLACE INTO `login_banned_mac` (`mac`) VALUES (?)");
		try {
			ps.setString(1, mac);
			success = ps.executeUpdate() > 0;
		}
		catch (SQLException e) {
			log.error("Error storing mac address ban "+mac, e);
		}
		finally {
			DB.close(ps);
		}
		return success;
	}

	@Override
	public boolean remove(String mac) {
		boolean success = false;
		PreparedStatement ps = DB.prepareStatement("DELETE FROM `login_banned_mac` WHERE mac=?");
		try {
			ps.setString(1, mac);
			success = ps.executeUpdate() > 0;
		}
		catch (SQLException e) {
			log.error("Error removing mac address " + mac, e);
		}
		finally {
			DB.close(ps);
		}
		return success;
	}

	@Override
	public Map<String, Timestamp> load() {
		Map<String, Timestamp> map = new HashMap<>();
		PreparedStatement ps = DB.prepareStatement("SELECT * FROM `login_banned_mac`");
		try {
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				String serial = rs.getString("mac");
				Timestamp time = rs.getTimestamp("date_end");
				map.put(serial, time);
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
		DB.insertUpdate("DELETE FROM `login_banned_mac` WHERE date_end < current_date");
	}
}