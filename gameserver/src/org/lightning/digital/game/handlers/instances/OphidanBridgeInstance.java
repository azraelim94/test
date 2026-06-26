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
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author Cheatkiller, Tibald, Luzien
 *
 */
@InstanceID(300590000)
public class OphidanBridgeInstance extends GeneralInstanceHandler {

    private Map<Integer, StaticDoor> doors;
    private Race instanceRace;
    private final AtomicBoolean isSpawned = new AtomicBoolean(false);

    @Override
    public void onInstanceDestroy() {
        doors.clear();
    }

    @Override
    public void onEnterInstance(final Player player) {
        if (isSpawned.compareAndSet(false, true)) {
            if (instanceRace == null) {
                instanceRace = player.getRace();
            }
            int infiltrator = instanceRace == Race.ELYOS ? 801763 : 801765;
            spawn(infiltrator, 739.8924f, 536.3952f, 574.8705f, (byte) 15);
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
            case 235772:
                sendMsg(1401904);
                checkDeadAllGuards();
                break;
            case 235773:
                sendMsg(1401905);
                checkDeadAllGuards();
                break;
            case 235774:
                sendMsg(1401906);
                checkDeadAllGuards();
                break;
            case 235775:
                sendMsg(1401907);
                checkDeadAllGuards();
                break;
        }
    }

    private boolean checkDeadAllGuards() {
	  Npc gen1 = getNpc(235772);
	  Npc gen2 = getNpc(235773);
	  Npc gen3 = getNpc(235774);
	  Npc gen4 = getNpc(235775);
	  if (isDead(gen1) && isDead(gen2) && isDead(gen3) && isDead(gen4)) {
			spawn(701644, 436.99045f, 496.55634f, 605.95203f, (byte) 2);// Bridge Control
		 return true;
	  }
	  return false;
   }

    private void despawnNpc(int npcId) {
		Npc npc = getNpc(npcId);
		if (npc != null) {
			npc.getController().onDelete();
		}
	}
    
    private boolean isDead(Npc npc) {
        return (npc == null || npc.getLifeStats().isAlreadyDead());
    }

    @Override
    public void handleUseItemFinish(Player player, Npc npc) {
        switch (npc.getNpcId()) {
            case 701644:
                despawnNpc(701644);
                spawn(731544, 436.99045f, 496.55634f, 605.95203f, (byte) 2);// Control Center Corridor
                break;
        }
    }

    @Override
    public boolean onDie(final Player player, Creature lastAttacker) {
        PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0, player.equals(lastAttacker) ? 0
                : lastAttacker.getObjectId()), true);

        PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
        return true;
    }

}
