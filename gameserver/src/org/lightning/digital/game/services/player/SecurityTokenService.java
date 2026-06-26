/*
 *	This file is part of aion-lightning <aion-lightning.com>.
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
package org.lightning.digital.game.services.player;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.serverpackets.SM_SECURITY_TOKEN_REQUEST_STATUS;
import org.lightning.digital.game.network.login.LoginServer;
import org.lightning.digital.game.network.login.serverpackets.SM_CHANGE_SESSION_ID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Artur
 *
 */
public class SecurityTokenService {
	
	private final Logger log = LoggerFactory.getLogger(SecurityTokenService.class);
	
	public void generateToken(Account account, AionConnection conn) {
		String token = MD5(account.getName() + System.currentTimeMillis());
		account.setSecurityToken(token);
		sendToken(conn, account.getSecurityToken());
		LoginServer.getInstance().sendPacket(new SM_CHANGE_SESSION_ID(account.getId(), account.getSecurityToken().substring(0, 16)));
	}
	
	public void sendToken(AionConnection conn, String token) {
		conn.sendPacket(new SM_SECURITY_TOKEN_REQUEST_STATUS(token));
	}
	
	private String MD5(String md5) {
		   try {
		        MessageDigest md = MessageDigest.getInstance("MD5");
		        byte[] array = md.digest(md5.getBytes());
		        StringBuffer sb = new StringBuffer();
		        for (int i = 0; i < array.length; ++i) {
		          sb.append(Integer.toHexString((array[i] & 0xFF) | 0x100).substring(1,3));
		       }
		       return sb.toString();
		    } catch (NoSuchAlgorithmException e) {
		    	log.warn("[SecurityToken] Error to generate token for player!");
		    }
		    return null;
	}
	
	public static final SecurityTokenService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final SecurityTokenService instance = new SecurityTokenService();
	}
}
