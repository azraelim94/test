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
package org.lightning.digital.game.configs.main;

import com.aionemu.commons.configuration.Property;

/**
 * @author WeRn
 *
 */
public class AnticheatConfig {

	@Property(key = "gameserver.anticheat.enable", defaultValue = "true")
	public static boolean ANTICHEAT_ENABLE;
	
	@Property(key = "gameserver.anticheat.ban.enable", defaultValue = "true")
	public static boolean ANTICHEAT_BAN_ENABLE;
	
	@Property(key = "gameserver.anticheat.max.attack.warn", defaultValue = "5")
	public static int MAX_ATTACK_MODE_WARN;
	
	@Property(key = "gameserver.anticheat.attack.time.diff", defaultValue = "685")
	public static int ATTACK_TIME_DIFF;
	
	@Property(key = "gameserver.anticheat.max.attack.ban", defaultValue = "3")
	public static int MAX_ATTACK_MODE_BAN;
}
