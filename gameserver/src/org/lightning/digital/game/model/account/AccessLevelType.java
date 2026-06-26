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
package org.lightning.digital.game.model.account;

/**
 * @author WeRn
 *
 */
public enum AccessLevelType {

	NONE(0, "", "", ""),
	HELPER(1, "\ue00b", "Game Support", "\ue00b"),
	EGM(2, "\ue038E", "Event GM", "\ue038E"),
	GM(3, "\ue036", "GM", "\ue036"),
	HGM(4, "\ue041", "Head GM", "\ue041"),
	ADMIN(5, "\ue03b", "Community Admin", "\ue03b"),
	SADMIN(6, "\ue03b", "Server Admin", "\ue03b"),
	HADMIN(7, "\ue050", "Head Admin", "\ue050"),
	DEVELOPER(8, "\ue042", "Developer", "\ue043");
	
	private int accessLevel;
	private String leftEmoji;
	private String accessName;
	private String rightEmoji;
	
	private AccessLevelType(int accessLevel, String leftEmoji, String accessName, String rightEmoji) {
		this.accessLevel = accessLevel;
		this.leftEmoji = leftEmoji;
		this.accessName = accessName;
		this.rightEmoji = rightEmoji;
	}
	
	public int getAccessLevel() {
		return accessLevel;
	}
	
	public String getLeftEmoji() {
		return leftEmoji;
	}

	public String getAccessName() {
		return accessName;
	}

	public String getRightEmoji() {
		return rightEmoji;
	}
}
