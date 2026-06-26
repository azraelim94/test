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
package org.lightning.digital.game.handlers.ai.events.rukibikiCircusTroupe;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.AbstractAI;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.managers.EmoteManager;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.engines.ai.models.AIState;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.actions.NpcActions;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author Ritsu
 * 
 */
@AIName("enragednightmare")
public class EnragedNightmareAI2 extends AggressiveNpcAI2 {

	private Future<?> skillTask;
	private Npc boss;

	@Override
	protected void handleCreatureSee(Creature creature) {
		useSkill(this, boss);
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		useSkill(this, boss);
	}

	private void cancelTask() {
		if (skillTask != null && !skillTask.isCancelled()) {
			skillTask.cancel(true);
		}
	}

	@Override
	protected void handleDied() {
		cancelTask();
		super.handleDied();
	}

	@Override
	protected void handleDespawned() {
		cancelTask();
		super.handleDespawned();
	}

	@Override
	protected void handleSpawned(){
		super.handleSpawned();

		if (getOwner().getPosition().getX() == 521.585f && getOwner().getPosition().getY() == 510.16528f) {
			((AbstractAI) getOwner().getAi2()).setStateIfNot(AIState.WALKING);
			WalkManager.startWalking((NpcAI2) getOwner().getAi2());
			getOwner().setState(1);
			getOwner().getMoveController().moveToPoint(521.60913f, 551.00684f, 198.75f);
			PacketSendUtility.broadcastPacket(getOwner(), new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getOwner().getObjectId()));
		}
		else {
			((AbstractAI) getOwner().getAi2()).setStateIfNot(AIState.WALKING);
			WalkManager.startWalking((NpcAI2) getOwner().getAi2());
			getOwner().setState(1);
			getOwner().getMoveController().moveToPoint(525.3831f, 585.3808f, 199.0476f);
			PacketSendUtility.broadcastPacket(getOwner(), new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getOwner().getObjectId()));
		}

	}

	private void useSkill(NpcAI2 ai, Creature creature) {
		boss = getPosition().getWorldMapInstance().getNpc(233467);
		if (boss != null && !NpcActions.isAlreadyDead(boss)) {
			if (boss.getLifeStats().getHpPercentage() < 100) {
				EmoteManager.emoteStopAttacking(getOwner());
				SkillEngine.getInstance().getSkill(getOwner(), 21342, 1, boss).useSkill();
				if (getOwner().getController().useSkill(21342)) {
					skillTask = ThreadPoolManager.getInstance().schedule(() -> {
						AI2Actions.deleteOwner(EnragedNightmareAI2.this);
					}, 3000);
				}
			}
		}
	}

	@Override
	protected void handleBackHome() {}
}
