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
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.services.fastTrack.FastTrackService;

/**
 * @author WeRn
 *
 */
public class CM_REQUEST_BEGINNER_SERVER extends AionClientPacket {

    private int action;

    public CM_REQUEST_BEGINNER_SERVER(int opcode, State state, State... states) {
        super(opcode, state, states);
    }

    @Override
    protected void readImpl() {
        action = readH();
        readH();//unk
        readD();//unk
        readD();//unk
        readD();//unk
    }

    @Override
    protected void runImpl() {
        Player requested = getConnection().getActivePlayer();
        if (requested == null) return;
                    
        switch (action) {
            case 1:
                FastTrackService.getInstance().handleMoveThere(requested);
                break;
            case 2:
                FastTrackService.getInstance().handleMoveBack(requested);
                break;
        
    	}
    }
}
