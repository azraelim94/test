/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai.instances.muadasTrencher;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.WorldPosition;

/**
 *
 * @author xTz
 */
@AIName("sand_squall")
public class SandSquallAI2 extends AggressiveNpcAI2 {

	private Future<?> lifeTask;

	@Override
	public boolean canThink() {
		return false;
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		startLifeTask();
		castSkillTask(19896, 500);
		castSkillTask(19894, 500);
		castSkillTask(19894, 2500);
		castSkillTask(20444, 4500);
		castSkillTask(19894, 6500);
		castSkillTask(19894, 8500);
		castSkillTask(19894, 10500);
		castSkillTask(20444, 12500);
		castSkillTask(19894, 14500);
		castSkillTask(19894, 16500);
		castSkillTask(19895, 18500);
	}

	@Override
	protected void handleDespawned() {
		cancelLifeTask();
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		cancelLifeTask();
		super.handleDied();
		AI2Actions.deleteOwner(this);
	}

	private void castSkillTask(final int skill, int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				WorldPosition p = getPosition();
				if (p != null) {
					WorldMapInstance instance = p.getWorldMapInstance();
					if (instance != null) {
						SkillEngine.getInstance().getSkill(getOwner(), skill, 60, getOwner()).useNoAnimationSkill();
					}
				}
			}
		}, time);
	}

	private void startLifeTask() {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				AI2Actions.deleteOwner(SandSquallAI2.this);
			}
		}, 20000);
	}

	private void cancelLifeTask() {
		if (lifeTask != null && !lifeTask.isDone()) {
			lifeTask.cancel(true);
		}
	}

	@Override
	public AIAnswer ask(AIQuestion question) {
		switch (question) {
		case CAN_ATTACK_PLAYER:
			return AIAnswers.POSITIVE;
		case CAN_RESIST_ABNORMAL:
			return AIAnswers.POSITIVE;
		default:
			return AIAnswers.NEGATIVE;
		}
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