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

import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.instancereward.IronWallFrontReward;
import org.lightning.digital.game.model.instance.playerreward.IronWallFrontPlayerReward;

/**
 *
 * @author xTz
 */
public class IronWallFrontScoreInfo extends InstanceScoreInfo {

    private final IronWallFrontReward ironWallFrontReward;
    private final int type;
    private final Integer object;
    private final InstanceScoreType instanceScoreType;

    public IronWallFrontScoreInfo(IronWallFrontReward ironWallFrontReward, int type, Integer object) {
        this.ironWallFrontReward = ironWallFrontReward;
        this.type = type;
        this.object = object;
        this.instanceScoreType = ironWallFrontReward.getInstanceScoreType();
    }

    @Override
    public void writeMe(ByteBuffer buf) {
        writeC(buf, type);
				
        IronWallFrontPlayerReward ironWallFrontPlayerReward = null;
        switch (type) {
            case 3:
                ironWallFrontPlayerReward = ironWallFrontReward.getPlayerReward(object);
                writeD(buf, 0);
                writeD(buf, 0);
                writeD(buf, ironWallFrontPlayerReward.getOwner()); // objectId
                writeD(buf, ironWallFrontPlayerReward.getRace().equals(Race.ELYOS) ? 0 : 1); // elyos 0 asmodians 1 
                break;
            case 5: // reward
                ironWallFrontPlayerReward = ironWallFrontReward.getPlayerReward(object);
                writeD(buf, 100); // partitipation
                writeD(buf, ironWallFrontPlayerReward.getBaseReward());
                writeD(buf, ironWallFrontPlayerReward.getBonusReward());
                writeD(buf, ironWallFrontPlayerReward.getGloryPoints());
                writeD(buf, 0);
                if (ironWallFrontPlayerReward.getFragmentedCeramium()> 0) { // item one
                    writeD(buf,186000243);
                    writeD(buf,ironWallFrontPlayerReward.getFragmentedCeramium());
                }
                else {
                    writeD(buf ,0);
                    writeD(buf, 0);
                }
                writeD(buf, 0);

                if (ironWallFrontPlayerReward.getIronWarFrontBox()> 0) { // item two
                    writeD(buf,188052729);
                    writeD(buf,ironWallFrontPlayerReward.getIronWarFrontBox());
                }
                else {
                    writeD(buf, 0);
                    writeD(buf, 0);
                }
                writeD(buf, 0);
                writeD(buf, 0);
                writeD(buf, 0);
                writeD(buf, 0);
                writeD(buf, 0);
                writeD(buf, 0);
                break;
            case 6:
                writeD(buf, 100);
                IronWallFrontPlayerReward[] ironWallFrontElyos = ironWallFrontReward.getPlayersByRace(Race.ELYOS);
                for (int i = 0; i < ironWallFrontElyos.length; i++) {
                    IronWallFrontPlayerReward reward = ironWallFrontElyos[i];
                    if (reward != null) {
                        writeD(buf, 0); 
                        writeD(buf, 0);
                        writeD(buf, reward.getOwner());
                    }
                    else {
                        writeD(buf, 0);
                        writeD(buf, 0);
                        writeD(buf, 0);
                    }
                }
                IronWallFrontPlayerReward[] ironWallFrontAsmodians = ironWallFrontReward.getPlayersByRace(Race.ASMODIANS);
                for (int i = 0; i < ironWallFrontAsmodians.length; i++) {
                    IronWallFrontPlayerReward reward = ironWallFrontAsmodians[i];
                    if (reward != null) {
                        writeD(buf, 0);
                        writeD(buf, 0);
                        writeD(buf, reward.getOwner());
                    }
                    else {
                        writeD(buf, 0);
                        writeD(buf, 0);
                        writeD(buf, 0);
                    }
                }
                // elyos reward
                writeC(buf, 0);
                writeD(buf, ironWallFrontReward.getElyosKills().intValue());
                writeD(buf, ironWallFrontReward.getElyosPoints().intValue());
                writeD(buf, 0); // asmodians 0
                writeD(buf, instanceScoreType.isReinforsing() ? 1 : 0xFFFF);// 1 | 65535 - 0xFFFF | 0
                // asmodians reward
                writeC(buf, 0);
                writeD(buf, ironWallFrontReward.getAsmodiansKills().intValue());
                writeD(buf, ironWallFrontReward.getAsmodiansPoint().intValue());
                writeD(buf, 1); // elyos
                writeD(buf, instanceScoreType.isReinforsing() ? 1 : 0xFFFF); // 1 | 65535 - 0xFFFF | 0
                break;
            case 10:
                writeC(buf, 0);
                writeD(buf, ironWallFrontReward.getKillsByRace(object == 0 ? Race.ELYOS :Race.ASMODIANS ).intValue());
                writeD(buf, ironWallFrontReward.getPointsByRace(object == 0 ? Race.ELYOS :Race.ASMODIANS ).intValue());
                writeD(buf, object); // elyos 0 asmodians 1
                writeD(buf, 0);
                break;
        }
    }
    
}
