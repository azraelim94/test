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

import com.lightning.digital.login.GameServerTable;
import com.lightning.digital.login.controller.AccountController;
import com.lightning.digital.login.model.Account;
import com.lightning.digital.login.network.game.GsClientPacket;
import com.lightning.digital.login.network.game.serverpackets.SM_REQUEST_KICK_ACCOUNT;

/**
 * Reads the list of accoutn id's that are logged to game server
 * 
 * @author SoulKeeper
 */
public class CM_ACCOUNT_LIST extends GsClientPacket {

	private String[] accountNames;

	@Override
	protected void readImpl() {
		accountNames = new String[readD()];
		for (int i = 0; i < accountNames.length; i++) {
			accountNames[i] = readS();
		}
	}

	@Override
	protected void runImpl() {
		for (String s : accountNames) {
			Account a = AccountController.getInstance().loadAccount(s);
			if (GameServerTable.isAccountOnAnyGameServer(a)) {
				this.getConnection().sendPacket(new SM_REQUEST_KICK_ACCOUNT(a.getId()));
				continue;
			}
			getConnection().getGameServerInfo().addAccountToGameServer(a);
		}
	}
}
