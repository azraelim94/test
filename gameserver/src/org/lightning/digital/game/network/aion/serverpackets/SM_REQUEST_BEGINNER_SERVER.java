/*
 * This file is part of aion-lightning <aion-lightning.org>.
 * 
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 *
 * @author WeRn
 */
public class SM_REQUEST_BEGINNER_SERVER extends AionServerPacket {

    private boolean isFirst = false;
    private int currentServer = 0;
    private int newServerId = 0;
    
    public SM_REQUEST_BEGINNER_SERVER(int currentServer) {
        this.currentServer = currentServer;
    }

    public SM_REQUEST_BEGINNER_SERVER(int currentServer, int newServerId, boolean first) {
        this.currentServer = currentServer;
        this.newServerId = newServerId;
        this.isFirst = first;
    }

    @Override
    protected void writeImpl(AionConnection con) {
        Player player = con.getActivePlayer();
        writeD(newServerId);
        writeD(currentServer);
        writeD(player.getObjectId());
        if (isFirst) {
            writeD(NetworkConfig.GAMESERVER_ID);
        } else {
            writeD(newServerId);
        }
        writeD(0); //unk
        writeD(0); //unk
    }
}
