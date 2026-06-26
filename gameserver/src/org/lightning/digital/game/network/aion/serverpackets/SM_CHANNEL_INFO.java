/*
 * This file is part of aion-unique <aionunique.com>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import org.lightning.digital.game.configs.main.WorldConfig;
import org.lightning.digital.game.model.templates.world.WorldMapTemplate;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.world.WorldPosition;

/**
 * @author ATracer
 */
public class SM_CHANNEL_INFO extends AionServerPacket {

	int instanceCount = 0;
	int currentChannel = 0;

	/**
	 * @param position
	 */
	public SM_CHANNEL_INFO(WorldPosition position) {
		if (!position.isSpawned()) {
			instanceCount = 1;
			currentChannel = 1;
			return;
		}
		WorldMapTemplate template = position.getWorldMapInstance().getTemplate();
		if (position.getWorldMapInstance().isBeginnerInstance()) {
			this.instanceCount = template.getBeginnerTwinCount();
			if (WorldConfig.WORLD_EMULATE_FASTTRACK)
				this.instanceCount += template.getTwinCount();
			this.currentChannel = position.getInstanceId() - 1;
		}
		else {
			this.instanceCount = template.getTwinCount();
			if (WorldConfig.WORLD_EMULATE_FASTTRACK)
				this.instanceCount += template.getBeginnerTwinCount();
			this.currentChannel = position.getInstanceId() - 1;
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected void writeImpl(AionConnection con) {
		writeD(currentChannel);
		writeD(instanceCount);
	}
}
