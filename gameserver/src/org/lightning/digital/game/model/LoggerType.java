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
package org.lightning.digital.game.model;

/**
 * @author WeRn
 *
 */
public enum LoggerType {

	CONSOLE(1, "CONSOLE"),
	BAN_ACCOUNT(2, "BAN_ACCOUNT"),
	BAN_IP(3, "BAN_IP"),
	BAN_MAC(4, "BAN_MAC"),
	BAN_HDD(5, "BAN_HDD"),
	EVENT_SYSTEM(6, "EVENT_SYSTEM"),
	HTML_SYSTEM(7, "HTML_SYSTEM"),
	THREAD(8, "THREAD"),
	FLOOD_MANAGER(9, "FLOOD_MANAGER"),
	CLIENT_PACKET(10, "CLIETN_PACKET"),
	CONNECTION(11, "CONNECTION"),
	ABYSS_POINTS(12, "ABYSS_POINTS"),
	GLORY_POINTS(13, "GLORY_POINTS"),
	ANTICHEAT(14, "ANTICHEAT");
	
	private int id;
	private String type;

	private LoggerType(int id, String type) {
		this.id = id;
		this.type = type;
	}

	public int getId() {
		return id;
	}
	
	public String getType() {
		return type;
	}
}
