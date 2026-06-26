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
package com.lightning.digital.login.network.game.clientpackets;

import com.lightning.digital.login.controller.AccountBalanceController;
import com.lightning.digital.login.network.game.GsClientPacket;

/**
 * @author ViAl
 */
public class CM_MONEY_REQUEST extends GsClientPacket {

	private int accountId;
	private byte serverId;
	private int requestId;
	private int requestType;
	private int amount;

	@Override
	protected void readImpl() {
		this.accountId = readD();
		this.serverId = (byte) readC();
		this.requestId = readD();
		this.requestType = readC();
		this.amount = readD();
	}

	@Override
	protected void runImpl() {
		AccountBalanceController.processRequest(accountId, serverId, requestId, requestType, amount);
	}
}
