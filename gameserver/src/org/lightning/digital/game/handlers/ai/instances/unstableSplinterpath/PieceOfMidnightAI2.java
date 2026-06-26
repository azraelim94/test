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
package org.lightning.digital.game.handlers.ai.instances.unstableSplinterpath;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.utils.MathUtil;


/**
 * @author Cheatkiller
 *
 */
@AIName("pieceofmidnight")
public class PieceOfMidnightAI2 extends AggressiveNpcAI2 {

  @Override
  protected void handleCreatureSee(Creature creature) {
      checkDistance(this, creature);
  }
  
  @Override
  protected void handleCreatureMoved(Creature creature) {
      checkDistance(this, creature);
  }

  private void checkDistance(NpcAI2 ai, Creature creature) {
  	Npc rukril = getPosition().getWorldMapInstance().getNpc(219551);
  	Npc ebonsoul = getPosition().getWorldMapInstance().getNpc(219552);
     if (creature instanceof Npc) {
    	if (MathUtil.isIn3dRange(getOwner(), rukril, 5) && rukril.getEffectController().hasAbnormalEffect(19266)) {
    		rukril.getEffectController().removeEffect(19266);
    		if(ebonsoul != null && ebonsoul.getEffectController().hasAbnormalEffect(19159))
    			ebonsoul.getEffectController().removeEffect(19159);
    	}
    }
  }
}
