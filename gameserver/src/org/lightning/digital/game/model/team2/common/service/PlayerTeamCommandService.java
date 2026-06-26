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
package org.lightning.digital.game.model.team2.common.service;

import org.lightning.digital.game.engines.events.restrictions.RestrictionEventManager;
import org.lightning.digital.game.engines.events.restrictions.models.EventRestrictionType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamMember;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.alliance.events.AssignViceCaptainEvent.AssignType;
import org.lightning.digital.game.model.team2.common.events.TeamCommand;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.model.team2.league.LeagueMember;
import org.lightning.digital.game.model.team2.league.LeagueService;
import org.lightning.digital.game.services.WorldActionService;

import com.google.common.base.Preconditions;

/**
 * @author ATracer
 */
public class PlayerTeamCommandService {

	public static final void executeCommand(Player player, TeamCommand command, int playerObjId) {
		Player teamSubjective = getTeamSubjective(player, playerObjId);
		// if playerObjId is not 0 - subjective should not be active player
		Preconditions.checkArgument(playerObjId == 0 || command == TeamCommand.LEAGUE_SET_LEADER || teamSubjective.getObjectId().equals(playerObjId) || command == TeamCommand.LEAGUE_EXPEL,
			"Wrong command detected " + command);
		execute(player, command, teamSubjective);
	}

	private static final void execute(Player player, TeamCommand eventCode, Player teamSubjective) {
		switch (eventCode) {
			case GROUP_BAN_MEMBER:
				if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.LEAVE_GROUP))
					return;
				WorldActionService.getInstance().onLeaveTeam(teamSubjective);
				PlayerGroupService.banPlayer(teamSubjective, player);
				break;
			case GROUP_SET_LEADER:
				PlayerGroupService.changeLeader(teamSubjective);
				break;
			case GROUP_REMOVE_MEMBER:
				if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.LEAVE_GROUP))
					return;
				WorldActionService.getInstance().onLeaveTeam(teamSubjective);
				PlayerGroupService.removePlayer(teamSubjective);
				break;
			case GROUP_START_MENTORING:
				PlayerGroupService.startMentoring(player);
				break;
			case GROUP_END_MENTORING:
				PlayerGroupService.stopMentoring(player);
				break;
			case ALLIANCE_LEAVE:
				if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.LEAVE_ALLIANCE))
					return;
				WorldActionService.getInstance().onLeaveTeam(teamSubjective);
				PlayerAllianceService.removePlayer(player);
				break;
			case ALLIANCE_BAN_MEMBER:
				if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.LEAVE_ALLIANCE))
					return;
				WorldActionService.getInstance().onLeaveTeam(teamSubjective);
				PlayerAllianceService.banPlayer(teamSubjective, player);
				break;
			case ALLIANCE_SET_CAPTAIN:
				PlayerAllianceService.changeLeader(teamSubjective);
				break;
			case ALLIANCE_CHECKREADY_CANCEL:
			case ALLIANCE_CHECKREADY_START:
			case ALLIANCE_CHECKREADY_AUTOCANCEL:
			case ALLIANCE_CHECKREADY_NOTREADY:
			case ALLIANCE_CHECKREADY_READY:
				PlayerAllianceService.checkReady(player, eventCode);
				break;
			case ALLIANCE_SET_VICECAPTAIN:
				PlayerAllianceService.changeViceCaptain(teamSubjective, AssignType.PROMOTE);
				break;
			case ALLIANCE_UNSET_VICECAPTAIN:
				PlayerAllianceService.changeViceCaptain(teamSubjective, AssignType.DEMOTE);
				break;
			case LEAGUE_LEAVE:
				if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.LEAVE_LEAGUE))
					return;
				WorldActionService.getInstance().onLeaveTeam(teamSubjective);
				LeagueService.removeAlliance(player.getPlayerAlliance2());
				break;
			case LEAGUE_EXPEL:
				LeagueService.expelAlliance(teamSubjective, player);
				break;
			case LEAGUE_SET_LEADER:
				LeagueService.setLeader(player, teamSubjective);
				break;
		}
	}

	private static final Player getTeamSubjective(Player player, int playerObjId) {
		if (playerObjId == 0) {
			return player;
		}
		if (player.isInTeam()) {
			TeamMember<Player> member = player.getCurrentTeam().getMember(playerObjId);
			if (member != null) {
				return member.getObject();
			}
			if (player.isInLeague()) {
				LeagueMember subjective = player.getPlayerAlliance2().getLeague().getMember(playerObjId);
				if (subjective != null) {
					return subjective.getObject().getLeaderObject();
				}
			}
		}
		return player;
	}
}
