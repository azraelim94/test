package org.lightning.digital.game.network.login.serverpackets;

import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.network.login.LoginServerConnection;
import org.lightning.digital.game.network.login.LsServerPacket;

/**
 * 
 * @author KID
 *
 */
public class SM_LS_PONG extends LsServerPacket {
	private int pid;
	
	public SM_LS_PONG(int pid) {
		super(12);
		this.pid = pid;
	}

	@Override
	protected void writeImpl(LoginServerConnection con) {
		writeC(NetworkConfig.GAMESERVER_ID);
		writeD(pid);
	}
}
