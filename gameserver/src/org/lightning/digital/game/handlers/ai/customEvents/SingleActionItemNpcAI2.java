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
package org.lightning.digital.game.handlers.ai.customEvents;

import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.controllers.observer.ItemUseObserver;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.ActionItemNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_USE_OBJECT;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author cheatkiller
 *
 */
@AIName("singleuseitem")
public class SingleActionItemNpcAI2 extends ActionItemNpcAI2 {
	
	 private AtomicBoolean isBusy = new AtomicBoolean(false);
	 
	 @Override
		protected void handleDialogStart(Player player) {
		 if (!isBusy.getAndSet(true)) {
			 handleUseItemStart(player);
		 }
		 else
			 PacketSendUtility.sendMessage(player, "Используется другим игроком");
	 }
	 
	 protected void handleUseItemStart(final Player player) {
			final int delay = getTalkDelay();
			if (delay > 1) {
				final ItemUseObserver observer = new ItemUseObserver() {

					@Override
					public void abort() {
						player.getController().cancelTask(TaskId.ACTION_ITEM_NPC);
						PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.END_QUESTLOOT, 0, getObjectId()), true);
						PacketSendUtility.sendPacket(player, new SM_USE_OBJECT(player.getObjectId(), getObjectId(), 0, cancelBarAnimation));
						observers.remove(this);
						player.getObserveController().removeObserver(this);
						isBusy.set(false);
					}

				};

				player.getObserveController().addObserver(observer);
				observers.add(observer);
				PacketSendUtility.sendPacket(player, new SM_USE_OBJECT(player.getObjectId(), getObjectId(), getTalkDelay(), startBarAnimation));
				PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.START_QUESTLOOT, 0, getObjectId()), true);
				player.getController().addTask(TaskId.ACTION_ITEM_NPC, ThreadPoolManager.getInstance().schedule(() -> {
					PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.END_QUESTLOOT, 0, getObjectId()), true);
					PacketSendUtility.sendPacket(player, new SM_USE_OBJECT(player.getObjectId(), getObjectId(), getTalkDelay(), cancelBarAnimation));
					player.getObserveController().removeObserver(observer);
					observers.remove(observer);
					handleUseItemFinish(player);
				}, delay));
			}
			else {
				handleUseItemFinish(player);
			}
		}
}
			 
			
		
