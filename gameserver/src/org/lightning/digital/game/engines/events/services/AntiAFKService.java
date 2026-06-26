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
package org.lightning.digital.game.engines.events.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class AntiAFKService {

	private Map<Integer, Long> playersLastActivity;
	private int INACTIVITY_KICKOUT_DELAY_MILLIS = 5 * 60 * 1000;
	private int INACTIVITY_CHECK_INTERVAL_MILLIS = 5 * 60 * 1000;
	private Future<?> checkTask;
	private WorldMapInstance instance;

	public AntiAFKService(int kickoutDelay, int checkInterval, WorldMapInstance instance) {
		this.INACTIVITY_KICKOUT_DELAY_MILLIS = kickoutDelay;
		this.INACTIVITY_CHECK_INTERVAL_MILLIS = checkInterval;
		this.playersLastActivity = new HashMap<>();
		this.instance = instance;
		this.checkTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			checkPlayersActivity();
		}, INACTIVITY_CHECK_INTERVAL_MILLIS, INACTIVITY_CHECK_INTERVAL_MILLIS);
	}

	/**
	 * Stops checking task and clearing all entries.
	 */
	public void onInstanceDestroy() {
		if (this.checkTask != null) {
			this.checkTask.cancel(true);
			this.checkTask = null;
		}
		if (this.playersLastActivity != null) {
			this.playersLastActivity.clear();
			this.playersLastActivity = null;
		}
	}

	public void onEnterInstance(Player player) {
		updateActivity(player.getObjectId());
	}

	public void onHealMember(Player effector, Player effected, int value) {
		updateActivity(effector.getObjectId());
	}

	public void onApplyEffect(Creature effector, Creature effected, int skillId) {
		if (effector instanceof Player)
			updateActivity(effector.getObjectId());
	}

	public void updateActivity(Integer playerId) {
		if (this.playersLastActivity != null)
			this.playersLastActivity.put(playerId, System.currentTimeMillis());
	}

	public void onAttack(Creature attacked, Creature attacker, int damage) {
		if (attacker instanceof Player)
			updateActivity(attacker.getObjectId());
	}

	private void checkPlayersActivity() {
		Long currentTime = System.currentTimeMillis();
		List<Integer> kickedPlayers = new ArrayList<Integer>();
		for (Entry<Integer, Long> e : this.playersLastActivity.entrySet()) {
			int playerId = e.getKey();
			long lastActivity = e.getValue();
			if (currentTime - lastActivity < INACTIVITY_KICKOUT_DELAY_MILLIS)
				continue;
			else {
				kickedPlayers.add(playerId);
			}
		}
		for (Integer playerId : kickedPlayers) {
			playersLastActivity.remove(playerId);
			Player player = instance.getPlayer(playerId);
			if (player != null) {
				WorldActionService.getInstance().onAFK(player);
				instance.getEventHandler().onAFK(player);
			}
		}
		kickedPlayers.clear();
		kickedPlayers = null;
	}
}
