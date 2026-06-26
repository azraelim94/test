/*
 * This file is part of aion-lightning <aion-lightning.org>.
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
import org.lightning.digital.game.model.team2.league.League;
import org.lightning.digital.game.model.team2.league.LeagueMember;
import org.lightning.digital.game.network.aion.serverpackets.SM_SHOW_BRAND;

import com.google.common.base.Predicate;

/**
 *
 * @author Tibald
 */
public class LeagueShowBrandEvent implements Predicate<LeagueMember>, TeamEvent {

	private final League league;
	private final int targetObjId;
	private final int brandId;

	public LeagueShowBrandEvent(League league, int targetObjId, int brandId) {
		this.league = league;
		this.targetObjId = targetObjId;
		this.brandId = brandId;
	}

	@Override
	public void handleEvent() {
		league.apply(this);
	}

	@Override
	public boolean apply(LeagueMember alliance) {
		alliance.getObject().sendPacket(new SM_SHOW_BRAND(brandId, targetObjId, true));
		return true;
	}

	@Override
	public boolean checkCondition() {
		return true;
	}

}