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
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Future;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerTasksDAO;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.tasks.PlayerDeleteTask;
import org.lightning.digital.game.utils.idfactory.IDFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class PlayerTasksService {

	private static final Logger log = LoggerFactory.getLogger(PlayerTasksService.class);
	private static final PlayerTasksService instance = new PlayerTasksService();
	private Map<Integer, PlayerTask> tasks = new HashMap<>();
	
	public PlayerTasksService() {
		log.info("[PlayerTasksService]: load service.");
		MySQLDataBaseLoader.get(PlayerTasksDAO.class).loadTasks();
	}
	
	public PlayerTask getTask(int taskId) {
		return tasks.get(taskId);
	}
	
	public Map<Integer, PlayerTask> getTasks(){
		return tasks;
	}
	
	public void loadTask(int taskId, int playerId, TaskType tt, Timestamp start, Timestamp end) {
		if (System.currentTimeMillis() > end.getTime()) {
			MySQLDataBaseLoader.get(PlayerTasksDAO.class).deleteTask(taskId);
		}
		else {
			long delay = end.getTime() - System.currentTimeMillis();
			Future<?> task = null;
			switch(tt) {
				case DELETE:
					task = ThreadPoolManager.getInstance().schedule(new PlayerDeleteTask(taskId, playerId), delay);
					break;
			}
			PlayerTask pt = new PlayerTask(taskId, playerId, tt, start, end, task);
			tasks.put(taskId, pt);
			log.info("[PlayerTasksService]: Load player task - Player: " + playerId + " TaskId: " + taskId + " TaskType: " + tt.toString());
		}
	}
	
	public void createTask(int playerId, TaskType tt, long seconds) {
		Timestamp start = new Timestamp(System.currentTimeMillis());
		Timestamp end = new Timestamp(System.currentTimeMillis() + (seconds * 1000));
		int taskId = IDFactory.getInstance().nextId();
		Future<?> task = null;
		switch(tt) {
			case DELETE:
				task = ThreadPoolManager.getInstance().schedule(new PlayerDeleteTask(taskId, playerId), seconds * 1000);
				break;
		}
		PlayerTask pt = new PlayerTask(taskId, playerId, tt, start, end, task);
		tasks.put(taskId, pt);
		MySQLDataBaseLoader.get(PlayerTasksDAO.class).createTask(pt);
		log.info("[PlayerTasksService]: Create new player task - Player: " + playerId + " TaskId: " + taskId + " TaskType: " + tt.toString());
	}
	
	public void deleteTask(int taskId) {
		if (tasks.containsKey(taskId)) {
			tasks.get(taskId).cancelTask();
			MySQLDataBaseLoader.get(PlayerTasksDAO.class).deleteTask(taskId);
			tasks.remove(taskId);
		}
	}
	
	public static PlayerTasksService getInstance() {
		return instance;
	}	
}
