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
package org.lightning.digital.game.services.findgroup;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

import com.aionemu.commons.objects.filter.ObjectFilter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.autogroup.AutoGroupType;
import org.lightning.digital.game.model.gameobjects.AionObject;
import org.lightning.digital.game.model.gameobjects.FindGroup;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.network.aion.serverpackets.SM_AUTO_GROUP;
import org.lightning.digital.game.network.aion.serverpackets.SM_FIND_GROUP;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * Find Group Service
 * 
 * @author cura, MrPoke
 */
public class FindGroupService {

	private ConcurrentMap<Integer, FindGroup> elyosRecruitFindGroups = new ConcurrentHashMap<Integer, FindGroup>();
	private ConcurrentMap<Integer, FindGroup> elyosApplyFindGroups = new ConcurrentHashMap<Integer, FindGroup>();
	private ConcurrentMap<Integer, FindGroup> asmodianRecruitFindGroups = new ConcurrentHashMap<Integer, FindGroup>();
	private ConcurrentMap<Integer, FindGroup> asmodianApplyFindGroups = new ConcurrentHashMap<Integer, FindGroup>();

	private FindGroupService() {
		PlayerGroupService.getAddPlayerToGroupCallbacks().add(new AddPlayerToGroupListener());
		PlayerGroupService.getGroupDisbandCallbacks().add(new PlayerGroupDisbandListener());
		PlayerGroupService.getGroupCreateCallbacks().add(new PlayerGroupCreateListener());
		PlayerAllianceService.getAddPlayerToAllianceCallbacks().add(new AddPlayerToAllianceListener());
		PlayerAllianceService.getAllianceDisbandCallbacks().add(new AllianceDisbandListener());
		PlayerAllianceService.getAllianceCreateCallbacks().add(new AllianceCreateListener());
	}

	public void addFindGroupList(Player player, int action, String message, int groupType) {
		AionObject object = null;
		if (player.isInTeam()) {
			object = player.getCurrentTeam();
		}
		else {
			object = player;
		}

		FindGroup findGroup = new FindGroup(object, message, groupType);
		int objectId = object.getObjectId();
		switch (player.getRace()) {
			case ELYOS:
				switch (action) {
					case 0x02:
						elyosRecruitFindGroups.put(objectId, findGroup);
						PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400392));
						break;
					case 0x06:
						elyosApplyFindGroups.put(objectId, findGroup);
						PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400393));
						break;
				}
				break;
			case ASMODIANS:
				switch (action) {
					case 0x02:
						asmodianRecruitFindGroups.put(objectId, findGroup);
						PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400392));
						break;
					case 0x06:
						asmodianApplyFindGroups.put(objectId, findGroup);
						PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400393));
						break;
				}
				break;
		}

		Collection<FindGroup> findGroupList = new ArrayList<FindGroup>();
		findGroupList.add(findGroup);

		PacketSendUtility.sendPacket(player, new SM_FIND_GROUP(action, ((int) (System.currentTimeMillis() / 1000)), findGroupList));
	}

	public void updateFindGroupList(Player player, String message, int objectId) {
		FindGroup findGroup = null;

		switch (player.getRace()) {
			case ELYOS:
				findGroup = elyosRecruitFindGroups.get(objectId);
				findGroup.setMessage(message);
				break;
			case ASMODIANS:
				findGroup = asmodianRecruitFindGroups.get(objectId);
				findGroup.setMessage(message);
				break;
		}
	}

	public Collection<FindGroup> getFindGroups(Race race, int action) {
		switch (race) {
			case ELYOS:
				switch (action) {
					case 0x00:
						return elyosRecruitFindGroups.values();
					case 0x04:
						return elyosApplyFindGroups.values();
					case 0xA:
						return Collections.emptyList();
				}
				break;
			case ASMODIANS:
				switch (action) {
					case 0x00:
						return asmodianRecruitFindGroups.values();
					case 0x04:
						return asmodianApplyFindGroups.values();
					case 0xA:
						return Collections.emptyList();
				}
				break;
		}
		return null;
	}

	public void registerInstanceGroup(Player player, int action, int instanceId, String message, int minMembers, int groupType) {
		AutoGroupType agt = AutoGroupType.getAGTByMaskId(instanceId);
		if (agt != null) {
			PacketSendUtility.sendPacket(player, new SM_AUTO_GROUP(agt, 1, 0, player.getName()));
		}
	}

	public void sendFindGroups(Player player, int action) {
		PacketSendUtility.sendPacket(player,
			new SM_FIND_GROUP(action, (int) (System.currentTimeMillis() / 1000), getFindGroups(player.getRace(), action)));
	}

	public FindGroup removeFindGroup(final Race race, int action, int playerObjId) {
		FindGroup findGroup = null;
		switch (race) {
			case ELYOS:
				switch (action) {
					case 0x00:
						findGroup = elyosRecruitFindGroups.remove(playerObjId);
						break;
					case 0x04:
						findGroup = elyosApplyFindGroups.remove(playerObjId);
						break;
				}
				break;
			case ASMODIANS:
				switch (action) {
					case 0x00:
						findGroup = asmodianRecruitFindGroups.remove(playerObjId);
						break;
					case 0x04:
						findGroup = asmodianApplyFindGroups.remove(playerObjId);
						break;
				}
				break;
		}
		if (findGroup != null) {
			byte serverId = (byte) NetworkConfig.GAMESERVER_ID;
			byte unk1 = 0;
			byte unk2 = 0;
			byte unk3 = 0;
			if (findGroup.getObject() instanceof Player) {
				unk1 = 0;
				unk2 = 0;
				unk3 = 16;
			}
			PacketSendUtility.broadcastFilteredPacket(new SM_FIND_GROUP(action + 1, playerObjId, serverId, unk1, unk2, unk3), new ObjectFilter<Player>() {

				@Override
				public boolean acceptObject(Player object) {
					if (race != object.getRace() && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE)
						return false;
					return true;
				}
			});
		}
		return findGroup;
	}

	public void clean() {
		cleanMap(elyosRecruitFindGroups, Race.ELYOS, 0x00);
		cleanMap(elyosApplyFindGroups, Race.ELYOS, 0x04);
		cleanMap(asmodianRecruitFindGroups, Race.ASMODIANS, 0x00);
		cleanMap(asmodianApplyFindGroups, Race.ASMODIANS, 0x04);
	}

	private void cleanMap(ConcurrentMap<Integer, FindGroup> map, Race race, int action) {
		for (FindGroup group : map.values()) {
			if (group.getLastUpdate() + 60 * 60 < System.currentTimeMillis() / 1000)
				removeFindGroup(race, action, group.getObjectId());
		}
	}

	public static final FindGroupService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {

		protected static final FindGroupService instance = new FindGroupService();
	}

}
