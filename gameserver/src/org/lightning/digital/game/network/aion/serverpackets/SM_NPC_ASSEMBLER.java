/*
 * This file is part of aion-lightning <aion-lightning.org>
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
package org.lightning.digital.game.network.aion.serverpackets;

import org.lightning.digital.game.model.assemblednpc.AssembledNpc;
import org.lightning.digital.game.model.assemblednpc.AssembledNpcPart;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 *
 * @author xTz
 */
public class SM_NPC_ASSEMBLER extends AionServerPacket {

	private AssembledNpc assembledNpc;
	private int routeId;
	private long timeOnMap;

	public SM_NPC_ASSEMBLER(AssembledNpc assembledNpc) {
		this.assembledNpc = assembledNpc;
		this.routeId = assembledNpc.getRouteId();
		timeOnMap = assembledNpc.getTimeOnMap();
	}

	@Override
	protected void writeImpl(AionConnection con) {

		writeD(assembledNpc.getAssembledParts().size()); // size
		for (AssembledNpcPart npc : assembledNpc.getAssembledParts()) {
			writeD(routeId); // routeId
			writeD(npc.getObject()); // objectId
			writeD(npc.getNpcId()); // npc Id
			writeD(npc.getStaticId()); // static Id
			writeQ(timeOnMap); // time
		}
	}
}
