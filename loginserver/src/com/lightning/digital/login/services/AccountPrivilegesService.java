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
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.database.DatabaseLoader;
import com.lightning.digital.login.database.dao.AccountPrivilegesDAO;
import com.lightning.digital.login.model.Account;

/**
 * @author WeRn
 *
 */
public class AccountPrivilegesService {

	private static Logger log = LoggerFactory.getLogger(AccountPrivilegesService.class);
	private static final AccountPrivilegesService instance = new AccountPrivilegesService();
	
	public static AccountPrivilegesService getInstance() {
		return instance;
	}
	
	public AccountPrivilegesService() {
		log.info("[AccountPrivilegesService]: load service.");
		deleteOldPrivileges();
	}
	
	public void loadPremium(Account account) {
		Timestamp endDate = getDAO().select(account.getId());
		if (endDate != null) {
			if (endDate.getTime() < System.currentTimeMillis()) {
				getDAO().delete(account.getId());
			}
			else {
				account.setPremium(true);
				account.setPremiumEndTime(endDate.getTime());
			}
		}
		else {
			account.setPremium(false);
			account.setPremiumEndTime(0);
		}
	}
	
	public void deleteOldPrivileges() {
		log.info("[AccountPrivilegesService]: load task -  delete old privileges.");
		for (Entry<Integer, Timestamp> i : getDAO().load().entrySet()) {
			if (i.getValue().getTime() < System.currentTimeMillis()) {
				getDAO().delete(i.getKey());
				log.info("[AccountPrivilegesService]: Delete premium account. Account: " + i.getKey() + ".");
			}
		}
	}
	
	private AccountPrivilegesDAO getDAO() {
		return DatabaseLoader.get(AccountPrivilegesDAO.class);
	}
}
