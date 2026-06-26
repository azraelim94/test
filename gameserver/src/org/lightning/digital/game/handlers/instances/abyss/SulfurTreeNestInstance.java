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
package org.lightning.digital.game.handlers.instances.abyss;

import static org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_START_IDABRE;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.lightning.digital.game.engines.instance.handler.GeneralInstanceHandler;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.flyring.FlyRing;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.flyring.FlyRingTemplate;
import org.lightning.digital.game.model.utils3d.Point3D;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 *
 * @author xTz
 */
@InstanceID(300060000)
public class SulfurTreeNestInstance extends GeneralInstanceHandler {

	private AtomicLong startTime = new AtomicLong();
	private boolean isInstanceDestroyed = false;
	private Race instanceRace;

	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		spawnRings();
	}

	private void spawnRings() {
		FlyRing f1 = new FlyRing(new FlyRingTemplate("SULFUR_1", mapId,
				new Point3D(462.9394, 380.34888, 168.97256),
				new Point3D(462.9394, 380.34888, 174.97256),
				new Point3D(468.9229, 380.7933, 168.97256), 6), instanceId);
		f1.spawn();
	}

	@Override
	public boolean onPassFlyingRing(Player player, String flyingRing) {
		if (flyingRing.equals("SULFUR_1")) {
			if (startTime.compareAndSet(0, System.currentTimeMillis())) {
				PacketSendUtility.sendPacket(player, STR_MSG_INSTANCE_START_IDABRE);
				PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, 900));
				ThreadPoolManager.getInstance().schedule(() -> {
					despawnNpcs(getNpcs(214804));
					despawnNpcs(getNpcs(700463));
					despawnNpcs(getNpcs(700462));
					despawnNpcs(getNpcs(700464));
					despawnNpcs(getNpcs(701485));
					despawnNpcs(getNpcs(701480));
				}, 900000);
			}
		}
		return false;
	}

	@Override
	public void onEnterInstance(Player player) {
		long start = startTime.get();
		if (start > 0) {
			long time = System.currentTimeMillis() - start;
			if (time < 900000) {
				PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, 900 - (int) time / 1000));
			}
		}
                
                if (instanceRace == null) {
                    instanceRace = player.getRace();
                    spawnGoldChest();
                }
                
	}

	private List<Npc> getNpcs(int npcId) {
		if (!isInstanceDestroyed) {
			return instance.getNpcs(npcId);
		}
		return null;
	}

	private void despawnNpcs(List<Npc> npcs) {
		for (Npc npc : npcs) {
			npc.getController().onDelete();
		}
	}
	
	private void spawnGoldChest() {
		final int chestId = instanceRace.equals(Race.ELYOS) ? 701480 : 701485;
		spawn(chestId, 482.87f, 474.07f, 163.16f, (byte) 90);
	}

	@Override
	public void onInstanceDestroy() {
		isInstanceDestroyed = true;
		startTime.set(0);
	}
}
