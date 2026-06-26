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
public class IncreaseMoneyRequest extends GeneralMoneyRequest {

	public IncreaseMoneyRequest(int playerId, int amount) {
		super(playerId, RequestType.MONEY_INCREMENT, amount);
	}

	@Override
	public void onSuccess() {
		Player player = getPlayer();
		if(player != null) {
			PacketSendUtility.sendMessage(player, "You've received +"+amount+" money.");
		}
		
	}

	@Override
	public void onFail() {
		Player player = getPlayer();
		if(player != null) {
			PacketSendUtility.sendMessage(player, "Operation fail. Can't add +"+amount+" money.");
		}
		
	}
	
	@Override
	public void onError() {
		Player player = getPlayer();
		if(player != null) {
			PacketSendUtility.sendMessage(player, "Error while processing request. Can't add +"+amount+" money.");
		}
	}
	
}
