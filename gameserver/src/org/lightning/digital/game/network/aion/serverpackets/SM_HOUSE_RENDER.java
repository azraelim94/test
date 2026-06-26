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
package org.lightning.digital.game.network.aion.serverpackets;

import org.lightning.digital.game.model.gameobjects.HouseDecoration;
import org.lightning.digital.game.model.gameobjects.SummonedHouseNpc;
import org.lightning.digital.game.model.house.House;
import org.lightning.digital.game.model.house.HousePermissions;
import org.lightning.digital.game.model.house.HouseStatus;
import org.lightning.digital.game.model.team.legion.LegionEmblem;
import org.lightning.digital.game.model.team.legion.LegionMember;
import org.lightning.digital.game.model.templates.housing.BuildingType;
import org.lightning.digital.game.model.templates.housing.PartType;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.services.LegionService;

import com.aionemu.commons.utils.StringUtils;

/**
 * @author Rolandas
 */
public class SM_HOUSE_RENDER extends AionServerPacket {

	private House house;

	public SM_HOUSE_RENDER(House house) {
		this.house = house;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeD(0);
		writeD(house.getAddress().getId());

		boolean isInactive = house.getStatus() == HouseStatus.INACTIVE; 
		int playerObjectId = isInactive ? 0 : house.getOwnerId();
		writeD(playerObjectId);
		writeD(BuildingType.PERSONAL_FIELD.getId());
		writeC(1); // unk

		writeD(house.getBuilding().getId());
		// TODO: 0x4 is wrong in the enum
		writeC(isInactive ? 4 : house.getHouseOwnerInfoFlags()); // unk 2 or 3 without owner, 5 or 3 with owner

		writeC(isInactive ? HousePermissions.DOOR_CLOSED.getPacketValue() : house.getDoorState().getPacketValue());

		int dataSize = 52;
		if (!isInactive && house.getButler() != null) {
			SummonedHouseNpc butler = (SummonedHouseNpc) house.getButler();
			if (!StringUtils.isNullOrEmpty(butler.getMasterName())) {
				dataSize -= (butler.getMasterName().length() + 1) * 2;
				writeS(butler.getMasterName()); // owner name
			}
		}

		// These bytes come from uncleaned byte buffer of pervious house owners info
		// we fix NC shit here
		for (int i = 0; i < dataSize; i++)
			writeC(0);

		LegionMember member = LegionService.getInstance().getLegionMember(playerObjectId);
		writeD(member == null ? 0 : member.getLegion().getLegionId());

		// show/hide owner name; even for inactive house NC still puts that value
		writeC(house.getNoticeState().getPacketValue());

		byte[] signNotice = house.getSignNotice();
		for (int i = 0; i < signNotice.length; i++)
			writeC(signNotice[i]);
		for (int i = signNotice.length; i < House.NOTICE_LENGTH; i++)
			writeC(0);

		writePartData(house, PartType.ROOF, 0, true);
		writePartData(house, PartType.OUTWALL, 0, true);
		writePartData(house, PartType.FRAME, 0, true);
		writePartData(house, PartType.DOOR, 0, true);
		writePartData(house, PartType.GARDEN, 0, true);
		writePartData(house, PartType.FENCE, 0, true);

		for (int room = 0; room < 6; room++) {
			writePartData(house, PartType.INWALL_ANY, room, room > 0);
		}

		for (int room = 0; room < 6; room++) {
			writePartData(house, PartType.INFLOOR_ANY, room, room > 0);
		}

		writePartData(house, PartType.ADDON, 0, true);
		writeD(0);
		writeD(0);
		writeC(0);

		// Emblem and color
		if (member == null || member.getLegion().getLegionEmblem() == null) {
			writeC(0);
			writeC(0);
			writeD(0);
		}
		else {
			LegionEmblem emblem = member.getLegion().getLegionEmblem();
			writeC(emblem.getEmblemId());
			writeC(emblem.getEmblemType().getValue());
			writeC(emblem.isDefaultEmblem() ? 0x0 : 0xFF); // Alpha Channel
			writeC(emblem.getColor_r());
			writeC(emblem.getColor_g());
			writeC(emblem.getColor_b());
		}

	}

	private void writePartData(House house, PartType partType, int room, boolean skipPersonal) {
		boolean isPersonal = house.getBuilding().getType() == BuildingType.PERSONAL_INS;
		HouseDecoration deco = house.getRenderPart(partType, room);
		if (skipPersonal && isPersonal)
			writeD(0);
		else
			writeD(deco != null ? deco.getTemplate().getId() : 0);
	}

}
