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
package com.lightning.digital.login.network.game.clientpackets;

import com.lightning.digital.login.database.DatabaseLoader;
import com.lightning.digital.login.database.dao.AccountsLogDAO;
import com.lightning.digital.login.network.game.GsClientPacket;


/**
 * @author ViAl
 *
 */
public class CM_ACCOUNT_LOGIN_LOG extends GsClientPacket {

	private int accountId;
	private int gameserverId;
	private long time;
	private String ip;
	private String mac;
	private String hddSerial;
	
	@Override
	protected void readImpl() {
		accountId = readD();
		gameserverId = readD();
		time = readQ();
		ip = readS();
		mac = readS();
		hddSerial = readS();
	}

	@Override
	protected void runImpl() {
		DatabaseLoader.get(AccountsLogDAO.class).addRecord(accountId, gameserverId, time, ip, mac, hddSerial);
	}
	
}
