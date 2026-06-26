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
package org.lightning.digital.game.model.team2;

import java.util.Collection;

import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.common.legacy.LootGroupRules;
import org.lightning.digital.game.model.team2.common.legacy.LootRuleType;
import org.lightning.digital.game.model.team2.group.PlayerFilters;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.network.aion.serverpackets.SM_PET;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;

/**
 * @author ATracer
 */
public abstract class TemporaryPlayerTeam<TM extends TeamMember<Player>> extends GeneralTeam<Player, TM> {

	private LootGroupRules lootGroupRules = new LootGroupRules();
	private int mmr; //match making rating
	private boolean lookGroup;
	private boolean lookInviteGroup;
	
	public TemporaryPlayerTeam(Integer objId) {
		super(objId);
	}

	/**
	 * Level of the player with lowest exp
	 */
	public abstract int getMinExpPlayerLevel();

	/**
	 * Level of the player with highest exp
	 */
	public abstract int getMaxExpPlayerLevel();

	@Override
	public Race getRace() {
		return getLeader().getObject().getRace();
	}

	@Override
	public void sendPacket(AionServerPacket packet) {
		applyOnMembers(new TeamMessageSender(packet, Predicates.<Player> alwaysTrue()));
	}

	@Override
	public void sendPacket(AionServerPacket packet, Predicate<Player> predicate) {
		applyOnMembers(new TeamMessageSender(packet, predicate));
	}

	@Override
	public final int onlineMembers() {
		return getOnlineMembers().size();
	}

	@Override
	public final Collection<Player> getOnlineMembers() {
		return filterMembers(PlayerFilters.ONLINE);
	}

	protected final void initializeTeam(TM leader) {
		setLeader(leader);
	}
	
	public final LootGroupRules getLootGroupRules() {
		return lootGroupRules;
	}

	public void setLootGroupRules(LootGroupRules lootGroupRules) {
		this.lootGroupRules = lootGroupRules;
		if (lootGroupRules != null && lootGroupRules.getLootRule() == LootRuleType.FREEFORALL) {
			applyOnMembers(new TeamPacketGroupSender(PlayerFilters.HAS_LOOT_PET, 
				SM_SYSTEM_MESSAGE.STR_MSG_LOOTING_PET_MESSAGE03, new SM_PET(13, false)));
		}
	}
	
	public int getMmr() {
		return mmr;
	}

	public void setMmr(int mmr) {
		this.mmr = mmr;
	}

	public boolean isLookGroup() {
		return lookGroup;
	}

	public void setLookGroup(boolean lookGroup) {
		this.lookGroup = lookGroup;
	}

	public boolean isLookInviteGroup() {
		return lookInviteGroup;
	}

	public void setLookInviteGroup(boolean lookInviteGroup) {
		this.lookInviteGroup = lookInviteGroup;
	}

	public static final class TeamPacketGroupSender implements Predicate<Player> {

		private final AionServerPacket[] packets;
		private final Predicate<Player> predicate;

		public TeamPacketGroupSender(Predicate<Player> predicate, AionServerPacket... packets) {
			this.packets = packets;
			this.predicate = predicate;
		}

		@Override
		public boolean apply(Player player) {
			if (predicate.apply(player)) {
				for (AionServerPacket packet : packets)
					PacketSendUtility.sendPacket(player, packet);
			}
			return true;
		}
	}
	
	public static final class TeamMessageSender implements Predicate<Player> {

		private final AionServerPacket packet;
		private final Predicate<Player> predicate;

		public TeamMessageSender(AionServerPacket packet, Predicate<Player> predicate) {
			this.packet = packet;
			this.predicate = predicate;
		}

		@Override
		public boolean apply(Player player) {
			if (predicate.apply(player)) {
				PacketSendUtility.sendPacket(player, packet);
			}
			return true;
		}
	}

}
