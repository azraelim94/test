/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.lightning.digital.login;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.network.NetConnector;
import com.lightning.digital.login.utils.ThreadPoolManager;
import com.lightning.digital.sdk.services.CronService;
import com.lightning.digital.sdk.utils.ExitCode;

/**
 * @author -Nemesiss-, nrg
 */
public class ShutdownService extends Thread {

	private static final Logger log = LoggerFactory.getLogger(ShutdownService.class);
	private static ShutdownService instance = new ShutdownService();
    private static boolean restartOnly = false;

    public void setRestartOnly(boolean restartOnly) {
        ShutdownService.restartOnly = restartOnly;
    }

	public static ShutdownService getInstance() {
		return instance;
	}

	@Override
	public void run() {
		try {
			NetConnector.getInstance().shutdown();
		}
		catch (Throwable t) {
			log.error("Can't shutdown NetConnector", t);
		}

		// shutdown cron service prior to threadpool shutdown
		CronService.getInstance().shutdown();

		/* Shuting down threadpools */
		try {
			ThreadPoolManager.getInstance().shutdown();
		}
		catch (Throwable t) {
			log.error("Can't shutdown ThreadPoolManager", t);
		}
                
		// Do system exit
		if (restartOnly)
			Runtime.getRuntime().halt(ExitCode.CODE_RESTART);
		else
			Runtime.getRuntime().halt(ExitCode.CODE_NORMAL);
	}
}
