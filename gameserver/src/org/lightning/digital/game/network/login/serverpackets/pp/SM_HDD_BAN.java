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
public class SM_HDD_BAN extends LsServerPacket {

	private BanAction action;
	private String serial;
	
	public SM_HDD_BAN(BanAction action, String serial) {
		super(51);
		this.action = action;
		this.serial = serial;
	}

	@Override
	protected void writeImpl(LoginServerConnection con) {
		writeC(NetworkConfig.GAMESERVER_ID);
		writeC(action.getId());
		writeS(serial);
	}
}