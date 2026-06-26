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
public enum ReportAction {

	REPORT(1),
	BAN_ACCOUNT(2),
	BAN_CHAT(3);
	
	private int id;
	
	private ReportAction(int id) {
		this.id = id;
	}
	
	public int getId() {
		return id;
	}
	
	public static ReportAction getById(int id) {
		for(ReportAction rr : values())
			if(rr.getId() == id)
				return rr;
		return null;
	}
}
