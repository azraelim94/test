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
package org.lightning.digital.game.handlers.ai.instances.engulfedOphidianBridge;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.ActionItemNpcAI2;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author cheatkiller
 *
 */
@AIName("engulfedophidianteleport")
public class TeleportsAI2 extends ActionItemNpcAI2 {
	
	@Override
	protected void handleUseItemFinish(Player player) {
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 1011));
	}
	
	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		if (checkScroll(player)) {
			if (dialogId == DialogAction.SETPRO1.id()) {
				//TP North
				TeleportService2.teleportTo(player, 301210000, 576.3873f, 462.34897f, 618.9187f, (byte) 26);
				player.getInventory().decreaseByItemId(164000279, 1);
			}
			else if (dialogId == DialogAction.SETPRO2.id()) {
				//TP South
				TeleportService2.teleportTo(player, 301210000, 608.5137f, 518.11066f, 591.4151f, (byte) 0);
				player.getInventory().decreaseByItemId(164000279, 1);
			}
		}
		else {
			NpcShoutsService.getInstance().sendMsg(getOwner(), 1402004);
		}
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 0));
		return true;
	}
	
	private boolean checkScroll(Player player) {
		Item key = player.getInventory().getFirstItemByItemId(164000279);
		if (key != null && key.getItemCount() >= 1) {
			return true;
		}
		return false;
	}
}

