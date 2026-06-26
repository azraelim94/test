/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.login.clientpackets;

import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.network.login.LsClientPacket;
import org.lightning.digital.game.services.ban.MACBanService;

/**
 * @author WeRn
 *
 */
public class CM_MAC_BAN_LIST extends LsClientPacket {
	
	private int count;
	
	public CM_MAC_BAN_LIST(int opCode) {
		super(opCode);
	}

	@Override
	protected void readImpl() {
		count = readD();
		for(int a = 0; a < count; a++) {
			MACBanService.getInstance().loadBan(readS());
		}
	}

	@Override
	protected void runImpl() {
		LoggerManager.info("Loaded " + count + " MAC ban entries.", LoggerType.BAN_MAC);
	}
}
