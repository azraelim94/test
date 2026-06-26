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
package org.lightning.digital.game.handlers.ai.instances.katalamBattlefields;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.ActionItemNpcAI2;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author Cheatkiller
 *
 */
@AIName("kamarcannons")
public class KamarCannonsAI2 extends ActionItemNpcAI2 {
	
	private Npc flag;
	
	@Override
	protected void handleUseItemFinish(Player player) {
		switch(getOwner().getNpcId()) {
			case 701806:
			case 701902:
				SkillEngine.getInstance().applyEffectDirectly(21409, player, player, 0);
				AI2Actions.deleteOwner(this);
				break;
			case 701808:
			case 701912:
				Item siegePower = player.getInventory().getFirstItemByItemId(164000262);
				if (siegePower != null && siegePower.getItemCount() >= 1) {
					player.getInventory().decreaseByItemId(164000262, 1);
					SkillEngine.getInstance().applyEffectDirectly(player.getRace() == Race.ELYOS ? 21403 : 21404, player, player, 0);
					AI2Actions.deleteOwner(this);
				}
				else
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401854));
				break;
		}
	}
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		int npcId = getOwner().getNpcId();
		if (npcId != 701806 && npcId != 701902)
			flag = (Npc)spawn(npcId == 701808 ? 801961 : 801960, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0);
	}
	
	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		if (flag != null)
			flag.getController().onDelete();
	}
	
	@Override
	protected void handleDied() {
		super.handleDied();
		if (flag != null)
			flag.getController().onDelete();
	}

}
