package com.lightning.digital.login.network.game.serverpackets;

import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.GsServerPacket;

/**
 * @author KID
 */
public class SM_PING extends GsServerPacket {
	
	@Override
	protected void writeImpl(GsConnection con) {
		writeC(11);
	}
}
