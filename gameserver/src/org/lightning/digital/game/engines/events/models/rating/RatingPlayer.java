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
package org.lightning.digital.game.engines.events.models.rating;

import java.util.concurrent.atomic.AtomicLong;

import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;

/**
 * @author WeRn
 *
 */
public class RatingPlayer {

	private Player player;
	private String name;
	private AtomicLong points = new AtomicLong(0);
	
	public RatingPlayer(Player player) {
		this.player = player;
		this.name = player.getName();
	}

	public Player getPlayer() {
		return player;
	}

	public void setPlayer(Player player) {
		this.player = player;
	}

	public AtomicLong getPoints() {
		return points;
	}

	public void setPoints(int points) {
		this.points = new AtomicLong(points);
	}
	
	public void increasePoints(int points) {
		this.points.addAndGet(points);
		TranslationService.getInstance().sendColorMessage(player, Color.GYAN,
				"Получено " + points + " очков рейтинга.",
				"Received " + points + " rating points.",
				"收到 " + points + " 点的评级。");
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}