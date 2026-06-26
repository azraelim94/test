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
import org.lightning.digital.game.network.login.serverpackets.pp.SM_IP_BAN;

/**
 * @author WeRn
 *
 */
public class IpBanService {

	public static IpBanService getInstance() {
		return SingletonHolder.instance;
	}

	private static final class SingletonHolder {
		protected static final IpBanService instance = new IpBanService();
	}

	public void addBan(String ip) {
		LoginServer.getInstance().sendPacket(new SM_IP_BAN(BanAction.BAN, ip));
	}

	public void removeBan(String ip) {
		LoginServer.getInstance().sendPacket(new SM_IP_BAN(BanAction.UNBAN, ip));
	}

	public void loadBan(String ip) {
	}

	public boolean isBanned(String ip) {
		return false;
	}

	public boolean isAllowed(String allowedSerial, String currentSerial) {
		if (allowedSerial.isEmpty())
			return true;
		else
			return allowedSerial.equalsIgnoreCase(currentSerial);
	}

}
