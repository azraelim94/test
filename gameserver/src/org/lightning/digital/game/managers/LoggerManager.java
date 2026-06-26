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
package org.lightning.digital.game.managers;

import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.network.logger.LoggerServer;
import org.lightning.digital.game.network.logger.serverPackets.SM_SEND_LOG;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class LoggerManager {
	
	private static final Logger log = LoggerFactory.getLogger(LoggerManager.class);

	public static void load() {
		info("[LoggerService]: load service.", LoggerType.CONSOLE);
	}
	
	public static void info(String text, LoggerType type) {
		log.info(text);
		sentPacket(text, type, 1);
	}
	
	public static void warn(String text, LoggerType type) {
		log.warn(text);
		sentPacket(text, type, 2);
	}
	
	public static void error(String text, LoggerType type) {
		log.error(text);
		sentPacket(text, type, 3);
	}
	
	public static <T> void info(String text, T o, LoggerType type) {
		log.info(text);
		sentPacket(text, type, 1);
	}
	
	public static <T> void warn(String text, T o, LoggerType type) {
		log.warn(text);
		sentPacket(text, type, 2);
	}
	
	public static <T> void error(String text, T o, LoggerType type) {
		log.error(text);
		sentPacket(text, type, 3);
	}
	
	public static void sentPacket(String text, LoggerType type, int typeLog) {
		if (LoggerServer.getInstance().isRunning())
			LoggerServer.getInstance().sendPacket(new SM_SEND_LOG(text, type, typeLog));
	}
}
