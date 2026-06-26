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
package com.lightning.digital.login.database.dao;

import com.lightning.digital.login.model.Account;
import com.lightning.digital.sdk.interfaces.DAO;

/**
 * 
 * @author WeRn
 */
public abstract class AccountDAO implements DAO {

	public abstract Account getAccount(String name);
	
	public abstract Account getAccount(int id);

	public abstract int getAccountId(String name);

	public abstract int getAccountCount();

	public abstract boolean updateAccount(Account account);

	public abstract boolean updateLastServer(int accountId, byte lastServer);

	public abstract boolean updateLastIp(int accountId, String ip);

	public abstract String getLastIp(int accountId);

	public abstract boolean updateLastMac(int accountId, String mac);

	public abstract boolean updateLastHDDSerial(int accountId, String mac);

	public abstract boolean updateAllowedHDDSerial(int accountId, String hddSerial);

	public abstract boolean updateAllowedIP(int accountId, String ip);

	public abstract boolean updateSessionID(int accountId, String session);

	public abstract boolean updateDonat(final int accountId, int value);

	@Override
	public final String getClassName() {
		return AccountDAO.class.getName();
	}

}
