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
package com.lightning.digital.login.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.GameServerTable;
import com.lightning.digital.login.database.DatabaseLoader;
import com.lightning.digital.login.database.dao.AccountBalanceDAO;
import com.lightning.digital.login.database.dao.AccountDAO;
import com.lightning.digital.login.model.Account;
import com.lightning.digital.login.model.GameServerInfo;
import com.lightning.digital.login.model.RequestResult;
import com.lightning.digital.login.model.RequestType;
import com.lightning.digital.login.network.game.serverpackets.SM_MONEY_RESPONSE;


/**
 * @author WeRn
 *
 */
public class AccountBalanceController {
	
	private static final Logger log = LoggerFactory.getLogger("PREMIUM_CTRL");
	private static final AccountBalanceDAO dao = DatabaseLoader.get(AccountBalanceDAO.class);
	
	public static void processRequest(int accountId, int serverId, int requestId, int reqType, int amount) {
		Account account = DatabaseLoader.get(AccountDAO.class).getAccount(accountId);
		RequestType requestType = RequestType.getById(reqType);
		GameServerInfo server = GameServerTable.getGameServerInfo((byte) serverId);
		if(server == null || server.getConnection() == null) {
			log.error("Account "+accountId+", requested "+requestId+", from gs #"+serverId+", but server is down.");
			return;
		}
		
		if(account == null) {
			log.info("Trying to process request for non existing account! Account ID: "+accountId+", request ID: "+requestId+", requestType: "+requestType+", amount: "+amount);
			server.getConnection().sendPacket(new SM_MONEY_RESPONSE(requestId, RequestResult.ERROR.ordinal(), 0));
			return;
		}
		
		switch(requestType) {
			case MONEY_INCREMENT:
				if (dao.increaseBalance(accountId, amount))
					server.getConnection().sendPacket(new SM_MONEY_RESPONSE(requestId, RequestResult.SUCCESS.ordinal(), dao.getBalance(accountId)));
				else
					server.getConnection().sendPacket(new SM_MONEY_RESPONSE(requestId, RequestResult.ERROR.ordinal(), dao.getBalance(accountId)));
				break;
			case MONEY_DECREMENT:
				if(dao.getBalance(accountId) < amount) {
					server.getConnection().sendPacket(new SM_MONEY_RESPONSE(requestId, RequestResult.FAIL.ordinal(), dao.getBalance(accountId)));
					return;
				}
				else {
					if(dao.decreaseBalance(accountId, amount))
						server.getConnection().sendPacket(new SM_MONEY_RESPONSE(requestId, RequestResult.SUCCESS.ordinal(), dao.getBalance(accountId)));
					else
						server.getConnection().sendPacket(new SM_MONEY_RESPONSE(requestId, RequestResult.ERROR.ordinal(), dao.getBalance(accountId)));
				}
				break;
		}
	}
}
