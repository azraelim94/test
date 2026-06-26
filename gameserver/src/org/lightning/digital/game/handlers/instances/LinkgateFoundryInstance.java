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
package org.lightning.digital.game.handlers.instances;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.instance.handler.GeneralInstanceHandler;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Cheatkiller
 *
 */
@InstanceID(301270000)
public class LinkgateFoundryInstance extends GeneralInstanceHandler {

	private Future<?> timeCheckTask;
	private byte timeInMin = -1;
	private byte secretLabEntranceCount = 0;

	@Override
	public void onEnterInstance(Player player) {
		spawn(player.getRace() == Race.ELYOS ? 206361 : 206362, 348.00464f, 252.13882f, 311.36136f, (byte) 10);
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		Player player = npc.getAggroList().getMostPlayerDamage();
		switch (npc.getNpcId()) {
		case 234990:
		case 234991:
			spawn(player.getRace() == Race.ELYOS ? 702338 : 702389, 246.74345f, 258.35843f, 312.32327f, (byte) 10);
			break;
		}
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		switch (npc.getNpcId()) {
		case 804578:
			sendMsg(1402453); // 20 min
			startTimeCheck();
		case 234193:
			npc.getController().die();
			break;
		case 804629:
			TeleportService2.teleportTo(player, 301270000, 228.37f, 262.7f, 313, (byte) 120);
			break;
		case 702592:
			TeleportService2.teleportTo(player, 301270000, 211.32f, 260, 314, (byte) 0,
					TeleportAnimation.BEAM_ANIMATION);
			break;
		case 702590:
			TeleportService2.teleportTo(player, 301270000, 257.11f, 323, 271, (byte) 60,
					TeleportAnimation.BEAM_ANIMATION);
			npc.getController().onDelete();
			secretLabEntranceCount++;
			if (secretLabEntranceCount < 3) {
				spawn(234992, 244.1839f, 322.5356f, 270.9474f, (byte) 0);
			} else
				sendMsg(1402603);
			break;
		}
	}

	private void startTimeCheck() {
		timeCheckTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			timeInMin++;
			switch (timeInMin) {
			case 5:
				sendMsg(1402453); // 15 min
				break;
			case 10:
				sendMsg(1402454); // 10 min
				break;
			case 15:
				sendMsg(1402455); // 5 min
				break;
			case 17:
				sendMsg(1402456); // 3 min
				break;
			case 19:
				sendMsg(1402457); // 1 min
				break;
			case 20:
				sendMsg(1402461);
				for (Npc npc : instance.getNpcs()) {
					if (npc.getNpcId() != 233898 && npc.getNpcId() != 702339) {
						npc.getController().onDelete();
					}
				}
				if (timeCheckTask != null && !timeCheckTask.isDone()) {
					timeCheckTask.cancel(true);
				}
			}
		}, 0, 60000);
	}

	@Override
	public void onEnterZone(Player player, ZoneInstance zone) {
		if (zone.getAreaTemplate().getZoneName() == ZoneName.get("IDLDF4RE_01_ITEMUSEAREA_BOSS")) {
			if (timeCheckTask != null && !timeCheckTask.isDone()) {
				timeCheckTask.cancel(true);
			}
		}
	}

	@Override
	public boolean onDie(final Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0,
				player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);

		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
		return true;
	}

	@Override
	public void onInstanceDestroy() {
		if (timeCheckTask != null && !timeCheckTask.isDone()) {
			timeCheckTask.cancel(true);
		}
	}
}
