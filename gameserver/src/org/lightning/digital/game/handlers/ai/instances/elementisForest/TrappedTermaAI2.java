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
package org.lightning.digital.game.handlers.ai.instances.elementisForest;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.AbstractAI;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.engines.ai.models.AIState;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Luzien
 */
@AIName("terma")
public class TrappedTermaAI2 extends NpcAI2 {

	private boolean isMove;

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (!isMove) {
			isMove = true;
			moveToDead();
		}
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		Npc freeTerma = (Npc) spawn(205495, 455.94f, 537.06f, 132.6f, (byte) 0);
		NpcShoutsService.getInstance().sendMsg(freeTerma, 1500444, freeTerma.getObjectId(), 0, 3000);
	}

	private void moveToDead() {
		((AbstractAI) getOwner().getAi2()).setStateIfNot(AIState.WALKING);
		WalkManager.startWalking((NpcAI2) getOwner().getAi2());
		getOwner().setState(1);
		getOwner().getMoveController().moveToPoint(455.93f, 537.2f, 132.55f);
		PacketSendUtility.broadcastPacket(getOwner(),
				new SM_EMOTION(getOwner(), EmotionType.START_EMOTE2, 0, getOwner().getObjectId()));
		dead();
	}

	private void dead() {
		ThreadPoolManager.getInstance().schedule(() -> {
			getOwner().getController().die();
		}, 16000);
	}

	@Override
	public boolean canThink() {
		return false;
	}

	@Override
	public int modifyDamage(Creature creature, int damage) {
		return 1;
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