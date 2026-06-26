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
 */
public class RewardsConfig {

	@Property(key = "gameserver.events.rewards.bonus.enabled", defaultValue = "false")
	public static boolean ENABLE_EVENT_BONUS;
	
	@Property(key = "gameserver.premium.events.rewards.bonus.enabled", defaultValue = "false")
	public static boolean ENABLE_PREMONIUM_EVENT_BONUS;
	
	@Property(key = "gameserver.events.rewards.bonus.rate", defaultValue = "1.0")
	public static float RATE_EVENT_BONUS;
	
	@Property(key = "gameserver.premium.events.rewards.bonus.rate", defaultValue = "1.0")
	public static float RATE_PREMONIUM_EVENT_BONUS;
}
