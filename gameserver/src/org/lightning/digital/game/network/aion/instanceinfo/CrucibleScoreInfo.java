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
package org.lightning.digital.game.network.aion.instanceinfo;

import java.nio.ByteBuffer;

import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.instancereward.InstanceReward;
import org.lightning.digital.game.model.instance.playerreward.CruciblePlayerReward;

import javolution.util.FastList;

/**
 *
 * @author xTz
 */
public class CrucibleScoreInfo extends InstanceScoreInfo {

    private final InstanceScoreType instanceScoreType;
    private final InstanceReward<CruciblePlayerReward> instanceReward;

    public CrucibleScoreInfo(InstanceReward<CruciblePlayerReward> instanceReward) {
        this.instanceScoreType = instanceReward.getInstanceScoreType();
        this.instanceReward = instanceReward;
    }

    public CrucibleScoreInfo(InstanceReward<CruciblePlayerReward> instanceReward, InstanceScoreType instanceScoreType) {
        this.instanceScoreType = instanceScoreType;
        this.instanceReward = instanceReward;
    }

    @Override
    public void writeMe(ByteBuffer buf) {
        int playerCount = 0;
        for (CruciblePlayerReward playerReward : (FastList<CruciblePlayerReward>) instanceReward.getInstanceRewards()) {
            writeD(buf, playerReward.getOwner()); // obj
            writeD(buf, playerReward.getPoints()); // points
            writeD(buf, instanceScoreType.isEndProgress() ? 3 : 1);
            writeD(buf, playerReward.getInsignia());
            playerCount++;
        }
        if (playerCount < 6) {
            writeB(buf, new byte[16 * (6 - playerCount)]); // spaces
        }
    }

}
