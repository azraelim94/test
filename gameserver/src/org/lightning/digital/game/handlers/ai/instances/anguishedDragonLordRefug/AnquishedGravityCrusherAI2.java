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
package org.lightning.digital.game.handlers.ai.instances.anguishedDragonLordRefug;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.models.AIState;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Cheatkiller
 *
 */
@AIName("adlr_gravitycrusher")
public class AnquishedGravityCrusherAI2 extends AggressiveNpcAI2 {
   
   private Future<?> skillTask;
   private Future<?> transformTask;
   
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		final WorldMapInstance inastance = this.getPosition().getWorldMapInstance();
		ThreadPoolManager.getInstance().schedule(() -> {
		  	AI2Actions.targetCreature(AnquishedGravityCrusherAI2.this, inastance.getPlayersInside().get(Rnd.get(inastance.getPlayersInside().size() - 1)));
		  	setStateIfNot(AIState.WALKING);
		  	getOwner().setState(1);
		  	getMoveController().moveToTargetObject();
				PacketSendUtility.broadcastPacket(getOwner(), new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getOwner().getObjectId()));
				transform();
	  }, 2000);
	}
	
	private void transform() {
		transformTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
			   if (skillTask != null)
				  skillTask.cancel(true);
				AI2Actions.useSkill(AnquishedGravityCrusherAI2.this, 20967); //self destruct

				ThreadPoolManager.getInstance().schedule(() -> {
						NpcShoutsService.getInstance().sendMsg(getOwner(), 1401554);
						spawn(856046, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) getOwner().getHeading());
						AI2Actions.deleteOwner(AnquishedGravityCrusherAI2.this);
				}, 3000);
				
			}
		}, 30000);
	}
	
	@Override
	public void handleMoveArrived() {
	   super.handleMoveArrived();
	   skillTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> { AI2Actions.useSkill(AnquishedGravityCrusherAI2.this, 20987); }, 0, 5000);
	}

	private void cancelTask() {
	   if (skillTask != null && !skillTask.isCancelled())
		  skillTask.cancel(true);
	   if (transformTask != null && !transformTask.isCancelled())
		  transformTask.cancel(true);
	}
	
	@Override
	public void handleDied() {
	   super.handleDied();
	   cancelTask();
	}
	
	@Override
	public void handleDespawned() {
	   super.handleDespawned();
	   cancelTask();
	}
	
	@Override
	public int modifyMaccuracy(int value) {
		return 1200;
	}
	
	@Override
	public boolean canThink() {
	   return false;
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
