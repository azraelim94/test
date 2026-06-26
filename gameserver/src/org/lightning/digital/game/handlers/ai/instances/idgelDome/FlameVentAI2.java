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
package org.lightning.digital.game.handlers.ai.instances.idgelDome;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.ActionItemNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 *
 * @author Ritsu
 */
@AIName("flame_vent")
public class FlameVentAI2 extends ActionItemNpcAI2 {

	@Override
	protected void handleUseItemFinish(Player player) {
		if (getOwner().getNpcId() == 802548) {
			Npc repelling1 = (Npc) spawn(855010, 234.4599f, 194.21619f, 79.589996f, (byte) 119);
			Npc fx1 = (Npc) spawn(702405, 232.19067f, 185.85762f, 80.199997f, (byte) 75);
			Npc fx2 = (Npc) spawn(702405, 238.54938f, 200.84813f, 80f, (byte) 15);
			getOwner().getController().die();
			World.getInstance().doOnAllPlayers((Player) -> {
				PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(1402368)); // Msg Asmodians are trapped
			});
			ThreadPoolManager.getInstance().schedule(() -> {
				repelling1.getController().delete();
				fx1.getController().delete();
				fx2.getController().delete();
			}, 60000);
		} else if (getOwner().getNpcId() == 802549) {
			Npc repelling2 = (Npc) spawn(855010, 294.62436f, 324.11783f, 79.790443f, (byte) 119);
			Npc fx3 = (Npc) spawn(702405, 290.67102f, 317.26324f, 80.099998f, (byte) 75);
			Npc fx4 = (Npc) spawn(702405, 297.08356f, 332.35382f, 80.099998f, (byte) 15);
			getOwner().getController().die();
			World.getInstance().doOnAllPlayers((Player) -> {
				PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(1402369)); // Msg Elyos are trapped
			});
			ThreadPoolManager.getInstance().schedule(() -> {
				repelling2.getController().delete();
				fx3.getController().delete();
				fx4.getController().delete();
			}, 60000);
		}
	}
}
