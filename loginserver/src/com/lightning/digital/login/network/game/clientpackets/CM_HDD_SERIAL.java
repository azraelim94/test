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

import org.slf4j.LoggerFactory;

import com.lightning.digital.login.controller.AccountController;
import com.lightning.digital.login.network.game.GsClientPacket;


/**
 * @author ViAl
 *
 */
public class CM_HDD_SERIAL extends GsClientPacket {

	private int accountId;
	private String hddSerial;
	
	@Override
	protected void readImpl() {
		accountId = readD();
		hddSerial = readS();
	}
	
	@Override
	protected void runImpl() {
		if(!AccountController.getInstance().refreshAccountsLastHDDSerial(accountId, hddSerial))
				LoggerFactory.getLogger(CM_HDD_SERIAL.class).error("[WARN] We just weren't able to update account_data.last_hdd_serial for accountId "+accountId);
	}
}
