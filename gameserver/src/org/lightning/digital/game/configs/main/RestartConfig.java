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
public class RestartConfig {

	@Property(key = "gameserver.restart.service.enabled", defaultValue = "true")
	public static boolean ENABLED_SERVICE;
	
	@Property(key = "gameserver.restart.service.notice.time", defaultValue = "0 30 5 * * ?")
	public static String CRON_NOTICE_RESTART;

	@Property(key = "gameserver.restart.service.time", defaultValue = "0 56 5 * * ?")
	public static String CRON_RESTART;
	
	@Property(key = "gameserver.restart.service.duration", defaultValue = "120")
	public static int DURATION_RESTART;

	@Property(key = "gameserver.restart.service.notice.interval", defaultValue = "5")
	public static int NOTICE_INTERVAL;
}
