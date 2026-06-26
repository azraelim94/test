/*
 *   Lightning Digital - Login Server Aion - core Aion emulator emu.
 *   Copyright (C) 2018-2019  Lightning Digital <lightning-digital.ru>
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
package com.lightning.digital.login.services;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.database.DatabaseLoader;
import com.lightning.digital.login.database.dao.BannedIpDAO;

/**
 * @author WeRn
 *
 */
public class IpBanService {

	private static final Logger log = LoggerFactory.getLogger(IpBanService.class);
	private static IpBanService instance = new IpBanService();
	private BannedIpDAO dao = DatabaseLoader.get(BannedIpDAO.class);
	
	private Map<String, Timestamp> bannedList = new HashMap<>();

	public static IpBanService getInstance() {
		return instance;
	}

	public IpBanService() {
		bannedList = dao.load();
		log.info("[IpBanService]: Load service.");
	}

	public void unban(String ip) {
		if(bannedList.containsKey(ip)) {
			bannedList.remove(ip);
			dao.remove(ip);
		}
	}

	public void ban(String ip, long time) {
		this.bannedList.put(ip, new Timestamp(time));
		this.dao.update(ip, time);
	}

	public final Map<String, Timestamp> getMap() {
		return this.bannedList;
	}
}
