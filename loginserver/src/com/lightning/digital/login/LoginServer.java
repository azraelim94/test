/*
 *   Lightning Digital - Login Server Aion - core Aion emulator emu.
 *   Copyright (C) 2018-2019  Lightning Digital <lightning-digital.ru>
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.lightning.digital.login;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.configs.LoginServerConfigLoader;
import com.lightning.digital.login.controller.AccountController;
import com.lightning.digital.login.database.DatabaseLoader;
import com.lightning.digital.login.network.NetConnector;
import com.lightning.digital.login.services.AccountBanService;
import com.lightning.digital.login.services.AccountPrivilegesService;
import com.lightning.digital.login.services.HddBanService;
import com.lightning.digital.login.services.IpBanService;
import com.lightning.digital.login.services.MacBanService;
import com.lightning.digital.login.utils.DateTimeUtil;
import com.lightning.digital.login.utils.DeadLockDetector;
import com.lightning.digital.login.utils.ThreadPoolManager;
import com.lightning.digital.sdk.database.MySQLDatabaseFactory;
import com.lightning.digital.sdk.services.CronService;
import com.lightning.digital.sdk.utils.ExitCode;
import com.lightning.digital.sdk.utils.SavingLogs;
import com.lightning.digital.sdk.utils.ThreadPoolManagerRunnableRunner;
import com.lightning.digital.sdk.utils.ncrypt.KeyGen;

/**
 * @author WeRn
 */
public class LoginServer {

	private static final Logger log = LoggerFactory.getLogger(LoginServer.class);

	public static void main(final String[] args) {
		long start = System.currentTimeMillis();

		SavingLogs.initalizeLoggger();
		CronService.initSingleton(ThreadPoolManagerRunnableRunner.class);
		LoginServerConfigLoader.getInstance().load();
		DateTimeUtil.init();
		MySQLDatabaseFactory.init();
		DatabaseLoader.getInstance();

		/**
		 * Start deadlock detector that will restart server if deadlock happened
		 */
		new DeadLockDetector(60, DeadLockDetector.RESTART).start();
		ThreadPoolManager.getInstance();

		/**
		 * Initialize Key Generator
		 */
		try {
			KeyGen.init();
		} 
		catch (Exception e) {
			log.error("Failed initializing Key Generator. Reason: " + e.getMessage(), e);
			System.exit(ExitCode.CODE_ERROR);
		}

		GameServerTable.load();
		NetConnector.getInstance().connect();
		Runtime.getRuntime().addShutdownHook(ShutdownService.getInstance());

		AccountController.getInstance();
		AccountBanService.getInstance();
		IpBanService.getInstance();
		MacBanService.getInstance();
		HddBanService.getInstance();
		AccountPrivilegesService.getInstance();
		
		log.info("LD Login Server started in " + (System.currentTimeMillis() - start) / 1000 + " seconds.");
	}
}
