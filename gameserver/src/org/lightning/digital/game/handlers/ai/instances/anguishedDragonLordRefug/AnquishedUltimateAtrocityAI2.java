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
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.managers.ThreadPoolManager;


/**
 * @author Luzien
 *
 */
@AIName("adlr_ultimateatrocity")
public class AnquishedUltimateAtrocityAI2 extends NpcAI2 {

	private Future<?> task;
  
  @Override
  protected void handleSpawned() {
  	super.handleSpawned();
		final int skill;
		switch (getNpcId()) {
			case 856121:
				skill = 20598;
				break;
			case 856122:
				skill = 21160;
				break;
			case 856123:
				skill = 21156;
				break;
			default:
				skill = 0;
		}
		
		if (skill == 0)
			return;
		
		task = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> { AI2Actions.useSkill(AnquishedUltimateAtrocityAI2.this, skill); },0, 2000);
		
		ThreadPoolManager.getInstance().schedule(() -> { AI2Actions.deleteOwner(AnquishedUltimateAtrocityAI2.this); }, 11000);
  }
	
	@Override
	public void handleDespawned() {
		task.cancel(true);
		super.handleDespawned();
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