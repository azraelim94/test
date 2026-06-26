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
package org.lightning.digital.game.services.custom.report;


/**
 * @author Alexey
 *
 */
public enum ReportReason {

	CHEAT(1),
	HARASSMENT(2),
	COLLUSION(3),
	OTHER(4);
	
	private int id;
	
	private ReportReason(int id) {
		this.id = id;
	}
	
	public int getId() {
		return id;
	}
	
	public static ReportReason getById(int id) {
		for(ReportReason rr : values())
			if(rr.getId() == id)
				return rr;
		return null;
	}
}
