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
package org.lightning.digital.game.handlers.ai.instances.rentusBase;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.handlers.ai.GeneralNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.world.WorldPosition;

/**
 *
 * @author xTz
 */
@AIName("dancing_flame")
public class DancingFlameAI2 extends GeneralNpcAI2 {

	private Future<?> task;

	private void startTask() {
		task = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelTask();
			} else {
				if (isPlayerInRange()) {
					WorldPosition p = getPosition();
					if (getNpcId() == 282996) {
						spawn(282998, p.getX(), p.getY(), p.getZ(), p.getHeading());
					} else {
						spawn(282999, p.getX(), p.getY(), p.getZ(), p.getHeading());
					}
				}
			}
		}, 3000, 3000);
	}

	private boolean isPlayerInRange() {
		for (Player player : getKnownList().getKnownPlayers().values()) {
			if (isInRange(player, 30)) {
				return true;
			}
		}
		return false;
	}

	private void cancelTask() {
		if (task != null && !task.isDone()) {
			task.cancel(true);
		}
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		if (getNpcId() == 282996 || getNpcId() == 282997) {
			startTask();
		} else {
			ThreadPoolManager.getInstance().schedule(() -> {
				SkillEngine.getInstance().getSkill(getOwner(), getNpcId() == 282998 ? 20536 : 20535, 60, getOwner())
						.useNoAnimationSkill();
			}, 500);
			starLifeTask();
		}
	}

	private void starLifeTask() {
		ThreadPoolManager.getInstance().schedule(() -> {
			despawn();
		}, 4000);
	}

	private void despawn() {
		if (!isAlreadyDead()) {
			AI2Actions.deleteOwner(this);
		}
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		cancelTask();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		cancelTask();
	}

	@Override
	public AIAnswer ask(AIQuestion question) {
		switch (question) {
		case CAN_ATTACK_PLAYER:
			return AIAnswers.POSITIVE;
		default:
			return AIAnswers.NEGATIVE;
		}
	}

}