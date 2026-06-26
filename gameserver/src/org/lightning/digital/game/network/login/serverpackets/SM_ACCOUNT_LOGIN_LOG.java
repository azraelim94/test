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
package org.lightning.digital.game.network.login.serverpackets;

import org.lightning.digital.game.network.login.LoginServerConnection;
import org.lightning.digital.game.network.login.LsServerPacket;


/**
 * @author ViAl
 *
 */
public class SM_ACCOUNT_LOGIN_LOG extends LsServerPacket {

	private int accountId;
	private int gameserverId;
	private long time;
	private String ip;
	private String mac;
	private String hddSerial;
	/**
	 * @param opcode
	 * @param accountId
	 * @param gameserverId
	 * @param time
	 * @param ip
	 * @param mac
	 * @param hddSerial
	 */
	public SM_ACCOUNT_LOGIN_LOG(int accountId, int gameserverId, long time, String ip, String mac, String hddSerial) {
		super(17);
		this.accountId = accountId;
		this.gameserverId = gameserverId;
		this.time = time;
		this.ip = ip;
		this.mac = mac;
		this.hddSerial = hddSerial;
	}
	
	@Override
	protected void writeImpl(LoginServerConnection con) {
		writeD(accountId);
		writeD(gameserverId);
		writeQ(time);
		writeS(ip);
		writeS(mac);
		writeS(hddSerial);
	}
	

}
