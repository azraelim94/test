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
package org.lightning.digital.game.handlers.instances;

import org.lightning.digital.game.engines.instance.handler.GeneralInstanceHandler;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 * @author xTz, Tibald
 */
@InstanceID(320130000)
public class AdmaStrongholdInstance extends GeneralInstanceHandler {
    
        @Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		if (Rnd.get(1, 100) > 50) {
			switch(Rnd.get(1, 3)) {
				case 1:
					spawn(205224, 477.5849f, 398.20898f, 187.49918f, (byte) 50);
					break;
				case 2:
					spawn(205224, 347.76538f, 559.4453f, 180.33097f, (byte) 105);
					break;
				case 3:
					spawn(205224, 528.25116f, 555.0943f, 189.49f, (byte) 78);
					break;
			}
		}
	}
}
