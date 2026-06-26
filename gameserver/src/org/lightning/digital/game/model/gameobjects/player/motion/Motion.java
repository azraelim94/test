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
package org.lightning.digital.game.model.gameobjects.player.motion;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.model.IExpirable;
import org.lightning.digital.game.model.gameobjects.player.Player;


/**
 * @author MrPoke
 *
 */
public class Motion implements IExpirable{
	
	static final Map<Integer, Integer> motionType = new HashMap<Integer, Integer>();
	static{
		motionType.put(1, 1);
		motionType.put(2, 2);
		motionType.put(3, 3);
		motionType.put(4, 4);
		motionType.put(5, 1);
		motionType.put(6, 2);
		motionType.put(7, 3);
		motionType.put(8, 4);
		motionType.put(9, 5);
		motionType.put(10, 5);
		motionType.put(11, 1);
		motionType.put(12, 2);
		motionType.put(13, 3);
		motionType.put(14, 4);
		motionType.put(15, 1);
		motionType.put(16, 2);
		motionType.put(17, 3);
		motionType.put(18, 4);
		motionType.put(19, 5);
		motionType.put(20, 1);
		motionType.put(21, 1);
		motionType.put(22, 1);
		motionType.put(23, 1);
		motionType.put(24, 2);
		motionType.put(25, 4);
		motionType.put(26, 3);
		motionType.put(27, 1);
		motionType.put(28, 2);
		motionType.put(29, 3);
		motionType.put(30, 4);
		motionType.put(31, 5);
		motionType.put(32, 1);
		motionType.put(33, 1);
		motionType.put(34, 1);
		motionType.put(35, 2);
		motionType.put(36, 3);
		motionType.put(37, 4);
		motionType.put(38, 1);
		motionType.put(39, 1);
		motionType.put(40, 1);
		motionType.put(41, 1);
		motionType.put(42, 1);
		motionType.put(43, 4);
		motionType.put(44, 1);
		motionType.put(45, 1);
		motionType.put(46, 1);
		motionType.put(47, 1);
		motionType.put(48, 1);
		motionType.put(49, 4);
		motionType.put(50, 1);
		motionType.put(51, 2);
		motionType.put(52, 3);
		motionType.put(53, 4);

	}
	private int id;
	private int deletionTime = 0;
	private boolean active = false;

	/**
	 * @param id
	 * @param deletionTime
	 */
	public Motion(int id, int deletionTime, boolean isActive) {
		this.id = id;
		this.deletionTime = deletionTime;
		this.active = isActive;
	}

	/**
	 * @return the id
	 */
	public int getId() {
		return id;
	}

	public int getRemainingTime(){
		if (deletionTime == 0)
			return 0;
		return deletionTime-(int)(System.currentTimeMillis()/1000);
	}

	/**
	 * @return the active
	 */
	public boolean isActive() {
		return active;
	}

	/**
	 * @param active the active to set
	 */
	public void setActive(boolean active) {
		this.active = active;
	}

	@Override
	public int getExpireTime() {
		return deletionTime;
	}

	@Override
	public void expireEnd(Player player) {
		player.getMotions().remove(id);
	}

	@Override
	public void expireMessage(Player player, int time) {
	}

	@Override
	public boolean canExpireNow() {
		return true;
	}
}
