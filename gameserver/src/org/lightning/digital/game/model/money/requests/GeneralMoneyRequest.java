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
package org.lightning.digital.game.model.money.requests;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.money.MoneyController;
import org.lightning.digital.game.model.money.RequestType;
import org.lightning.digital.game.world.World;


/**
 * @author ViAl
 *
 */
public class GeneralMoneyRequest implements MoneyRequest {

	protected int playerId;
	protected int reqId;
	protected RequestType reqType;
	protected int amount;
	
	/**
	 * @param player
	 * @param reqType
	 * @param amount
	 */
	public GeneralMoneyRequest(int playerId, RequestType reqType, int amount) {
		this.playerId = playerId;
		this.reqId = MoneyController.getNextId();
		this.reqType = reqType;
		this.amount = amount;
	}
	
	public int getPlayerId() {
		return playerId;
	}
	
	@Override
	public int getRequestId() {
		return reqId;
	}
	
	public RequestType getReqType() {
		return reqType;
	}
	
	public int getAmount() {
		return amount;
	}
	
	@Override
	public boolean checkPreconditions() {
		return true;
	}
	
	public Player getPlayer() {
		return World.getInstance().findPlayer(playerId);
	}
	
	@Override
	public void refreshMoneyLeft(int moneyLeft) {
		Player player = getPlayer();
		if(player != null) {
//			player.getPlayerAccount().setToll(moneyLeft);
		}
	}
	

	@Override
	public void onSuccess() {}

	@Override
	public void onFail() {}

	@Override
	public void onError() {}

	@Override
	public int getAccountId() {
		Player player = getPlayer();
		if(player != null)
			return player.getPlayerAccount().getId();
		else
			return MySQLDataBaseLoader.get(PlayerDAO.class).getAccountId(playerId);
	}

}
