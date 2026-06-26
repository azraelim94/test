/*
 * This file is part of aion-lightning <aion-lightning.org>.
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
package org.lightning.digital.game.handlers.ai.siege;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AI2Request;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.PositionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Source
 */
@AIName("fortressgate")
public class SiegeFortressGateAI2 extends NpcAI2 {

	private static final Logger log = LoggerFactory.getLogger(SiegeFortressGateAI2.class);
    private String doorName;
    
    @Override
    protected void handleDialogStart(Player player) {
        AI2Actions.addRequest(this, player, 160017, 0, new AI2Request() {

            @Override
            public void acceptRequest(Creature requester, Player responder, int requestId) {
                if (MathUtil.isInRange(requester, responder, 10)) {
                    TeleportService2.moveToTargetWithDistance(requester, responder,
                            PositionUtil.isBehind(requester, responder) ? 0 : 1, 3);
                } else {
                    PacketSendUtility.sendBrightYellowMessageOnCenter(responder, "You too far away");
                }
            }
        });
    }

    @Override
    protected void handleDialogFinish(Player player) {
    }

    @Override
    protected AIAnswer pollInstance(AIQuestion question) {
        switch (question) {
            case SHOULD_DECAY:
                return AIAnswers.NEGATIVE;
            case SHOULD_RESPAWN:
                return AIAnswers.NEGATIVE;
            default:
                return null;
        }
    }

    @Override
    protected void handleSpawned() {
        super.handleSpawned();
        doorName = GeoEngine.getInstance().getDoorName(getOwner().getWorldId(), "ab_castledoor_100.cgf", getOwner().getX(), getOwner().getY(), getOwner().getZ());
        if (doorName != null) {
            GeoEngine.getInstance().setDoorState(getOwner().getWorldId(), getOwner().getInstanceId(), doorName, false);
        }
        else {
            log.info(" Not found Siege door name ");
        }
    }

    @Override
    protected void handleDespawned() {
        super.handleDespawned();
        if (/*template != null &&*/ doorName != null) {
            GeoEngine.getInstance().setDoorState(getOwner().getWorldId(), getOwner().getInstanceId(), doorName, true);
        }
    }

}
