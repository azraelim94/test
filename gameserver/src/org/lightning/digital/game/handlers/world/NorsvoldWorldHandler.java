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
package org.lightning.digital.game.handlers.world;

import org.lightning.digital.game.engines.world.GeneralWorldHandler;
import org.lightning.digital.game.engines.world.WorldID;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.OpenWorldService;
import org.lightning.digital.game.world.WorldMap;

/**
 * @author WeRn
 *
 */
@WorldID(220110000)
public class NorsvoldWorldHandler extends GeneralWorldHandler {
	
	@Override
	public void onWorldCreate(WorldMap map) {
		super.onWorldCreate(map);
		OpenWorldService.getInstance().onCreateWorld(map);
	}
	
	@Override
	public void onEnterWorld(Player player) {
		super.onEnterWorld(player);
	}
}
