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
package org.lightning.digital.game.services.fastTrack;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.configs.main.FastTrackConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SERVER_IDS;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.models.WorldType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class FastTrackService {

    private Logger log = LoggerFactory.getLogger(FastTrackService.class);
    
    private static final FastTrackService instance = new FastTrackService();
    private Map<Integer, Player> accountsOnFast = new HashMap<Integer, Player>(1);

    /**
	 * @param player  
     * @param off 
	 */
    public void fastTrackBonus(Player player, boolean off) {
    }
    
    public boolean isPvPZone(WorldType wt) {
    	return wt == WorldType.BALAUREA || wt == WorldType.ABYSS;
    }
    
    public boolean isNormalZone(WorldType wt) {
    	return wt == WorldType.ASMODAE || wt == WorldType.ELYSEA || wt == WorldType.NONE;
    }    
    
    /**
     * @param player
     */
    public void checkAuthorizationRequest(Player player) {
        int upto = FastTrackConfig.FASTTRACK_MAX_LEVEL;
        if (player.getLevel() > upto) {
            return;
        }
        PacketSendUtility.sendPacket(player, new SM_SERVER_IDS(new FastTrack(FastTrackConfig.FASTTRACK_SERVER_ID, true, 1, upto)));
    	
    }

    public void handleMoveThere(Player player) {
        TeleportService2.moveFastTrack(player, FastTrackConfig.FASTTRACK_SERVER_ID, false);
    }

    public void handleMoveBack(Player player) {
        TeleportService2.moveFastTrack(player, FastTrackConfig.FASTTRACK_SERVER_ID, true);
    }

    public void checkFastTrackMove(Player player, int accId, boolean back) {
        if (back) {
            accountsOnFast.remove(accId);
            player.setOnFastTrack(false);
            PacketSendUtility.sendYellowMessage(player, "You joined the standard server!");
            fastTrackBonus(player, true);
        } else {
            if (accountsOnFast.containsKey(accId)) {
                log.warn("Fast Track Service: Player " + player.getName() + " tried to move twice to ft server!");
                accountsOnFast.remove(accId);
                handleMoveBack(player);
                PacketSendUtility.sendYellowMessage(player, "You got teleported back to the normal server because you tried to enter the fast track server twice!");
            }

            if (accountsOnFast.containsKey(accId) && !accountsOnFast.containsValue(player)) {
                log.warn("Fast Track Service: Player " + player.getName() + " got wrong accid???");
                handleMoveBack(player);
                PacketSendUtility.sendYellowMessage(player, "You got teleported back to the normal server because something went wrong!");
            }

            accountsOnFast.put(accId, player);
            player.setOnFastTrack(true);
            PacketSendUtility.sendYellowMessage(player, "You joined the fast track server!");
            fastTrackBonus(player, false);
        }
    
    }
    
    public static FastTrackService getInstance() {
        return instance;
    }    
}
