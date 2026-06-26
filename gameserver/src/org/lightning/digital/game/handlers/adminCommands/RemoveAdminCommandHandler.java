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
package org.lightning.digital.game.handlers.adminCommands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.Util;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
@AdminCommandName("remove")
public class RemoveAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if (params.length < 2) {
			onFail(player, null);
			return;
		}

		int itemId = 0;
		long itemCount = 1;
		byte itemCountIndex = 2;
		Player target = World.getInstance().findPlayer(Util.convertName(params[0]));
		if (target == null) {
			onFail(player, "Player isn't online.");
			return;
		}

		String itemString = params[1];
		if (itemString.equals("[item:") && params.length >= 2) {
			// some item links have space before their ID
			itemString += params[2];
			if (params.length > 3) {
				itemCountIndex = 3;
			}
		}
		try {
			if (params.length > 2 && (itemCountIndex < params.length)) {
				// count parameter was passed
				itemCount = Long.parseLong(params[itemCountIndex]);
			}

			Pattern id = Pattern.compile("(?:\\[item:)??(\\d{9})");
			Matcher result = id.matcher(itemString);
			if (result.find()) {
				itemId = Integer.parseInt(result.group(1));
			}

		} catch (NumberFormatException e) {
			onFail(player, "Invalid number parameter passed.");
			return;
		}

		if (itemId > 0) {
			if (itemCount > 0) {
				Storage bag = target.getInventory();
				long bagItemCount = bag.getItemCountByItemId(itemId);
				if (bagItemCount >= 1) {
					if (itemCount <= bagItemCount) {
						bag.decreaseByItemId(itemId, itemCount);
						PacketSendUtility.sendMessage(player, "Successfully removed " + itemCount + "x [item:" + itemId
								+ "] from " + target.getName() + "'s inventory.");
						PacketSendUtility.sendMessage(target,
								"Admin removed " + itemCount + "x [item:" + itemId + "] from your inventory.");
					} else {
						onFail(player, "Player only has " + bagItemCount + " of this item.");
					}
				} else {
					onFail(player, "Player doesn't have that item.");
				}
			} else {
				onFail(player, "Invalid item count.");
			}
		} else {
			onFail(player, "Invalid item ID.");
		}
	}

	private void onFail(Player player, String message) {
		if (message != null && !message.isEmpty()) {
			PacketSendUtility.sendMessage(player, message);
		}
		PacketSendUtility.sendMessage(player, "Syntax: //remove <player> <item ID|item @link> [quantity]");
	}

}
