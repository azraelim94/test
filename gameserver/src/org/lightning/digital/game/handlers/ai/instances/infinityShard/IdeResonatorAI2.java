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
package org.lightning.digital.game.handlers.ai.instances.infinityShard;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.skillengine.SkillEngine;

/**
 * @author Cheatkiller
 * @modified Luzien
 *
 */
@AIName("ideresonator")
public class IdeResonatorAI2 extends NpcAI2 {

	private Future<?> task1, task2;

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		final Npc hyperion = getPosition().getWorldMapInstance().getNpc(231073);
		AI2Actions.targetCreature(IdeResonatorAI2.this, hyperion);
		task1 = ThreadPoolManager.getInstance().schedule(() -> {
			if (getOwner() == null || getOwner().getLifeStats().isAlreadyDead() || hyperion == null
					|| hyperion.getLifeStats().isAlreadyDead()) {
				return;
			}
			int firstBuff = 21257;
			switch (getOwner().getNpcId()) {
			case 231092:
				firstBuff = 21257;
				break;
			case 231093:
				firstBuff = 21381;
				break;
			case 231094:
				firstBuff = 21383;
				break;

			}
			AI2Actions.useSkill(IdeResonatorAI2.this, firstBuff);
		}, 10000);
		task2 = ThreadPoolManager.getInstance().schedule(() -> {
			if (getOwner() == null || getOwner().getLifeStats().isAlreadyDead() || hyperion == null
					|| hyperion.getLifeStats().isAlreadyDead()) {
				return;
			}
			int secondBuff = 0;
			if (!hyperion.getEffectController().hasAbnormalEffect(21258)) {
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401791);
				secondBuff = 21258;
			} else if (!hyperion.getEffectController().hasAbnormalEffect(21382)) {
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401792);
				secondBuff = 21382;
			} else if (!hyperion.getEffectController().hasAbnormalEffect(21384)) {
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401793);
				secondBuff = 21384;
			} else if (!hyperion.getEffectController().hasAbnormalEffect(21416)) {
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401794);
				secondBuff = 21416;
			}
			if (secondBuff != 0) {
				SkillEngine.getInstance().applyEffectDirectly(secondBuff, getOwner(), hyperion, 0);
				SkillEngine.getInstance().applyEffectDirectly(21371, getOwner(), getOwner(), 0);
			}
		}, 30000);
	}

	@Override
	public void handleDespawned() {
		super.handleDespawned();
		if (task1 != null && !task1.isDone())
			task1.cancel(true);
		if (task2 != null && !task2.isDone())
			task2.cancel(true);
	}

	@Override
	public void handleDied() {
		super.handleDied();
		if (task1 != null && !task1.isDone())
			task1.cancel(true);
		if (task2 != null && !task2.isDone())
			task2.cancel(true);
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
