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
package org.lightning.digital.game.handlers.ai;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.handler.FollowEventHandler;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.npcshout.NpcShout;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIALOG_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.tasks.DeleteDeliveryManTask;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author -Nemesiss-
 */
@AIName("deliveryman")
public class DeliveryManAI2 extends FollowingNpcAI2 {

	public static int EVENT_SET_CREATOR = 1;
	private static int SERVICE_TIME = 5 * 60 * 1000;
	private static int SPAWN_ACTION_DELAY = 1500;
	private Player owner;
	private Future<?> despawnTask;

	@Override
	protected void handleSpawned() {
		despawnTask = ThreadPoolManager.getInstance().schedule(new DeleteDeliveryManTask(DeliveryManAI2.this), SERVICE_TIME);
		ThreadPoolManager.getInstance().schedule(new DeliveryManSpawnAction(), SPAWN_ACTION_DELAY);
		super.handleSpawned();
	}

	@Override
	protected void handleDespawned() {
		PacketSendUtility.broadcastPacket(getOwner(), new SM_SYSTEM_MESSAGE(true, 390267, getObjectId(), 1, new NpcShout().getParam()));
		owner.setPostman(null);
		super.handleDespawned();
	}

	@Override
	protected void handleDialogStart(Player player) {
		if (player.equals(owner)) {
			PacketSendUtility.sendPacket(player, new SM_DIALOG_WINDOW(getObjectId(), 18));
			//player.getMailbox().sendMailList(true);
		}
	}
	
	@Override
	protected void handleDialogFinish(Player player) {
		super.handleDialogFinish(player);
		if(player.getObjectId() == owner.getObjectId()) {
			AI2Actions.deleteOwner(DeliveryManAI2.this);
			if(despawnTask != null) {
				despawnTask.cancel(false);
			}
		}
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		if (creature == owner)
			FollowEventHandler.creatureMoved(this, creature);
	}

	@Override
	protected void handleCustomEvent(int eventId, Object... args) {
		if (eventId == EVENT_SET_CREATOR)
			owner = (Player) args[0];
	}

	private final class DeliveryManSpawnAction implements Runnable {

		@Override
		public void run() {
			PacketSendUtility.broadcastPacket(getOwner(), new SM_SYSTEM_MESSAGE(true, 390266, getObjectId(), 1, new NpcShout().getParam()));
			handleFollowMe(owner);
			handleCreatureMoved(owner);
		}

	}

}
