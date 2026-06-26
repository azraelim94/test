/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.tasks;

import org.lightning.digital.game.configs.main.GroupConfig;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceMember;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.alliance.events.PlayerAllianceLeavedEvent;
import org.lightning.digital.game.model.team2.common.events.PlayerLeavedEvent.LeaveReson;
import org.lightning.digital.game.services.VortexService;
import org.lightning.digital.game.utils.TimeUtil;

import com.google.common.base.Predicate;

/**
 * @author WeRn
 *
 */
public class OfflinePlayerAllianceCheckerTask implements Runnable, Predicate<PlayerAllianceMember> {

	private PlayerAlliance currentAlliance;

	@Override
	public void run() {
		for (PlayerAlliance alliance : PlayerAllianceService.getAlliances().values()) {
			currentAlliance = alliance;
			alliance.apply(this);
		}
		currentAlliance = null;
	}

	@Override
	public boolean apply(PlayerAllianceMember member) {
		int kickDelay = currentAlliance.getTeamType().isAutoTeam() ? 60 : GroupConfig.ALLIANCE_REMOVE_TIME;
		if (!member.isOnline() && TimeUtil.isExpired(member.getLastOnlineTime() + kickDelay * 1000)) {
			if (currentAlliance.getTeamType().isOffence()) {
				VortexService.getInstance().removeInvaderPlayer(member.getObject());
			}
			currentAlliance.onEvent(new PlayerAllianceLeavedEvent(currentAlliance, member.getObject(),
																  LeaveReson.LEAVE_TIMEOUT));
		}
		return true;
	}
}
