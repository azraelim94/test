package org.lightning.digital.game.network.login.serverpackets.pp;

import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.network.login.LoginServerConnection;
import org.lightning.digital.game.network.login.LsServerPacket;
import org.lightning.digital.game.services.ban.BanAction;

/**
 * 
 * @author WeRn
 *
 */
public class SM_IP_BAN extends LsServerPacket {

	private BanAction action;
	private String ip;
	
	public SM_IP_BAN(BanAction action, String ip) {
		super(53);
		this.action = action;
		this.ip = ip;
	}

	@Override
	protected void writeImpl(LoginServerConnection con) {
		writeC(NetworkConfig.GAMESERVER_ID);
		writeC(action.getId());
		writeS(ip);
	}
}