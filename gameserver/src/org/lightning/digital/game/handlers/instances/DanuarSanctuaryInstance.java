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

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.instance.handler.GeneralInstanceHandler;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.StaticDoor;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Ritsu, Tibald
 *
 */
@InstanceID(301380000)
public class DanuarSanctuaryInstance extends GeneralInstanceHandler {

	private Map<Integer, StaticDoor> doors;
        private Race instanceRace;
        private final AtomicBoolean isSpawned = new AtomicBoolean(false);

        @Override
        public void onEnterInstance(final Player player) {
            if (isSpawned.compareAndSet(false, true)) {
                if (instanceRace == null) {
                    instanceRace = player.getRace();
                }
                if (instanceRace == Race.ELYOS) {
                    spawn(804862, 402.55734f, 1169.1189f, 55.25444f, (byte) 33);
                } else {
                    spawn(804863, 375.02567f, 1168.3021f, 55.298107f, (byte) 33);
                }
                int rnd = Rnd.get(3);
                    int boss;
                    switch (rnd) {
                        case 0:
                            boss = 235624;
                            break;
                        case 1:
                            boss = 235625;
                            break;
                        case 2:
                            boss = 235626;
                            break;
                        default:
                            boss = 235624;
                    }
                    spawn(boss, 1056.5226f, 693.71094f, 282.0391f, (byte) 31);
            }
           
        }
        
	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		super.onInstanceCreate(instance);
		doors = instance.getDoors();
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		switch (npc.getNpcId()) {
			case 233187:
                            spawn(233087, 906.4945f, 861.5854f, 280.5441f, (byte) 73, 1699);
                            break;
			case 235624:
			case 235625:
			case 235626:
                            spawn(701876, 1072.3127f, 683.08319f, 282.0391f, (byte) 60);
                            break;
		}
	}

	@Override
	public void handleUseItemFinish(Player player, final Npc npc) {
		switch (npc.getNpcId()) {
			case 730864:
				for (Npc door : instance.getNpcs(233142)){
					if (door.getSpawn().getStaticId()== 7) {
                                        door.getController().onDelete();
                                        return;
                                        }
                                   }
				sendMsg(1401937);
				break;
			case 730863:
				for (Npc door : instance.getNpcs(233142)){
					if (door.getSpawn().getStaticId()== 1820) {
                                        door.getController().onDelete();
                                        return;
                                        }
                                   }
				sendMsg(1401937);
				break;
                        case 832906:
                                TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 1029.6799f, 358.77798f, 298.84543f, (byte) 35);
                                break;
                        case 832907:
                                TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 1002.48157f, 1371.8566f, 337.94324f, (byte) 101);
                                break;   
                        case 832908:
                                TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 842.85846f, 997.07086f, 300.14035f, (byte) 109);
                                break;
                        case 701876:
                                if (instanceRace == Race.ELYOS) {
                                    TeleportService2.teleportTo(player, 210070000, 2099.5354f, 2279.7983f, 294.625f, (byte) 109);
                                } else {
                                    TeleportService2.teleportTo(player, 220080000, 1670.4352f, 562.0501f, 257.97012f, (byte) 109);
                                }
                                break;
		}
	}

	@Override
	public void onInstanceDestroy() {
		doors.clear();
	}

	@Override
	public boolean onDie(final Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0,
				player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);

		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
		return true;
	}

}