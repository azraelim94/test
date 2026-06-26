/**
 * This file is part of aion-emu <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.team2.league.events;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.common.events.ChangeLeaderEvent;
import org.lightning.digital.game.model.team2.league.League;
import org.lightning.digital.game.model.team2.league.LeagueMember;
import org.lightning.digital.game.network.aion.serverpackets.SM_ALLIANCE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.google.common.base.Predicate;

/**
 *
 * @author xTz
 */
public class LeagueChangeLeaderEvent extends ChangeLeaderEvent<PlayerAlliance> {

	private League league;

	public LeagueChangeLeaderEvent(PlayerAlliance team, Player eventPlayer) {
		super(team, eventPlayer);
		league = team.getLeague();
	}

	@Override
	protected void changeLeaderTo(final Player player) {
		Integer obj = eventPlayer.getPlayerAlliance2().getObjectId();
		final LeagueMember leagueMember = league.getMember(obj);
		final int position = leagueMember.getLeaguePosition();
		leagueMember.setLeaguePosition(0);
		league.changeLeader(leagueMember);
		league.getMember(team.getObjectId()).setLeaguePosition(position);
		league.apply(new Predicate<LeagueMember>() {
			@Override
			public boolean apply(final LeagueMember leagueMember) {
				leagueMember.getObject().applyOnMembers(new Predicate<Player>() {
					
					@Override
					public boolean apply(Player member) {
						PacketSendUtility.sendPacket(member, new SM_ALLIANCE_INFO(member.getPlayerAlliance2()));
						if (team.equals(leagueMember.getObject())) {
							PacketSendUtility.sendPacket(member, SM_SYSTEM_MESSAGE.STR_UNION_CHANGE_FORCE_NUMBER_ME(position));
						
						}
						PacketSendUtility.sendPacket(member, SM_SYSTEM_MESSAGE.STR_UNION_CHANGE_FORCE_NUMBER_HIM(player.getName(), leagueMember.getLeaguePosition()));
						if (team.getLeaderObject().equals(member)) {
							PacketSendUtility.sendPacket(member, SM_SYSTEM_MESSAGE.STR_UNION_CHANGE_LEADER(player.getName(), player.getName()));
						}
	
						return true;
					}

				});
				return true;
			}

		});
	}

	@Override
	public void handleEvent() {
		if (!eventPlayer.isInLeague() || !eventPlayer.getPlayerAlliance2().getLeaderObject().equals(eventPlayer)) {
			return;
		}
	
		changeLeaderTo(eventPlayer);
	}

}
