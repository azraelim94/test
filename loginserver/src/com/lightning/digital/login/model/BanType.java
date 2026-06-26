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
package com.lightning.digital.login.model;

/**
 * @author WeRn
 *
 */
public enum BanType {

	NONE(0),
	ACCOUNT_BAN(1),
	ACCOUNT_UNBAN(2),
	IP_BAN(3),
	IP_UNBAN(4),
	MAC_BAN(5),
	MAC_UNBAN(6),
	HDD_BAN(7),
	HDD_UNBAN(8),
	CHAR_BAN(9),
	CHAR_UNBAN(10);
	
	private int id;

	private BanType(int id) {
		this.id = id;
	}

	public int getId() {
		return id;
	}
	
	public static BanType getBanType(int id) {
		for (BanType bt : values()) {
			if (bt.getId() == id)
				return bt;
		}
		return NONE;
	}
}
