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
package org.lightning.digital.game.services.player.tasks;

import java.sql.Timestamp;
import java.util.concurrent.Future;

/**
 * @author WeRn
 *
 */
public class PlayerTask {

	private int id;
	private int playerId;
	private TaskType taskType;
	private Timestamp startTime;
	private Timestamp endTIme;
	private Future<?> task;
	
	public PlayerTask(int id, int playerId, TaskType taskType, Timestamp startTime, Timestamp endTime, Future<?> task) {
		this.id = id;
		this.playerId = playerId;
		this.taskType = taskType;
		this.startTime = startTime;
		this.endTIme = endTime;
		this.task = task;
	}
	
	public int getId() {
		return id;
	}

	public int getPlayerId() {
		return playerId;
	}

	public TaskType getTaskType() {
		return taskType;
	}

	public Timestamp getStartTime() {
		return startTime;
	}

	public Timestamp getEndTIme() {
		return endTIme;
	}

	public Future<?> getTask() {
		return task;
	}
	
	public void cancelTask() {
		if (task != null) {
			task.cancel(true);
			task = null;
		}
	}
}
