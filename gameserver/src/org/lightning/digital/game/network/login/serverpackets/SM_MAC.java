package org.lightning.digital.game.network.login.serverpackets;

import org.lightning.digital.game.network.login.LoginServerConnection;
import org.lightning.digital.game.network.login.LsServerPacket;

/**
 * 
 * @author nrg
 *
 */
public class SM_MAC extends LsServerPacket {

	private int accountId;
	private String address;
	
	public SM_MAC(int accountId, String address)
	{
		super(13);
		this.accountId = accountId;
		this.address = address;
	}

	@Override
	protected void writeImpl(LoginServerConnection con) {
		writeD(accountId);
		writeS(address);
	}
}