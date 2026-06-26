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
package org.lightning.digital.game.services;

import org.lightning.digital.game.ShutdownHook;
import org.lightning.digital.game.ShutdownHook.ShutdownMode;
import org.lightning.digital.game.configs.main.RestartConfig;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.services.CronService;

/**
 * @author WeRn
 *
 */
public class RestartService {

	private Logger log = LoggerFactory.getLogger(RestartService.class);
	
	public RestartService() {
		log.info("[RestartService]: load service.");
		onStart();
		log.info("[RestartService]: Auto restart time: " + RestartConfig.CRON_RESTART.toString() + ".");
	}

	public void onStart() {
		if (!RestartConfig.ENABLED_SERVICE) {
			return;
		}
		
		CronService.getInstance().schedule(() -> {
			World.getInstance().doOnAllPlayers((Player) ->  {
				TranslationService.getInstance().sendTranslationMessage(Player, 100036);
			});
		}, RestartConfig.CRON_NOTICE_RESTART , true);
		
		CronService.getInstance().schedule(() -> {
			ShutdownHook.getInstance().doShutdown(RestartConfig.DURATION_RESTART, RestartConfig.NOTICE_INTERVAL, ShutdownMode.RESTART);
		}, RestartConfig.CRON_RESTART , true);
	}

	public static RestartService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final RestartService instance = new RestartService();
	}
}
