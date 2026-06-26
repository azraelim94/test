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
package com.lightning.digital.login.utils;

import org.joda.time.DateTimeZone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public final class DateTimeUtil {
	
	static Logger log = LoggerFactory.getLogger(DateTimeUtil.class);

	private static boolean canApplyZoneChange = false;

	public static void init() {
		try {
			// just check the validity on start (if invalid zone specified in the switch,
			// default id used)
			DateTimeZone.forID(System.getProperty("Duser.timezone"));
			canApplyZoneChange = true;
		} catch (Throwable e) {
			log.error("Invalid or not supported timezones specified!!!\n"
					+ "Use both -Duser.timezone=\"timezone_id\" switch from command line\n"
					+ "and add a valid value for GSConfig.TIME_ZONE_ID");
		}
	}

	public static boolean canApplyZoneChange() {
		return canApplyZoneChange;
	}

}
