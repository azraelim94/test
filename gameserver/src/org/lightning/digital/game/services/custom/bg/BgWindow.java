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
package org.lightning.digital.game.services.custom.bg;


/**
 * @author ViAl
 *
 */
public enum BgWindow {

	REGISTER_WINDOW(0),
	WAITING_WINDOW(1),
	CANCEL_LOOKING(2),
	PASS_WINDOW(3),
	CONFIRM_WINDOW(4),
	AFTER_CLICK_ENTER(5),
	ENTRY_ICON(6),
	FAILED_WINDOW(7),
	ON_LOGIN(8);

	private int windowId;
	
	private BgWindow(int id) {
		this.windowId = id;
	}
	
	public int getId() {
		return windowId;
	}
}
