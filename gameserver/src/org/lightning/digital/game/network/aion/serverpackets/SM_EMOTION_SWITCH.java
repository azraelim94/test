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
package org.lightning.digital.game.network.aion.serverpackets;

import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author WeRn
 *
 */
public class SM_EMOTION_SWITCH extends AionServerPacket {

    private Creature npc;
    private Player pl;
    private int state = 0;
    private int emotionType = 0;
    private boolean isPlayer = false;

    public SM_EMOTION_SWITCH(Npc npc, int state, EmotionType et) {
        this.npc = npc;
        this.state = state;
        this.emotionType = et.getTypeId();
        this.isPlayer = false;
    }
    
    public SM_EMOTION_SWITCH(Player pl, int state, EmotionType et) {
        this.pl = pl;
        this.state = state;
        this.emotionType = et.getTypeId();
        this.isPlayer = true;
    }

    @Override
    protected void writeImpl(AionConnection con) {
    	if (isPlayer) 
    		writeD(pl.getObjectId());
    	else
    		writeD(npc.getObjectId());
        writeC(state);
        writeD(emotionType);
        writeD(0);
    }
}
