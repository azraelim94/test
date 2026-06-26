/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.instanceinfo;

import java.nio.ByteBuffer;

import org.lightning.digital.game.model.instance.instancereward.EternalBastionReward;

/**
 * @author WeRn
 *
 */
public class EternalBastionScoreInfo extends InstanceScoreInfo {
	
    private final EternalBastionReward instanceReward;

    public EternalBastionScoreInfo(EternalBastionReward instanceReward) {
        this.instanceReward = instanceReward;
    }

    @Override
    public void writeMe(ByteBuffer buf) {
		writeD(buf, instanceReward.getPoints());
		writeD(buf, instanceReward.getNpcKills());
		writeD(buf, 0); // Unk
		writeD(buf, instanceReward.getRank());				
		writeD(buf, instanceReward.getBasicAP());
		writeD(buf, 0); // Unk 4.8				
		if (instanceReward.getPoints() >= 90000) { // S
			writeD(buf, 186000242);
			writeD(buf, instanceReward.getFirstReward());
			writeD(buf, 188052596);
			writeD(buf, instanceReward.getSecondReward());
			writeD(buf, 188052594);
			writeD(buf, instanceReward.getThirdReward());
		}
		else if (instanceReward.getPoints() >= 82000) { // A
			writeD(buf, 186000242);
			writeD(buf, instanceReward.getFirstReward());
			writeD(buf, 188052594);
			writeD(buf, instanceReward.getSecondReward());
			writeD(buf, 188052597);
			writeD(buf, instanceReward.getThirdReward());
		}
		else if (instanceReward.getPoints() >= 60000) { // B
			writeD(buf, 186000242);
			writeD(buf, instanceReward.getFirstReward());
			writeD(buf, 188052595);
			writeD(buf, instanceReward.getSecondReward());
			writeD(buf, 188052598);
			writeD(buf, instanceReward.getThirdReward());
		}
		else if (instanceReward.getPoints() >= 30000) { // C
			writeD(buf, 188052598);
			writeD(buf, instanceReward.getFirstReward());
			writeD(buf, 0);
			writeD(buf, 0);
			writeD(buf, 0);
			writeD(buf, 0);
		}
		else if (instanceReward.getPoints() >= 5000) { // D
			writeD(buf, 0);
			writeD(buf, 0);
			writeD(buf, 0);
			writeD(buf, 0);
			writeD(buf, 0);
			writeD(buf, 0);
		}
		else { // F
			writeD(buf, 0);
			writeD(buf, 0);
			writeD(buf, 0);
			writeD(buf, 0);
			writeD(buf, 0);
			writeD(buf, 0);
		}
		writeD(buf, 0);
		writeD(buf, 0);
    }

}
