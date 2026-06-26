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
package org.lightning.digital.game.handlers.ai;

import static org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE.STR_BINDSTONE_ALREADY_REGISTERED;
import static org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE.STR_BINDSTONE_IS_ATTACKED;
import static org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE.STR_BINDSTONE_IS_DESTROYED;
import static org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE.STR_BINDSTONE_IS_REMOVED;
import static org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE.STR_CANNOT_REGISTER_BINDSTONE_FULL;
import static org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE.STR_CANNOT_REGISTER_BINDSTONE_HAVE_NO_AUTHORITY;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AI2Request;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Kisk;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUESTION_WINDOW;
import org.lightning.digital.game.services.KiskService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author ATracer, Source
 */
@AIName("kisk")
public class KiskAI2 extends NpcAI2 {

        private final int CANCEL_DIALOG_METERS = 5;
    
	@Override
	public Kisk getOwner() {
		return (Kisk) super.getOwner();
	}

	@Override
	protected void handleAttack(Creature creature) {
		if (getLifeStats().isFullyRestoredHp())
			for (Player member : getOwner().getCurrentMemberList())
				PacketSendUtility.sendPacket(member, STR_BINDSTONE_IS_ATTACKED);
	}

	@Override
	protected void handleDied() {
		if (isAlreadyDead()) {
			PacketSendUtility.broadcastPacket(getOwner(), new SM_EMOTION(getOwner(), EmotionType.DIE, 0, 0));
			getOwner().broadcastPacket(STR_BINDSTONE_IS_DESTROYED);
		}

		super.handleDied();
	}

	@Override
	protected void handleDespawned() {
		KiskService.getInstance().removeKisk(getOwner());
		if (!isAlreadyDead())
			getOwner().broadcastPacket(STR_BINDSTONE_IS_REMOVED);

		super.handleDespawned();
	}

	@Override
	protected void handleDialogStart(Player player) {
		if (player.getKisk() == getOwner()) {
			PacketSendUtility.sendPacket(player, STR_BINDSTONE_ALREADY_REGISTERED);
			return;
		}

		if (getOwner().canBind(player)) {
			AI2Actions.addRequest(this, player, SM_QUESTION_WINDOW.STR_ASK_REGISTER_BINDSTONE, getOwner().getObjectId(), CANCEL_DIALOG_METERS, new AI2Request() {

                                private boolean decisionTaken = false;
                            
				@Override
				public void acceptRequest(Creature requester, Player responder, int requestId) {
                                        if(!decisionTaken) {
                                                // Check again if it's full (If they waited to press OK)
                                                if (!getOwner().canBind(responder)) {
                                                        PacketSendUtility.sendPacket(responder, STR_CANNOT_REGISTER_BINDSTONE_HAVE_NO_AUTHORITY);
                                                        return;
                                                }
                                                KiskService.getInstance().onBind(getOwner(), responder);
                                        }
                                }
                                
                                @Override
                                public void denyRequest(Creature requester, Player responder) {
                                        decisionTaken = true;
                                }
			});

		}
		else if (getOwner().getCurrentMemberCount() >= getOwner().getMaxMembers())
			PacketSendUtility.sendPacket(player, STR_CANNOT_REGISTER_BINDSTONE_FULL);
		else
			PacketSendUtility.sendPacket(player, STR_CANNOT_REGISTER_BINDSTONE_HAVE_NO_AUTHORITY);
	}

	@Override
	protected AIAnswer pollInstance(AIQuestion question) {
		switch (question) {
			case SHOULD_DECAY:
				return AIAnswers.NEGATIVE;
			case SHOULD_RESPAWN:
				return AIAnswers.NEGATIVE;
			case SHOULD_REWARD:
				return AIAnswers.NEGATIVE;
			default:
				return null;
		}
	}

}
