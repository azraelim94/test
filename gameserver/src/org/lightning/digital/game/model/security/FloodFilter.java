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
package org.lightning.digital.game.model.security;

/**
 * @author WeRn
 *
 */
public class FloodFilter {

	private final int warnLimit;
	private final int rejectLimit;
	private final int tickLimit;

	public FloodFilter(int warnLimit, int rejectLimit, int tickLimit) {
		this.warnLimit = warnLimit;
		this.rejectLimit = rejectLimit;
		this.tickLimit = tickLimit;
	}

	public int getRejectLimit() {
		return rejectLimit;
	}

	public int getTickLimit() {
		return tickLimit;
	}

	public int getWarnLimit() {
		return warnLimit;
	}
}
