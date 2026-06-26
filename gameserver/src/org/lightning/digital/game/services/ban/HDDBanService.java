/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services.ban;

import org.lightning.digital.game.network.login.LoginServer;
import org.lightning.digital.game.network.login.serverpackets.pp.SM_HDD_BAN;

/**
 * @author WeRn
 *
 */
public class HDDBanService {


	public static HDDBanService getInstance() {
		return SingletonHolder.instance;
	}

	private static final class SingletonHolder {
		protected static final HDDBanService instance = new HDDBanService();
	}

	public void addBan(String serial) {
		LoginServer.getInstance().sendPacket(new SM_HDD_BAN(BanAction.BAN, serial));
	}

	public void removeBan(String serial) {
		LoginServer.getInstance().sendPacket(new SM_HDD_BAN(BanAction.UNBAN, serial));
	}

	public void loadBan(String serial) {
	}

	public boolean isBanned(String serial) {
			return false;
	}

	public boolean isAllowed(String allowedSerial, String currentSerial) {
		if (allowedSerial.isEmpty())
			return true;
		else
			return allowedSerial.equalsIgnoreCase(currentSerial);
	}

}
