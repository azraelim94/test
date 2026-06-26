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
package org.lightning.digital.game.handlers.ai.instances.tiamatStrongHold;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.poll.AIAnswer;
import org.lightning.digital.game.engines.ai.poll.AIAnswers;
import org.lightning.digital.game.engines.ai.poll.AIQuestion;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.MathUtil;


/**
 * @author Cheatkiller
 *
 */
@AIName("tahabataaltar")
public class TahabataAltarAI2 extends NpcAI2 {

  @Override
  protected void handleCreatureSee(Creature creature) {
      checkDistance(creature);
  }
  
  @Override
  protected void handleCreatureMoved(Creature creature) {
      checkDistance(creature);
  }

  private void checkDistance(Creature creature) {
  	int owner = getNpcId();
  	int debuff = 0;
  	switch(owner) {
  		case 283116:
  			debuff = 20970;
  			break;
  		case 283118:
  			debuff = 20971;
  			break;
  	}
     if (creature instanceof Player) {
    	 if (getNpcId() == 283253 && MathUtil.isIn3dRangeLimited(getOwner(), creature, 25, 37)
     		|| getNpcId() == 283255 && MathUtil.isIn3dRangeLimited(getOwner(), creature, 20, 25)) {
     		  if(!creature.getEffectController().hasAbnormalEffect(debuff)) {
    		     AI2Actions.useSkill(this, debuff);
     		  }
    	 }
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
