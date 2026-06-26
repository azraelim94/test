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

import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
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
public class RankedVirtualTeam implements Comparable<RankedVirtualTeam>{
	
	private static final Logger log = LoggerFactory.getLogger("CUSTOM_EVENTS_LOG");

	private Player leader;
	private List<Player> members;
//	private LadderRankEnum ladderRank;
	private int ladderPoints;
	private int premadeSize;
	private long creationTime;
	
	public RankedVirtualTeam(Player leader) {
		this.leader = leader;
		this.members = new ArrayList<Player>();
		this.members.add(leader);
		this.creationTime = System.currentTimeMillis();
		calculateLadderRank();
		calculatePremadeSize();
		log.info("New ranked virtual team created: "+this.toString());
	}
	
	public RankedVirtualTeam(PlayerGroup group) {
		this.leader = group.getLeaderObject();
		this.members = new ArrayList<Player>(group.getMembers());
		this.creationTime = System.currentTimeMillis();
		calculateLadderRank();
		calculatePremadeSize();
		log.info("New ranked virtual team created: "+this.toString());
	}
	
	public RankedVirtualTeam(PlayerAlliance alliance) {
		this.leader = alliance.getLeaderObject();
		this.members = new ArrayList<Player>(alliance.getMembers());
		this.creationTime = System.currentTimeMillis();
		calculateLadderRank();
		calculatePremadeSize();
		log.info("New ranked virtual team created: "+this.toString());
	}
	
	public RankedVirtualTeam(Player leader, List<Player> players) {
		this.leader = leader;
		this.members = players;
		this.creationTime = System.currentTimeMillis();
		calculateLadderRank();
		log.info("New ranked virtual team created: "+this.toString());
	}
	
	/**
	 * Выполняет слияние другой VirtualTeam с текущей.
	 * @param other
	 */
	public void merge(RankedVirtualTeam other) {
		log.info("Merging two virtual teams: "+this.toString()+" + "+other.toString());
		Player newLeader = other.size() > this.size() ? other.getLeader() : this.getLeader();
		this.members.addAll(other.getMembers());
		this.setLeader(newLeader);
		other.clearMembers();
	}
	
	/**
	 * Создаёт новую VirtualTeam на основе имеющихся.
	 * Оригинальные команды остаются в том же состоянии что были раньше
	 * @param other
	 */
	public RankedVirtualTeam virtualMerge(RankedVirtualTeam other) {
		log.info("Virtual merging two virtual teams: "+this.toString()+" + "+other.toString());
		Player newLeader = other.size() > this.size() ? other.getLeader() : this.getLeader();
		ArrayList<Player> newTeamMembers = new ArrayList<Player>();
		newTeamMembers.addAll(getMembers());
		newTeamMembers.addAll(other.getMembers());
		RankedVirtualTeam result = new RankedVirtualTeam(newLeader, newTeamMembers);
		return result;
	}

	
	private void calculateLadderRank() {
//		LadderRankEnum rank = LadderRankEnum.BRONZE;
//		this.ladderPoints = 0;
//		for(Player member : members) {
//			this.ladderPoints += member.getLadderRank().getPoints();
//			if(member.getLadderRank().getRank().getId() > rank.getId())
//				rank = member.getLadderRank().getRank();
//		}
//		this.ladderRank = rank;
	}
	
	private void calculatePremadeSize() {
		this.premadeSize = members.size();
	}
	
	public void onRegClose() {
		String message = ColoredMessagesService.getColoredText("Регистрация на BattleGround закрыта", 1, 0, 0);
		for(Player player : members) {
			PacketSendUtility.sendMessage(player, message);
		}
		clearMembers();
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
	
	public boolean hasClass(PlayerClass pclass) {
		for(Player member : members)
			if(member.getPlayerClass() == pclass)
				return true;
		return false;
	}
	
	public boolean hasSupport() {
		if(hasClass(PlayerClass.CHANTER) || hasClass(PlayerClass.CLERIC))
			return true;
		return false;
	}
	
	public void removeMembers(List<Player> toRemove) {
//		log.info("Removing "+toRemove.size()+" members from team "+this);
		this.members.removeAll(toRemove);
		if(toRemove.contains(getLeader()) && size() > 0)
			setLeader(getMembers().get(0));
		calculateLadderRank();
	}
	
	public void removeMember(Player member) {
//		log.info("Removing player "+member.getName()+" from team "+this);
		this.members.remove(member);
		if(member == getLeader() && size() > 0)
			setLeader(getMembers().get(0));
		calculateLadderRank();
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
	
	public Player toPlayer() {
		try {
//			log.info("Converting "+this.toString()+" to Player");
			for(Player member : members) {
				PlayerGroupService.removePlayer(member);
				PlayerAllianceService.removePlayer(member);
			}
			Player result = members.get(0);
			return result;
		}
		catch(Exception e) {
			log.error("Error while converting "+this.toString()+" to Player.", e);
			return null;
		}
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

//	public LadderRankEnum ladderRank() {
//		return ladderRank;
//	}
	
	public int ladderPoints() {
		return ladderPoints;
	}
	
	public int premadeSize() {
		return premadeSize;
	}
	
	public long creationTime() {
		return creationTime;
	}

//	@Override
//	public String toString() {
//		return String.format("RankedVirtualTeam(leader: %s(%s), size: %d, rank: %s)", getLeader().getName(), getLeader().getRace(), size(), ladderRank());
//	}

	@Override
	public int compareTo(RankedVirtualTeam o) {
		return ladderPoints() - o.ladderPoints();
	}
}
