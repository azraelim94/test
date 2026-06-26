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

import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.instancereward.InstanceReward;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.network.aion.instanceinfo.InstanceScoreInfo;

/**
 * @author Dns, ginho1, nrg, xTz
 */
public class SM_INSTANCE_SCORE extends AionServerPacket {

	private int mapId;
	private int instanceTime;
	private InstanceScoreType instanceScoreType;
    private InstanceScoreInfo isi;

    public SM_INSTANCE_SCORE(InstanceScoreInfo isi, InstanceReward<?> instanceReward) {
        this(isi, instanceReward, 0);
    }
 
    public SM_INSTANCE_SCORE(InstanceScoreInfo isi, InstanceReward<?> instanceReward, InstanceScoreType instanceScoreType) {
        this(isi, instanceReward, 0);
        this.instanceScoreType = instanceScoreType;
    }

    public SM_INSTANCE_SCORE(InstanceScoreInfo isi, InstanceReward<?> instanceReward, int instanceTime) {
        instanceScoreType = instanceReward.getInstanceScoreType();
        this.mapId = instanceReward.getMapId();
		this.instanceTime = instanceTime;
        this.isi = isi;
    }

	@Override
	protected void writeImpl(AionConnection con) {
		writeD(mapId);
		writeD(instanceTime);
		writeD(instanceScoreType.getId());
        if (isi != null) {
            isi.writeMe(buf);
        }
	}
}