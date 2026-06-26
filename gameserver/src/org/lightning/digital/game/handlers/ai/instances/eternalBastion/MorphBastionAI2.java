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
package org.lightning.digital.game.handlers.ai.instances.eternalBastion;

import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.GeneralNpcAI2;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_FORCED_MOVE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
@AIName("morph_bastion")
public class MorphBastionAI2 extends GeneralNpcAI2 {

	private AtomicBoolean canUse = new AtomicBoolean(true);

	@Override
	protected void handleDialogStart(Player player) {
		PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getOwner().getObjectId(), 10));
	}

	@Override
	public boolean onDialogSelect(Player player, int dialogId, int questId, int extendedRewardIndex) {
		switch (getNpcId()) {
			case 701596: // Eternal Bastion Defence L
			case 701597: // Eternal Bastion Defence L
			case 701598: // Eternal Bastion Defence L
			case 701599: // Eternal Bastion Defence L
			case 701600: // Eternal Bastion Defence L
			case 701601: // Eternal Bastion Defence L
			case 701602: // Eternal Bastion Defence L
			case 701603: // Eternal Bastion Defence L
			case 701604: // Eternal Bastion Defence L
			case 701605: // Eternal Bastion Defence L
			case 701606: // Eternal Bastion Defence L
			case 701607: // Eternal Bastion Defence L
			case 701608: // Eternal Bastion Defence L
			case 701609: // Eternal Bastion Defence L
			case 701610: // Eternal Bastion Defence L
			case 701611: // Eternal Bastion Defence D
			case 701612: // Eternal Bastion Defence D
			case 701614: // Eternal Bastion Defence D
			case 701615: // Eternal Bastion Defence D
			case 701616: // Eternal Bastion Defence D
			case 701617: // Eternal Bastion Defence D
			case 701618: // Eternal Bastion Defence D
			case 701619: // Eternal Bastion Defence D
			case 701620: // Eternal Bastion Defence D
			case 701621: // Eternal Bastion Defence D
			case 701622: // Eternal Bastion Defence D
			case 701623: // Eternal Bastion Defence D
				if (dialogId == 10000) {
					if (player.getInventory().decreaseByItemId(185000136, 1)) {
						if (canUse.compareAndSet(true, false)) {
							
							int morphSkill = 0;
							int time = new Effect().getDuration();
							switch (player.getRace()) {
								case ASMODIANS:
									morphSkill = 21061;
									break;
								case ELYOS:
									morphSkill = 21060;
									break;
							}
							SkillEngine.getInstance().getSkill(getOwner(), morphSkill, time, player).useNoAnimationSkill();
							World.getInstance().updatePosition(player, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) getOwner().getHeading());
							PacketSendUtility.broadcastPacketAndReceive(player, new SM_FORCED_MOVE(player, player));
							TranslationService.getInstance().sendMessage(player, "Вы управляете заряженной водной пушкой.");
							AI2Actions.deleteOwner(this);
						}
						else {
							TranslationService.getInstance().sendMessage(player, "Нет генератора гаубицы. Управление невозможно."); 
							PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 0, 0));
						}
					}
				}
				else {
					PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), dialogId, questId));
				}
				break;
			case 701624: // Eternal Bastion Tank
				if (dialogId == 10000) {
					if (player.getInventory().decreaseByItemId(185000137, 1)) {
						if (canUse.compareAndSet(true, false)) {
							int time = new Effect().getDuration();
							SkillEngine.getInstance().getSkill(getOwner(), 21141, time, player).useNoAnimationSkill();
							World.getInstance().updatePosition(player, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) getOwner().getHeading());
							PacketSendUtility.broadcastPacketAndReceive(player, new SM_FORCED_MOVE(player, player));
						}
						TranslationService.getInstance().sendMessage(player, "Вы управляете заряженной боевой повозкой Бритры.");
						AI2Actions.deleteOwner(this);
					}
					else {
						TranslationService.getInstance().sendMessage(player, "Нет ключа от осадного орудия. Управление невозможно.");
						PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 0, 0));
					}
				}
				else {
					PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), dialogId, questId));
				}
				break;
		}
		return true;
	}
}
