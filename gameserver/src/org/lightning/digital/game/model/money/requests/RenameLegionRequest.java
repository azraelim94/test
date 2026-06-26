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
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author ViAl
 *
 */
public class RenameLegionRequest extends DecreaseMoneyRequest {
	private Player player;
	private String newName;
	/**
	 * @param player
	 * @param reqId
	 * @param amount
	 * @param newName
	 */
	public RenameLegionRequest(Player player, int amount, String newName) {
		super(player.getObjectId(), amount);
		this.player = player;
		this.newName = newName;
	}
	
	@Override
	public void onSuccess() {
		super.onSuccess();
		LegionService.getInstance().setLegionName(player.getLegion(), newName, true);
	}
	
	@Override
	public void onFail() {
		PacketSendUtility.sendMessage(player, "You need to have "+getAmount()+" tolls to rename legion.");
	}
}
