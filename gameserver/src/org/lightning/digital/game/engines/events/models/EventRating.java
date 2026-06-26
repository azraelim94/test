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
package org.lightning.digital.game.engines.events.models;

import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author WeRn
 *
 */
public class EventRating {

	private Player player;
	private int ratingBgSoloPoint;
	private int ratingBgGroupPoint;
	private int ratingOwPoint;
	private int ratingMixPoint;
	private int ratingFfaPoint;

	public EventRating(Player player) {
		this.player = player;
	}

	public Player getPlayer() {
		return player;
	}

	public void setPlayer(Player player) {
		this.player = player;
	}

	public int getRatingBgSoloPoint() {
		return ratingBgSoloPoint;
	}

	public void setRatingBgSoloPoint(int ratingBgSoloPoint) {
		this.ratingBgSoloPoint = ratingBgSoloPoint;
	}

	public int getRatingBgGroupPoint() {
		return ratingBgGroupPoint;
	}

	public void setRatingBgGroupPoint(int ratingBgGroupPoint) {
		this.ratingBgGroupPoint = ratingBgGroupPoint;
	}

	public int getRatingOwPoint() {
		return ratingOwPoint;
	}

	public void setRatingOwPoint(int ratingOwPoint) {
		this.ratingOwPoint = ratingOwPoint;
	}

	public int getRatingMixPoint() {
		return ratingMixPoint;
	}

	public void setRatingMixPoint(int ratingMixPoint) {
		this.ratingMixPoint = ratingMixPoint;
	}

	public int getRatingFfaPoint() {
		return ratingFfaPoint;
	}

	public void setRatingFfaPoint(int ratingFfaPoint) {
		this.ratingFfaPoint = ratingFfaPoint;
	}

}
