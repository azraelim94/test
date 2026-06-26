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
package org.lightning.digital.game.network.aion.serverpackets;

import java.sql.Timestamp;

import org.joda.time.DateTime;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerHouseOwnerFlags;
import org.lightning.digital.game.model.house.House;
import org.lightning.digital.game.model.house.HouseStatus;
import org.lightning.digital.game.model.house.MaintenanceTask;
import org.lightning.digital.game.model.town.Town;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.services.HousingBidService;
import org.lightning.digital.game.services.TownService;

/**
 * @author Rolandas
 */
public class SM_HOUSE_OWNER_INFO extends AionServerPacket {

	private Player player;
	private House activeHouse;
	private House inactiveHouse;

	public SM_HOUSE_OWNER_INFO(Player player) {
		this.player = player;
		for (House house : player.getHouses()) {
			if (house.getStatus() == HouseStatus.INACTIVE)
				inactiveHouse = house;
			else if (house.getStatus() != HouseStatus.NOSALE)
				activeHouse = house;
		}
		// Should not happen, just a validation
		if (activeHouse == null)
			inactiveHouse = null;
		if (inactiveHouse != null && activeHouse.getSellStarted() == null) {
			inactiveHouse = null;
		}
	}

	@Override
	protected void writeImpl(AionConnection con) {
		if (activeHouse == null) {
			writeD(0);
			writeD(player.isBuildingInState(PlayerHouseOwnerFlags.BUY_STUDIO_ALLOWED) ? 355000 : 0); // studio building id
		}
		else {
			writeD(activeHouse.getAddress().getId());
			writeD(activeHouse.getBuilding().getId());
		}
		writeC(player.getBuildingOwnerStates());
		int townLevel = 1;
		if (activeHouse != null && activeHouse.getAddress().getTownId() != 0) {
			Town town = TownService.getInstance().getTownById(activeHouse.getAddress().getTownId());
			townLevel = town.getLevel();
		}
		writeC(townLevel);
		// Maintenance bill weeks left ?, if 0 maintenance date is in red
		if (activeHouse == null || !activeHouse.isFeePaid()) {
			writeC(0);
		}
		else {
			Timestamp nextPay = activeHouse.getNextPay();
			float diff;
			if (nextPay == null) {
				// See MaintenanceTask.updateMaintainedHouses()
				// all just obtained houses have fee paid true and time is null;
				// means they should pay next week
				diff = MaintenanceTask.getInstance().getPeriod();
			}
			else {
				long paytime = activeHouse.getNextPay().getTime();
				diff = paytime - ((long) MaintenanceTask.getInstance().getRunTime() * 1000);
			}
			if (diff < 0) {
				writeC(0);
			}
			else {
				int weeks = (int) (Math.round(diff / MaintenanceTask.getInstance().getPeriod()));
				if (DateTime.now().getDayOfWeek() != 7) // Hack for auction Day, client counts sunday to new week
					weeks++;
				writeC(weeks);
			}
		}
		writeH(0); // unk
		writeC(0); // unk

		if (inactiveHouse == null) {
			writeD(0);
			writeD(0);
			writeD(0);
		}
		else {
			long timePassed = (HousingBidService.getInstance().getAuctionStartTime() - activeHouse.getSellStarted().getTime()) / 1000;
			int timeLeft = (int)(2 * 7 * 24 * 3600 - timePassed);
			if (timeLeft < 0)
				timeLeft = 0;
			writeD(inactiveHouse.getAddress().getId());
			writeD(inactiveHouse.getBuilding().getId());
			writeD(timeLeft);
		}
	}
}
