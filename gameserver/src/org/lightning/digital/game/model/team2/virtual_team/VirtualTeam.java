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
package org.lightning.digital.game.model.team2.virtual_team;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.services.custom.ColoredMessagesService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ViAl
 *
 */
public class VirtualTeam {
	
	private static final Logger log = LoggerFactory.getLogger("CUSTOM_EVENTS_LOG");

	private CustomEvent event;
	private Player leader;
	private List<Player> members;
	
	public VirtualTeam(CustomEvent event, Player leader) {
		this.event = event;
		this.leader = leader;
		this.members = new ArrayList<Player>();
		this.members.add(leader);
		notifyReadiness();
//		log.info("New virtual team created: "+this.toString());
	}
	
	public VirtualTeam(CustomEvent event, PlayerGroup group) {
		this.event = event;
		this.leader = group.getLeaderObject();
		this.members = new ArrayList<Player>(group.getMembers());
		notifyReadiness();
//		log.info("New virtual team created: "+this.toString());
	}
	
	public VirtualTeam(CustomEvent event, PlayerAlliance alliance) {
		this.event = event;
		this.leader = alliance.getLeaderObject();
		this.members = new ArrayList<Player>(alliance.getMembers());
		notifyReadiness();
//		log.info("New virtual team created: "+this.toString());
	}
	
	/**
	 * Выполняет слияние другой VirtualTeam с текущей.
	 * @param other
	 */
	public void merge(VirtualTeam other) {
//		log.info("Merging two virtual teams: "+this.toString()+" + "+other.toString());
		Player newLeader = other.size() > this.size() ? other.getLeader() : this.getLeader();
		this.members.addAll(other.getMembers());
		this.setLeader(newLeader);
		other.clearMembers();
		notifyReadiness();
	}
	
	private void notifyReadiness() {
		if(!PvpServerConfig.ANNOUNCE_TEAM_READINESS)
			return;
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		if(size() == playersPerTeam) {
			String message = ColoredMessagesService.getColoredText("Ваша команда укомплектована нужным числом союзников. Ожидаем сбора команды противников.", 0, 1, 0);
			for(Player player : members)
				PacketSendUtility.sendMessage(player, message);
		}
		else {
			int restPlayers = getRestPlayersCount();
			String message = ColoredMessagesService.getColoredText("В вашей будущей команде находится "+size()+" союзников. Осталось набрать игроков: "+restPlayers, 1, 1, 0);
			for(Player player : members)
				PacketSendUtility.sendMessage(player, message);
		}
	}
	
	public void onRegClose() {
		String message = ColoredMessagesService.getColoredText("Регистрация на ивент "+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+" закрыта.", 1, 0, 0);
		for(Player player : members) {
			PacketSendUtility.sendMessage(player, message);
		}
		clearMembers();
	}
	
	public CustomEvent getEvent() {
		return event;
	}
	
	public Player getLeader() {
		return leader;
	}
	
	public void setLeader(Player leader) {
		if(leader == null)
			throw new IllegalArgumentException("Attempt to set null leader for VirtualTeam!");
		log.info("Set leader "+leader.getName()+" for "+this);
		this.leader = leader;
	}
	
	public List<Player> getMembers() {
		return this.members;
	}

	public boolean hasMember(Player player) {
		return members.contains(player);
	}
	
	public void removeMembers(List<Player> toRemove) {
//		log.info("Removing "+toRemove.size()+" members from team "+this);
		this.members.removeAll(toRemove);
		if(toRemove.contains(getLeader()) && size() > 0)
			setLeader(getMembers().get(0));
		if(!PvpServerConfig.ANNOUNCE_TEAM_READINESS)
			return;
		String message = ColoredMessagesService.getColoredText("Из вашей будущей группы удалено игроков: "+toRemove.size()+"(вышли из игры). Осталось набрать: "+getRestPlayersCount(), 1, 0, 0);
		for(Player player : members) 
			PacketSendUtility.sendYellowMessage(player, message);
	}
	
	public void removeMember(Player member) {
//		log.info("Removing player "+member.getName()+" from team "+this);
		this.members.remove(member);
		if(member == getLeader() && size() > 0)
			setLeader(getMembers().get(0));

		if(!PvpServerConfig.ANNOUNCE_TEAM_READINESS)
			return;
		String message = ColoredMessagesService.getColoredText("Из вашей будущей группы удалён один игрок(зарегистрировался на другой ивент). Осталось набрать: "+getRestPlayersCount(), 1, 0, 0);
		for(Player player : members) 
			PacketSendUtility.sendYellowMessage(player, message);
	}
	
	public void clearMembers() {
		this.members.clear();
	}
	
	public boolean isSoloPlayer() {
		return size() <= 1;
	}
	
	public boolean isGroup() {
		return size() <= 6;
	}
	
	public boolean isAlliance() {
		return size() <= 24;
	}
	
	public PlayerGroup toGroup() {
		try {
//			log.info("Converting "+this.toString()+" to PlayerGroup");
			for(Player member : members) {
				PlayerGroupService.removePlayer(member);
				PlayerAllianceService.removePlayer(member);
			}
			PlayerGroup group = null;
			for(Player member : members) {
				if(member.getObjectId() == leader.getObjectId())
					continue;
				if(group == null && member.getObjectId() != leader.getObjectId()) {
					group = PlayerGroupService.createGroup(leader, member, TeamType.GROUP, 0);
					continue;
				}
				PlayerGroupService.addPlayer(group, member);
			}
//			group.setMmr(calcMmr(members));
			clearMembers();
			return group;
		}
		catch(Exception e) {
			log.error("Error while converting "+this.toString()+" to PlayerGroup.", e);
			return null;
		}
	}
	
	public PlayerAlliance toAlliance() {
		try {
//			log.info("Converting "+this.toString()+" to PlayerAlliance");
			for(Player member : members) {
				PlayerGroupService.removePlayer(member);
				PlayerAllianceService.removePlayer(member);
			}
			PlayerAlliance alliance = null;
			for(Player member : members) {
				if(member.getObjectId() == leader.getObjectId())
					continue;
				if(alliance == null && member.getObjectId() != leader.getObjectId()) {
					alliance = PlayerAllianceService.createAlliance(getLeader(), member, TeamType.ALLIANCE);
					continue;
				}
				PlayerAllianceService.addPlayer(alliance, member);
			}
//			alliance.setMmr(calcMmr(members));
			clearMembers();
			return alliance;
		}
		catch(Exception e) {
			log.error("Error while converting "+this.toString()+" to PlayerAlliance.", e);
			return null;
		}
	}
	
	public Race race() {
		return leader.getRace();
	}

	public int size() {
		return members.size();
	}
	
	private int getRestPlayersCount() {
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		int restPlayers = playersPerTeam - size();
		return restPlayers;
	}
	
	
	
//	private int calcMmr(Collection<Player> players) {
//		int mmrTotal = 0;
//		for(Player p : players)
//			mmrTotal += p.getLadderRank().getPoints();
//		return (int) mmrTotal / players.size();
//	}
	
//	@Override
//	public String toString() {
//		return String.format("VirtualTeam(leader: %s(%s), size: %d, event: %s)", getLeader().getName(), getLeader().getRace(), size(), event.getDescriptions().getDescription(Language.RUSSIAN).getName());
//	}
}
