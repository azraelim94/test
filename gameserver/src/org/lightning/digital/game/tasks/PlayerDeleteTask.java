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
package org.lightning.digital.game.tasks;

import org.lightning.digital.game.services.player.PlayerDeletingService;
import org.lightning.digital.game.services.player.tasks.PlayerTasksService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class PlayerDeleteTask implements Runnable {

	private static final Logger log = LoggerFactory.getLogger(PlayerDeleteTask.class);
	private int taskId;
	private int playerId;

	public PlayerDeleteTask(int taskId, int playerId) {
		this.taskId = taskId;
		this.playerId = playerId;
	}

	@Override
	public void run() {
		
		PlayerDeletingService.getInstance().delete(playerId);
		PlayerTasksService.getInstance().deleteTask(taskId);
		log.info("[PlayerDeleteTask]: Auto deleting player - " + playerId);
	}
}
