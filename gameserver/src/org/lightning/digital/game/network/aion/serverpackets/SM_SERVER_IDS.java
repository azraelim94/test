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

import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.services.fastTrack.FastTrack;


/**
 * @author WeRn
 *
 */
public class SM_SERVER_IDS extends AionServerPacket {
	
    private FastTrack settings;

    public SM_SERVER_IDS(FastTrack settings) {
        this.settings = settings;
    }

    @Override
    protected void writeImpl(AionConnection con) {
        writeH(settings.getServerId());
        writeH(0);//unk
        writeH(settings.getIconSet()); //257 or 513 the icon available
        writeD(settings.getMaxLevel());
        writeD(settings.getMaxLevel());
        writeD(1);//unk first packet 1, second packet 0
        writeC(0);
    }
}
