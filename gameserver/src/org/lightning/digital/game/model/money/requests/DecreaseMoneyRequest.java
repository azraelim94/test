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

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.money.RequestType;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author ViAl
 *
 */
public class DecreaseMoneyRequest extends GeneralMoneyRequest {

	public DecreaseMoneyRequest(int playerId, int amount) {
		super(playerId, RequestType.MONEY_DECREMENT, amount);
	}
	
	@Override
	public boolean checkPreconditions() {
		Player player = super.getPlayer();
		if(player != null) {
//			if(player.getPlayerAccount().getToll() < amount) {
//				PacketSendUtility.sendMessage(player, "Not enough money. Needed: "+amount);
//				return false;
//			}
		}
		return true;
	}

	@Override
	public void onSuccess() {
		Player player = super.getPlayer();
		if(player != null) {
			PacketSendUtility.sendMessage(player, "You've spent -"+amount+" money.");
		}
	}

	@Override
	public void onFail() {
		Player player = super.getPlayer();
		if(player != null) {
			PacketSendUtility.sendMessage(player, "Operation fail. Not enough money. Required: "+amount);
		}
	}
	
	@Override
	public void onError() {
		Player player = super.getPlayer();
		if(player != null) {
			PacketSendUtility.sendMessage(player, "Error while processing request. Can't decrease -"+amount+" money.");
		}
	}
	
}
