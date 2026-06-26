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
import com.lightning.digital.login.database.dao.AccountDAO;
import com.lightning.digital.login.model.Account;
import com.lightning.digital.login.network.game.GsClientPacket;
import com.lightning.digital.login.network.game.serverpackets.SM_LS_CONTROL_RESPONSE;

/**
 * @author Aionchs-Wylovech
 */
public class CM_LS_CONTROL extends GsClientPacket {

	private String accountName;

	private int param;

	private int type;

	private String playerName;

	private String adminName;

	private boolean result;

	@Override
	protected void readImpl() {

		type = readC();
		adminName = readS();
		accountName = readS();
		playerName = readS();
		param = readC();
	}

	@Override
	protected void runImpl() {

		Account account = DatabaseLoader.get(AccountDAO.class).getAccount(accountName);
		switch (type) {
		case 1:
			account.setAccessLevel((byte) param);
			break;
		}
		result = DatabaseLoader.get(AccountDAO.class).updateAccount(account);
		sendPacket(new SM_LS_CONTROL_RESPONSE(type, result, playerName, account.getId(), param, adminName));
	}
}
