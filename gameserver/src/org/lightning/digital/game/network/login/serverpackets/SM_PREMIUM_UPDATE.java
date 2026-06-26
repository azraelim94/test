package org.lightning.digital.game.network.login.serverpackets;

import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.network.login.LoginServerConnection;
import org.lightning.digital.game.network.login.LsServerPacket;

/**
 * 
 * @author WeRn
 *
 */
public class SM_PREMIUM_UPDATE extends LsServerPacket {
	
	private int accountId;
	private int currentPlayerId;
	
	public SM_PREMIUM_UPDATE(int accountId, int currentPlayerId) {
		super(43);
		this.accountId = accountId;
		this.currentPlayerId = currentPlayerId;
	}

	@Override
	protected void writeImpl(LoginServerConnection con) {
		writeC(NetworkConfig.GAMESERVER_ID);
		writeD(accountId);
		writeD(currentPlayerId);
	}
}
