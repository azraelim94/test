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
package org.lightning.digital.game.configs.main;

import com.aionemu.commons.configuration.Property;

/**
 * @author WeRn
 */
public class PlayerConfig {

	/**
	 * Displaying 2 races when searching for characters
	 */
	@Property(key = "gameserver.player.search.all.races", defaultValue = "false")
	public static boolean PLAYER_SEARCH_ALL_RACES;
	
	/**
	 * Maximum number of displayed players in the search
	 */
	@Property(key = "gameserver.player.search.max.amount", defaultValue = "104")
	public static int PLAYER_SEARCH_MAX_AMOUNT;
	
	/**
	 * Minimum character level for using character search
	 */
	@Property(key = "gameserver.player.search.min.level", defaultValue = "10")
	public static int PLAYER_SEARCH_MIN_LEVEL;
	
	/**
	 * Deleting system enable
	 */
	@Property(key = "gameserver.player.deleting.enable", defaultValue = "false")
	public static boolean DELETING_PLAYRS_ENABLE;
	
	/**
	 * Player privatestore enable
	 */
	@Property(key = "gameserver.player.privatestore.enable", defaultValue = "true")
	public static boolean PLAYER_PRIVATESTORE_ENABLE;
	
	/**
	 * Player send mail enable
	 */
	@Property(key = "gameserver.player.send.mail.enable", defaultValue = "false")
	public static boolean SEND_MAIL_ENABLE;
	
	/**
	 * Disable the binding of race to the character
	 */
	@Property(key = "gameserver.player.race.validate.off.enable", defaultValue = "false")
	public static boolean PLAYER_RACE_VALIDATE_OFF_ENABLE;
}


