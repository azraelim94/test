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

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamEvent;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.common.events.AlwaysTrueTeamEvent;
import org.lightning.digital.game.model.team2.league.League;
import org.lightning.digital.game.model.team2.league.LeagueMember;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.google.common.base.Predicate;

/**
 *
 * @author Source
 */
public class LeagueKinahDistributionEvent extends AlwaysTrueTeamEvent implements Predicate<LeagueMember>, TeamEvent {

	private final long amount;
	private final Player eventPlayer;
	private long rewardPerPlayer;
	private long membersOnline;

	public LeagueKinahDistributionEvent(Player player, long amount) {
		eventPlayer = player;
		this.amount = amount;
	}

	@Override
	public void handleEvent() {
		if (eventPlayer.getInventory().getKinah() < amount) {
			PacketSendUtility.sendPacket(eventPlayer, SM_SYSTEM_MESSAGE.STR_NOT_ENOUGH_MONEY);
			return;
		}

		League league = eventPlayer.getPlayerAlliance2().getLeague();
		for (LeagueMember member : league.getSortedMembers()) {
			PlayerAlliance alliance = member.getObject();
			membersOnline += alliance.onlineMembers();
		}
		if (membersOnline <= amount) {
			rewardPerPlayer = amount / membersOnline;
			if (eventPlayer.getInventory().tryDecreaseKinah(amount)) {
				league.apply(this);
			}
		}
	}

	@Override
	public boolean apply(LeagueMember member) {
		PlayerAlliance alliance = member.getObject();
		alliance.applyOnMembers(new Predicate<Player>() {

			@Override
			public boolean apply(Player member) {
				if (member.isOnline()) {
					member.getInventory().increaseKinah(rewardPerPlayer);
					if (member.equals(eventPlayer)) {
						PacketSendUtility.sendPacket(member,
													 new SM_SYSTEM_MESSAGE(1390247, amount, membersOnline, rewardPerPlayer));
					}
					else {
						PacketSendUtility.sendPacket(member,
													 new SM_SYSTEM_MESSAGE(1390248, eventPlayer.getName(), amount, membersOnline, rewardPerPlayer));
					}
				}
				return true;
			}

		});
		return true;
	}

}