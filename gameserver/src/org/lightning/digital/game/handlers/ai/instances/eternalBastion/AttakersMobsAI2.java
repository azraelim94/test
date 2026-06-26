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
package org.lightning.digital.game.handlers.ai.instances.eternalBastion;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.engines.ai.models.AIState;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author Cheatkiller
 *
 */
@AIName("eb_attakersMobs")
public class AttakersMobsAI2 extends AggressiveNpcAI2 {
	
		
	protected void handleMoveValidate() {
		super.handleMoveValidate();
		if (getOwner().getAi2().getState() == AIState.WALKING && getOwner().getState() != 1) {
			getOwner().setState(1);
			PacketSendUtility.broadcastPacket(getOwner(), new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getOwner().getObjectId()));
		}
	}
	
	@Override
	protected void handleCreatureMoved(Creature creature) {
		Npc generalE = getPosition().getWorldMapInstance().getNpc(209516);
		Npc generalA = getPosition().getWorldMapInstance().getNpc(209517);
		if (generalE != null && !getOwner().getAggroList().isHating(generalE) &&  MathUtil.isIn3dRange(getOwner(), generalE, 20) || generalA != null && !getOwner().getAggroList().isHating(generalA) && MathUtil.isIn3dRange(getOwner(), generalA, 20)) {
			getSpawnTemplate().setWalkerId(null);
			WalkManager.stopWalking(this);
			if (generalE != null) {
				getOwner().getAggroList().addDamage(generalE, 1000);
			}
			else if (generalA != null) {
				getOwner().getAggroList().addDamage(generalA, 1000);
			}
		} 	
	}
	
	@Override
	protected void handleMoveArrived() {
		super.handleMoveArrived();
	}
	
	@Override
	protected void handleBackHome() {
	
	}
}
