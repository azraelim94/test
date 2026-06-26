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
package org.lightning.digital.game.handlers.ai.instances.idgelDome;

import org.lightning.digital.game.controllers.PlayerController;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.handlers.ai.GeneralNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;

/**
 * @author WeRn
 *
 */
@AIName("idewater")
public class IdeWaterAI extends GeneralNpcAI2 {
	
	private boolean isTry = false;

	@Override
	protected void handleCreatureSee(Creature creature) {
		checkDistance(creature);
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		checkDistance(creature);
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
	}
	
	private void checkDistance(Creature creature) {
		if (creature instanceof Player) {
			Player player = (Player) creature;
			if (MathUtil.getDistance(getOwner(), player) < 15 && !isTry)
				isTry = true;
				if (!PlayerController.isAbnormalCheck(player, 8853)) {
					SkillEngine.getInstance().getSkill(getOwner(), 8853, 75, player).useNoAnimationSkill();
				}
		}
		
		if (isTry) {
			ThreadPoolManager.getInstance().schedule(() -> {
					isTry = false;
			}, 9000);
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
