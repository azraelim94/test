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

import org.lightning.digital.game.configs.main.SecurityConfig;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.aion.serverpackets.SM_PONG;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;

/**
 * @author WeRn
 *
 */
public class CM_PING_INGAME extends AionClientPacket {

    /**
     * Constructs new instance of <tt>CM_PING </tt> packet
     *
     * @param opcode
     */
    public CM_PING_INGAME(int opcode, State state, State... restStates) {
        super(opcode, state, restStates);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void readImpl() {
        readH(); // unk
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void runImpl() {
        Player player = getConnection().getActivePlayer();
        long lastMS = getConnection().getLastPingTimeMS();

        if (lastMS > 0 && player != null) {
            long pingInterval = System.currentTimeMillis() - lastMS;
            // PingInterval should be 3min (180000ms)
            if (pingInterval < SecurityConfig.PING_INTERVAL * 1000) {// client timer cheat
                AuditLogger.info(player, "Possible client timer cheat kicking player: " + pingInterval + ", ip=" + getConnection().getIP());
                if (SecurityConfig.SECURITY_ENABLE) {
                    PacketSendUtility.sendMessage(player, "You have been triggered Speed Hack detection so you're disconnected.");
                    getConnection().closeNow();
                }
            }
        }
        getConnection().setLastPingTimeMS(System.currentTimeMillis());
        sendPacket(new SM_PONG());
    }
}
