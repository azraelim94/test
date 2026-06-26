/*
 * This file is part of aion-unique <aion-unique.smfnew.com>.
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
package org.lightning.digital.game.network.aion.serverpackets;


import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author Lyahim
 */
public class SM_SHOW_NPC_ON_MAP extends AionServerPacket {

	private Player player;
	private int npcid, worldid;
	private float x, y, z;

	public SM_SHOW_NPC_ON_MAP(Player player, int npcid, int worldid, float x, float y, float z) {
		this.player = player;
		this.npcid = npcid;
		this.worldid = worldid;
		this.x = x;
		this.y = y;
		this.z = z;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeD(this.npcid);
		writeD(this.worldid);
		//default value: mapid + channelId(0)
		int instanceId = this.worldid;
		if (this.player.getPosition().getMapId() == this.worldid) {
			if (this.player.isInInstance()) {
				//instanceId
				instanceId = this.player.getInstanceId();
			}else {
				//mapid + channelId (instanceId-1)
				instanceId = this.worldid + this.player.getInstanceId() - 1;	
			}
		}
		writeD(instanceId);
			
		writeF(this.x);
		writeF(this.y);
		writeF(this.z);
	}
}
