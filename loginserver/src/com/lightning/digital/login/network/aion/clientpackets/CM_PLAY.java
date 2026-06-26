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
package com.lightning.digital.login.network.aion.clientpackets;

import java.nio.ByteBuffer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.GameServerTable;
import com.lightning.digital.login.configs.NetworkConfig;
import com.lightning.digital.login.model.GameServerInfo;
import com.lightning.digital.login.network.aion.AionAuthResponse;
import com.lightning.digital.login.network.aion.AionClientPacket;
import com.lightning.digital.login.network.aion.LoginConnection;
import com.lightning.digital.login.network.aion.SessionKey;
import com.lightning.digital.login.network.aion.serverpackets.SM_LOGIN_FAIL;
import com.lightning.digital.login.network.aion.serverpackets.SM_PLAY_FAIL;
import com.lightning.digital.login.network.aion.serverpackets.SM_PLAY_OK;
import com.lightning.digital.login.services.AccountBanService;
import com.lightning.digital.login.services.HddBanService;
import com.lightning.digital.login.services.IpBanService;
import com.lightning.digital.login.services.MacBanService;

/**
 * @author WeRn
 */
public class CM_PLAY extends AionClientPacket {
	
	private static final Logger log = LoggerFactory.getLogger(CM_PLAY.class);

	private int accountId;
	private int loginOk;
	private byte servId;
	
	public CM_PLAY(ByteBuffer buf, LoginConnection client) {
		super(buf, client, 0x02);
	}

	@Override
	protected void readImpl() {
		accountId = readD();
		loginOk = readD();
		servId = (byte) readC();
	}

	@Override
	protected void runImpl() {
		LoginConnection con = getConnection();
		SessionKey key = con.getSessionKey();
		GameServerInfo gsi = GameServerTable.getGameServerInfo(servId);
		
		if (key.checkLogin(accountId, loginOk)) {
			
			
			if (gsi == null || !gsi.isOnline()) {
				con.sendPacket(new SM_PLAY_FAIL(AionAuthResponse.SERVER_DOWN));
			} 
			else if (con.getAccount().isControllBan()) {
				log.info("[CM_PLAY]:  Account: " + con.getAccount().getId() + " is banned for Controll. Account kick.");
				con.sendPacket(new SM_PLAY_FAIL(AionAuthResponse.BAN_IP));
			}
			else if (AccountBanService.getInstance().getMap().containsKey(con.getAccount().getId())) {
				log.info("[CM_PLAY]:  Account: " + con.getAccount().getId() + " is banned for Account. Account kick.");
				con.sendPacket(new SM_PLAY_FAIL(AionAuthResponse.BAN_IP));
			}
			else if (IpBanService.getInstance().getMap().containsKey(con.getIP())) {
				log.info("[CM_PLAY]:  Account: " + con.getAccount().getId() + " is banned for IP. Account kick.");
				con.sendPacket(new SM_PLAY_FAIL(AionAuthResponse.BAN_IP));
			}
			else if (HddBanService.getInstance().getMap().containsKey(con.getAccount().getLastHdd())) {
				log.info("[CM_PLAY]:  Account: " + con.getAccount().getId() + " is banned for HDD. Account kick.");
				con.sendPacket(new SM_PLAY_FAIL(AionAuthResponse.BAN_IP));
			}
			else if (MacBanService.getInstance().getMap().containsKey(con.getAccount().getLastMac())) {
				log.info("[CM_PLAY]:  Account: " + con.getAccount().getId() + " is banned for MAC. Account kick.");
				con.sendPacket(new SM_PLAY_FAIL(AionAuthResponse.BAN_IP));
			}
			else if (con.getAccount().getAccessLevel() < gsi.getAccessLevel()) {
				con.sendPacket(new SM_PLAY_FAIL(AionAuthResponse.GM_ONLY));
			}	
			else if (gsi.isFull()) {
				con.sendPacket(new SM_PLAY_FAIL(AionAuthResponse.SERVER_FULL));
			}
			else if (NetworkConfig.SECURITY_IP_ENABLE && con.getAccount().getAccessLevel() >= 3 && !con.getAccount().getSecurityIp().equals(con.getIP())) {
				con.sendPacket(new SM_PLAY_FAIL(AionAuthResponse.SYSTEM_ERROR2));
			}
			else {
				con.setJoinedGs();
				sendPacket(new SM_PLAY_OK(key, gsi.getId()));
			}
		}
		else {
			con.close(new SM_LOGIN_FAIL(AionAuthResponse.SYSTEM_ERROR), false);
		}
	}
}
