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

import org.lightning.digital.game.model.instance.instancereward.NormalReward;

/**
 *
 * @author xTz
 */
public class NormalScoreInfo extends InstanceScoreInfo {
    private final NormalReward nr;

    public NormalScoreInfo(NormalReward nr) {
        this.nr = nr;
    }
    
    @Override
    public void writeMe(ByteBuffer buf) {
        writeD(buf, nr.getPoints());
        writeD(buf, nr.getBasicAp());
        writeD(buf, 0);
        writeD(buf, nr.getRank());
        writeD(buf, nr.getFinalAp());
        writeD(buf, nr.getRewardItem1());
        writeD(buf, nr.getRewardItem1Count());
        writeD(buf, nr.getRewardItem2());
        writeD(buf, nr.getRewardItem2Count());
        writeD(buf, nr.getRewardItem3());
        writeD(buf, nr.getRewardItem3Count());
        writeD(buf, nr.getRewardItem4());
        writeD(buf, nr.getRewardItem4Count());
    }
    
}
