/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.team2.league.events;

import org.lightning.digital.game.model.team2.TeamEvent;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.league.League;
import org.lightning.digital.game.model.team2.league.LeagueMember;
import org.lightning.digital.game.network.aion.serverpackets.SM_ALLIANCE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SHOW_BRAND;

import com.google.common.base.Predicate;

/**
 * @author ATracer
 */
public class LeagueCreateEvent implements Predicate<LeagueMember>, TeamEvent {

	private final League league;

	public LeagueCreateEvent(League league) {
		this.league = league;
	}

	@Override
	public boolean checkCondition() {
		return true;
	}

	@Override
	public void handleEvent() {
		league.apply(this);
	}

	@Override
	public boolean apply(LeagueMember member) {
		PlayerAlliance alliance = member.getObject();
		alliance.sendPacket(new SM_ALLIANCE_INFO(alliance, SM_ALLIANCE_INFO.LEAGUE_ALLIANCE_ENTERED, alliance.getLeader().getName()));
		alliance.sendPacket(new SM_SHOW_BRAND(0, 0, true));
		return true;
	}

}