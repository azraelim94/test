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
public class SM_MAC_BAN extends LsServerPacket {

	private BanAction action;
	private String mac;
	
	public SM_MAC_BAN(BanAction action, String mac) {
		super(52);
		this.action = action;
		this.mac = mac;
	}

	@Override
	protected void writeImpl(LoginServerConnection con) {
		writeC(NetworkConfig.GAMESERVER_ID);
		writeC(action.getId());
		writeS(mac);
	}
}