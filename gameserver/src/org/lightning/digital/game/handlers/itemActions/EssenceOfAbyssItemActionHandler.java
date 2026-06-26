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
package org.lightning.digital.game.handlers.itemActions;

import org.lightning.digital.game.engines.itemAction.GeneralItemActionHandlers;
import org.lightning.digital.game.engines.itemAction.ItemActionID;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.points.AbyssPointsService;

/**
 * @author WeRn
 *
 */
@ItemActionID(2)
public class EssenceOfAbyssItemActionHandler extends GeneralItemActionHandlers {

	@Override
	public void action(Player player, Item item) {
		super.action(player, item);
		if (player.getInventory().decreaseByItemId(item.getItemId(), 1))
			AbyssPointsService.getInstance().increase(player, 1000000);
		return;
	}
}
