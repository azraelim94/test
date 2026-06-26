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
import com.lightning.digital.login.database.dao.BannedAccountDAO;

/**
 * @author WeRn
 *
 */
public class AccountBanService {
	
	private static final Logger log = LoggerFactory.getLogger(AccountBanService.class);
	private static AccountBanService instance = new AccountBanService();
	private BannedAccountDAO dao = DatabaseLoader.get(BannedAccountDAO.class);
	
	private Map<Integer, Timestamp> bannedList = new HashMap<>();

	public static AccountBanService getInstance() {
		return instance;
	}

	public AccountBanService() {
		bannedList = dao.load();
		log.info("[AccountBanService]: Load service.");
	}

	public void unban(int accountID) {
		if(bannedList.containsKey(accountID)) {
			bannedList.remove(accountID);
			dao.remove(accountID);
		}
	}

	public void ban(int accountID, long time) {
		this.bannedList.put(accountID, new Timestamp(time));
		this.dao.update(accountID, time);
	}

	public final Map<Integer, Timestamp> getMap() {
		return this.bannedList;
	}
}
