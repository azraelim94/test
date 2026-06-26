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

import java.sql.Timestamp;

import com.lightning.digital.login.database.DatabaseLoader;
import com.lightning.digital.login.database.dao.AccountPrivilegesDAO;
import com.lightning.digital.login.network.game.GsClientPacket;
import com.lightning.digital.login.network.game.serverpackets.SM_PREMIUM_DISABLED;

/**
 * @author WeRn
 */
public class CM_PREMIUM_UPDATE extends GsClientPacket {
	
	@SuppressWarnings("unused")
	private byte serverId;
	private int accountId;
	private int currentPlayerId;

	@Override
	protected void readImpl() {
		serverId = (byte)readC();
		accountId = readD();
		currentPlayerId = readD();
	}
	
	@Override
	protected void runImpl() {
		Timestamp endDate = DatabaseLoader.get(AccountPrivilegesDAO.class).select(accountId);
		if (endDate == null) {
			return;
		}
		if (System.currentTimeMillis() >= endDate.getTime()) {
			DatabaseLoader.get(AccountPrivilegesDAO.class).delete(accountId);
			this.getConnection().sendPacket(new SM_PREMIUM_DISABLED(accountId, currentPlayerId));
		}
	}
}
