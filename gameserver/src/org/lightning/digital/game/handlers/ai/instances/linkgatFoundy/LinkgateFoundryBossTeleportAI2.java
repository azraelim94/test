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
package org.lightning.digital.game.handlers.ai.instances.linkgatFoundy;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.ActionItemNpcAI2;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author Cheatkiller
 *
 */
@AIName("linkgateFoundryBossTeleport")
public class LinkgateFoundryBossTeleportAI2 extends ActionItemNpcAI2 {


	@Override
	protected void handleUseItemFinish(Player player) {
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 1011));
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		switchWay(player, dialogId);
		return true;
	}
	
	private void switchWay(Player player, int dialogId) {
		switch (DialogAction.getActionByDialogId(dialogId)) {
			case SELECT_BOSS_LEVEL2:
				checkKeys(player, 1);
				break;
			case SELECT_BOSS_LEVEL3:
				checkKeys(player, 5);
				break;
			case SELECT_BOSS_LEVEL4:
				checkKeys(player, 7);
				break;
		}
	}
	
	private void checkKeys(Player player, long keyCount) {
		Item keys = player.getInventory().getFirstItemByItemId(185000196);
		int bossId = 0;
		int msg = 0;
		if (keys != null && keys.getItemCount() >= keyCount) {
			if (keyCount == 1) {
				bossId = 234990;
				msg = 1402440;
				spawn(player.getRace() == Race.ELYOS ? 855087 : 855088, 226.76f, 256.7708f, 312.577f, (byte) 0);
			}
			else if (keyCount == 5) {
				bossId = 234542;
				msg = 1402441;
				spawn(player.getRace() == Race.ELYOS ? 855087 : 855088, 226.76f, 256.7708f, 312.577f, (byte) 0);
			}
			else if (keyCount == 7) {
				bossId = 234991;
				msg = 1402442;
			}
			player.getInventory().decreaseByItemId(185000196, keys.getItemCount());
			spawn(bossId, 252.2439f, 259.3866f, 312.3536f, (byte) 41);
			spawn(702592, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0, 51);
			getOwner().getPosition().getWorldMapInstance().getNpc(233898).getController().onDelete();
			TeleportService2.teleportTo(player, 301270000, 211.32f, 260, 314, (byte) 0, TeleportAnimation.BEAM_ANIMATION);
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 0));
			NpcShoutsService.getInstance().sendMsg(getOwner(), msg, getObjectId(), 0, 0);
			AI2Actions.deleteOwner(this);
		}
		else {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 27));
		}
	}
}