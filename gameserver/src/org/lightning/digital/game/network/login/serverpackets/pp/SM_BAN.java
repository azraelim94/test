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
public class SM_BAN extends LsServerPacket {

	private BanAction action;
	private int accountID;
	
	public SM_BAN(BanAction action, int accountID) {
		super(50);
		this.action = action;
		this.accountID = accountID;
	}

	@Override
	protected void writeImpl(LoginServerConnection con) {
		writeC(NetworkConfig.GAMESERVER_ID);
		writeC(action.getId());
		writeD(accountID);
	}
}