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

import org.lightning.digital.game.model.instance.instancereward.DarkPoetaReward;

/**
 *
 * @author xTz
 */
public class DarkPoetaScoreInfo extends InstanceScoreInfo {

    private final DarkPoetaReward dpr;

    public DarkPoetaScoreInfo(DarkPoetaReward dpr) {
        this.dpr = dpr;
    }

    @Override
    public void writeMe(ByteBuffer buf) {
        writeD(buf, dpr.getPoints());
        writeD(buf, dpr.getNpcKills());
        writeD(buf, dpr.getGatherCollections()); // gathers
        writeD(buf, dpr.getRank()); // 7 for none, 8 for F, 5 for D, 4 C, 3 B, 2 A, 1 S
    }

}
