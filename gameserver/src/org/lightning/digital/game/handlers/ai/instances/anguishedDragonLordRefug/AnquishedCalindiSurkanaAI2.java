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
 *
 */
@AIName("adlr_calindisurkana")
public class AnquishedCalindiSurkanaAI2 extends NpcAI2 {
	
	private Future<?> skillTask;
	Npc calindi;
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		calindi = getPosition().getWorldMapInstance().getNpc(236274);
		reflect();
	}
	
	private void reflect() {
		skillTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
				 NpcShoutsService.getInstance().sendMsg(getOwner(), 1401543);
			   SkillEngine.getInstance().applyEffectDirectly(20891, getOwner(), calindi, 0);
		}, 3000, 10000);
	}
	
	@Override
	protected void handleDied() {
		super.handleDied();
		if (skillTask != null && !skillTask.isCancelled()) {
			skillTask.cancel(true);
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