/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.configs.main.AntiHackConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.TradeService;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author MrPoke
 * @rework Ritsu
 *
 */
public class CM_BUY_TRADE_IN_TRADE extends AionClientPacket{

	private int sellerObjId;
	@SuppressWarnings("unused")
	private int mask;
	private int itemId;
	private int count;
	private int tradeInListCount;
	private int tradeInItemObjectId1;
	private int tradeInItemObjectId2;
	private int tradeInItemObjectId3;

	/**
	 * @param opcode
	 */
	public CM_BUY_TRADE_IN_TRADE(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		sellerObjId = readD();
		mask = readC(); // NEW - TODO: find out what this is!
		itemId = readD();
		count = readD();
		tradeInListCount = readH();
		switch (tradeInListCount)
		{
			case 1: // stigma trade
				tradeInItemObjectId1 = readD();
				break;
			case 2: //medal-insignia trade
				tradeInItemObjectId1 = readD();
				tradeInItemObjectId2 = readD();
				break;
			case 3: // ???
				tradeInItemObjectId1 = readD();
				tradeInItemObjectId2 = readD();
				tradeInItemObjectId3 = readD();
				break;
		}
	}

	@Override
	protected void runImpl() {
		Player player = this.getConnection().getActivePlayer();
		if (count < 1)
			return;

		if(player.getPlayerAccount().isHacked() && !AntiHackConfig.HDD_SERIAL_HACKED_ACCOUNTS_ALLOW_TRADE) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_L2AUTH_S_KICKED_DOUBLE_LOGIN);
			PacketSendUtility.sendMessage(player, "Account hacking attempt detected. You can't use this function. Please, contact your server support.");
			return;
		}

		TradeService.performBuyFromTradeInTrade(player, sellerObjId, itemId, count, tradeInListCount, tradeInItemObjectId1, tradeInItemObjectId2, tradeInItemObjectId3);
	}

}
