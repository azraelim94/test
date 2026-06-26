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
package org.lightning.digital.game.handlers.ai;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;


/**
 * @author ViAl
 *
 */
@AIName("pvp_guard_buffer")
public class PvPGuardBufferAI2 extends AggressiveNpcAI2 {
	
	private static final int BUFF_RANGE = 10;
	private static final int BUFF_ID = 20664;
	private static final int BUFF_DURATION = 5 * 60 * 1000;
	
	@Override
	protected void handleCreatureMoved(Creature creature) {
		super.handleCreatureMoved(creature);

		if(creature instanceof Player && creature.getRace() == getOwner().getRace()) {
			
			if(creature.getEffectController().hasAbnormalEffect(BUFF_ID))
				return;
			
			if(MathUtil.isInRange(getOwner(), creature, BUFF_RANGE)) {
				AI2Actions.targetCreature(this, creature);
				AI2Actions.useSkill(this, BUFF_ID);
				SkillEngine.getInstance().applyEffectDirectly(BUFF_ID, getOwner(), creature, BUFF_DURATION);
			}
		}
	}
	
}
