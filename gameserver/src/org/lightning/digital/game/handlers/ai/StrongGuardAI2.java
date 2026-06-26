/**
 * This file is part of Aion-Lightning <aion-lightning.org>.
 *
 *  Aion-Lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Aion-Lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details. *
 *  You should have received a copy of the GNU General Public License
 *  along with Aion-Lightning.
 *  If not, see <http://www.gnu.org/licenses/>.
 */

package org.lightning.digital.game.handlers.ai;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.skillengine.SkillEngine;


/**
 * @author ViAl
 */
@AIName("strong_guard")
public class StrongGuardAI2 extends AggressiveNpcAI2 {
	
	private static final int BUFF_DURATION = 24 * 60 * 60 * 1000;
	private static final int BUFF_ID = 20664;
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		SkillEngine.getInstance().applyEffectDirectly(BUFF_ID, getOwner(), getOwner(), BUFF_DURATION);
	}

}