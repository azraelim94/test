/*
 * This file is part of aion-lightning <aion-lightning.org>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.login.serverpackets;

import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.model.money.requests.MoneyRequest;
import org.lightning.digital.game.network.login.LoginServerConnection;
import org.lightning.digital.game.network.login.LsServerPacket;

/**
 * @author ViAl
 */
public class SM_MONEY_REQUEST extends LsServerPacket {

	private MoneyRequest request;

	public SM_MONEY_REQUEST(MoneyRequest request) {
		super(21);
		this.request = request;
	}

	@Override
	protected void writeImpl(LoginServerConnection con) {
		writeD(request.getAccountId());
		writeC(NetworkConfig.GAMESERVER_ID);
		writeD(request.getRequestId());
		writeC(request.getReqType().ordinal());
		writeD(request.getAmount());
	}
}
