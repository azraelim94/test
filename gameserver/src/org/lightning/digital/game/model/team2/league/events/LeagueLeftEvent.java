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

import com.google.common.base.Predicate;
import org.apache.commons.lang3.StringUtils;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.common.events.AlwaysTrueTeamEvent;
import org.lightning.digital.game.model.team2.league.League;
import org.lightning.digital.game.model.team2.league.LeagueMember;
import org.lightning.digital.game.model.team2.league.LeagueService;
import org.lightning.digital.game.network.aion.serverpackets.SM_ALLIANCE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SHOW_BRAND;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author ATracer
 */
public class LeagueLeftEvent extends AlwaysTrueTeamEvent implements Predicate<LeagueMember> {

	private final League league;
	private final PlayerAlliance alliance;
	private final LeaveReson reason;

	public static enum LeaveReson {

		LEAVE,
		EXPEL,
		DISBAND;

	}

	public LeagueLeftEvent(League league, PlayerAlliance alliance) {
		this(league, alliance, LeaveReson.LEAVE);
	}

	public LeagueLeftEvent(League league, PlayerAlliance alliance, LeaveReson reason) {
		this.league = league;
		this.alliance = alliance;
		this.reason = reason;
	}

	@Override
	public void handleEvent() {
		league.removeMember(alliance.getTeamId());
		Player newLeader = league.reorganize();
		league.apply(this);

		if (newLeader != null) {
			league.sendPacket(SM_SYSTEM_MESSAGE.STR_UNION_CHANGE_LEADER_TIMEOUT(newLeader.getName(), StringUtils.EMPTY, StringUtils.EMPTY));
		}

		switch (reason) {
			case LEAVE:
				alliance.sendPacket(new SM_ALLIANCE_INFO(alliance, SM_ALLIANCE_INFO.LEAGUE_LEFT_ME, alliance.getLeaderObject().getName()));
				alliance.sendPacket(new SM_SHOW_BRAND(0, 0, alliance.isInLeague()));
				checkDisband();
				break;
			case EXPEL:
				// TODO getCaptainName in team2
				alliance.sendPacket(new SM_ALLIANCE_INFO(alliance, SM_ALLIANCE_INFO.LEAGUE_EXPELLED, league.getLeaderObject().getLeader().getName()));
				alliance.sendPacket(new SM_SHOW_BRAND(0, 0, alliance.isInLeague()));
				checkDisband();
				break;
			case DISBAND:
				alliance.sendPacket(new SM_ALLIANCE_INFO(alliance, SM_ALLIANCE_INFO.LEAGUE_DISPERSED, StringUtils.EMPTY));
				alliance.sendPacket(new SM_SHOW_BRAND(0, 0, alliance.isInLeague()));
				break;
		}
	}

	private void checkDisband() {
		if (league.onlineMembers() <= 1) {
			LeagueService.disband(league);
		}
	}

	@Override
	public boolean apply(LeagueMember member) {
		final PlayerAlliance leagueAlliance = member.getObject();
		leagueAlliance.applyOnMembers(new Predicate<Player>() {

			@Override
			public boolean apply(Player member) {
				switch (reason) {
					case LEAVE:
						PacketSendUtility.sendPacket(member, new SM_ALLIANCE_INFO(leagueAlliance, SM_ALLIANCE_INFO.LEAGUE_LEFT_HIM, alliance.getLeader().getName()));
						PacketSendUtility.sendPacket(member, new SM_SHOW_BRAND(0, 0, leagueAlliance.isInLeague()));
						break;
					case EXPEL:
						//TODO may be EXPEL message only to leader
						PacketSendUtility.sendPacket(member, new SM_ALLIANCE_INFO(leagueAlliance, SM_ALLIANCE_INFO.LEAGUE_EXPEL, alliance.getLeader().getName()));
						PacketSendUtility.sendPacket(member, new SM_SHOW_BRAND(0, 0, leagueAlliance.isInLeague()));
						break;
				}
				return true;
			}

		});

		return true;
	}

}