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
package org.lightning.digital.game.model.money;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.money.requests.DecreaseMoneyRequest;
import org.lightning.digital.game.model.money.requests.IncreaseMoneyRequest;
import org.lightning.digital.game.model.money.requests.MoneyRequest;
import org.lightning.digital.game.network.login.LoginServer;
import org.lightning.digital.game.network.login.serverpackets.SM_MONEY_REQUEST;


/**
 * @author ViAl
 *
 */
public class MoneyController {
	private static AtomicInteger nextReqId = new AtomicInteger(0);
	private static Map<Integer, MoneyRequest> requests = new ConcurrentHashMap<Integer, MoneyRequest>();
	
	public static void sendRequest(MoneyRequest request) {
		if(!request.checkPreconditions())
			return;
		boolean packetSent = LoginServer.getInstance().sendPacket(new SM_MONEY_REQUEST(request));
		if(!packetSent) {
			request.onError();
			return;
		}
		requests.put(request.getRequestId(), request);
	}
	
	public static void processRequest(int requestId, int result, int moneyLeft) {
		RequestResult res = RequestResult.getById(result);
		MoneyRequest request = requests.remove(requestId);
		request.refreshMoneyLeft(moneyLeft);
		switch(res) {
			case ERROR:
				request.onError();
				break;
			case SUCCESS:
				request.onSuccess();
				break;
			case FAIL:
				request.onFail();
				break;
		}
	}
	
	/**
	 * Simple adds money on players account without any additional actions, result not guaranteed.
	 * @param player
	 * @param amount
	 */
	public static void increaseMoney(Player player, int amount) {
		MoneyRequest request = new IncreaseMoneyRequest(player.getObjectId(), amount);
		sendRequest(request);
	}
	
	/**
	 * Simple removes money from players account without any additional actions, result not guaranteed.
	 * @param player
	 * @param amount
	 */
	public static void decreaseMoney(Player player, int amount) {
		MoneyRequest request = new DecreaseMoneyRequest(player.getObjectId(), amount);
		sendRequest(request);
	}
	
	public static int getNextId() {
		return nextReqId.incrementAndGet();
	}

}
