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
public class CooldownConfig {

	@Property(key = "cooldown.events.remove.cron.enable", defaultValue = "true")
	public static boolean REMOVE_COOLDOWN_CRON_ENABLE;
	
	@Property(key = "cooldown.events.remove.cron.time", defaultValue = "0 0 9 * * ?")
	public static String REMOVE_COOLDOWN_CRON;
}
