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
package org.lightning.digital.game.services.custom;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerEventRatingDAO;
import org.lightning.digital.game.engines.events.models.EventRating;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.tasks.LadersUpdateTask;

/**
 * @author WeRn
 *
 */
public class LadersService {
	
	private static LadersService instance = new LadersService();

	public static LadersService getInstance() {
		return instance;
	}

	public LadersService() {
		LoggerManager.info("[LadersService]: load service.", LoggerType.CONSOLE);
	}

	public EventRating createPlayerEventRating(Player player) {
		EventRating rating = new EventRating(player);
		rating.setRatingBgSoloPoint(0);
		rating.setRatingBgGroupPoint(0);
		rating.setRatingOwPoint(0);
		rating.setRatingMixPoint(0);
		rating.setRatingFfaPoint(0);
		return rating;
	}

	public void addNewPlayer(Player player) {
		MySQLDataBaseLoader.get(PlayerEventRatingDAO.class).add(player, createPlayerEventRating(player));
	}

	public void store(Player player) {
		MySQLDataBaseLoader.get(PlayerEventRatingDAO.class).store(player);
	}

	public void onLoginPlayer(Player player) {
		player.getController().addTask(TaskId.EVENT_RATING, ThreadPoolManager.getInstance().scheduleAtFixedRate(new LadersUpdateTask(player), 30* 60 * 1000, 30 * 60 * 1000));
	}

	public void onLogoutPlayer(Player player) {
		store(player);
	}

	public void increaseRatingBgSoloPoint(Player player) {
		int current = player.getEventRating().getRatingBgSoloPoint();
		player.getEventRating().setRatingBgSoloPoint(current + 1);
	}

	public void descreaseRatingBgSoloPoint(Player player) {
		int current = player.getEventRating().getRatingBgSoloPoint();
		player.getEventRating().setRatingBgSoloPoint(current - 1);
	}

	public void increaseRatingBgGroupPoint(Player player) {
		int current = player.getEventRating().getRatingBgGroupPoint();
		player.getEventRating().setRatingBgGroupPoint(current + 1);
	}

	public void descreaseRatingBgGroupPoint(Player player) {
		int current = player.getEventRating().getRatingBgGroupPoint();
		player.getEventRating().setRatingBgGroupPoint(current - 1);
	}

	public void increasesetRatingOwPoint(Player player, int addPoints) {
	    int current = player.getEventRating().getRatingOwPoint();
	    player.getEventRating().setRatingOwPoint(current + addPoints);
	}

	public void descreasesetRatingOwPoint(Player player) {
		int current = player.getEventRating().getRatingOwPoint();
		player.getEventRating().setRatingOwPoint(current - 1);
	}
	
	public void increaseRatingMixPoint(Player player, int addPoints) {
	    int current = player.getEventRating().getRatingMixPoint();
	    player.getEventRating().setRatingMixPoint(current + addPoints);
	}

	public void descreaseRatingMixPoint(Player player) {
		int current = player.getEventRating().getRatingMixPoint();
		player.getEventRating().setRatingMixPoint(current - 1);
	}
	
	public void increaseRatingFfaPoint(Player player, int addPoints) {
	    int current = player.getEventRating().getRatingFfaPoint();
	    player.getEventRating().setRatingFfaPoint(current + addPoints);
	}

	public void descreaseRatingFfaPoint(Player player) {
		int current = player.getEventRating().getRatingFfaPoint();
		player.getEventRating().setRatingFfaPoint(current - 1);
	}


}
