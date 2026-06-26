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

import org.lightning.digital.game.model.money.RequestType;


/**
 * @author ViAl
 *
 */
public interface MoneyRequest {
	/**
	 * 
	 * @return owner of this request
	 */
	public int getPlayerId();
	
	public int getAccountId();
	
	public int getRequestId();
	
	public RequestType getReqType();
	
	public int getAmount();
	/**
	 * Called before sending request to LoginServer
	 */
	public boolean checkPreconditions();
	/**
	 * Called after SM_MONEY_RESPONSE packet from LoginServer received.
	 */
	public void refreshMoneyLeft(int moneyLeft);
	/**
	 * Request returns positive result, all required conditions fine.
	 */
	public void onSuccess();
	
	/**
	 * Request returns negative result, some of required conditions fails.
	 */
	public void onFail();
	/**
	 * Request returns negative result, error happened while processing.
	 */
	public void onError();

}