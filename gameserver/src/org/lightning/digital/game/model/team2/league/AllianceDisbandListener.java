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
package org.lightning.digital.game.model.team2.league;

import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.alliance.callback.PlayerAllianceDisbandCallback;
import org.lightning.digital.game.model.team2.league.events.LeagueLeftEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Rolandas
 */
public class AllianceDisbandListener extends PlayerAllianceDisbandCallback {

	private static final Logger log = LoggerFactory.getLogger(AllianceDisbandListener.class);

	@Override
	public void onBeforeAllianceDisband(PlayerAlliance alliance, boolean onBeforeOnly) {
		try {
			if (onBeforeOnly) {
				for (League league : LeagueService.getLeagues()) {
					if (league.hasMember(alliance.getTeamId())) {
						league.onEvent(new LeagueLeftEvent(league, alliance));
					}
				}
			}
		}
		catch (Throwable t) {
			log.error("Error during alliance disband listen", t);
		}
	}

	@Override
	public void onAfterAllianceDisband(PlayerAlliance alliance, boolean onBeforeOnly) {
		try {
			if (!onBeforeOnly) {
				for (League league : LeagueService.getLeagues()) {
					if (league.hasMember(alliance.getTeamId())) {
						league.onEvent(new LeagueLeftEvent(league, alliance));
					}
				}
			}
		}
		catch (Throwable t) {
			log.error("Error during alliance disband listen", t);
		}
	}

}