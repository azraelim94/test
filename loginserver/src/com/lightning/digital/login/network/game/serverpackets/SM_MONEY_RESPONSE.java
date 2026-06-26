package com.lightning.digital.login.network.game.serverpackets;

import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.GsServerPacket;

/**
 * @author WeRn
 */
public class SM_MONEY_RESPONSE extends GsServerPacket {

	private int requestId;
	private int result;
	private int moneyLeft;

	public SM_MONEY_RESPONSE(int requestId, int result, int moneyLeft) {
		this.requestId = requestId;
		this.result = result;
		this.moneyLeft = moneyLeft;
	}

	@Override
	protected void writeImpl(GsConnection con) {
		writeC(14);
		writeD(requestId);
		writeC(result);
		writeD(moneyLeft);
	}
}
