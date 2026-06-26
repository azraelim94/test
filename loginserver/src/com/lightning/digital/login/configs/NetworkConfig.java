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
package com.lightning.digital.login.configs;

import com.lightning.digital.sdk.configurator.annotations.Property;
import com.lightning.digital.sdk.configurator.transformer.BooleanT;
import com.lightning.digital.sdk.configurator.transformer.IntegerT;
import com.lightning.digital.sdk.configurator.transformer.StringT;

/**
 * @author WeRn
 */
public class NetworkConfig {

	@Property(key = "accounts.charset", defaultValue = "ISO8859_2", propertyTransformer = StringT.class)
	public static String ACCOUNT_CHARSET;

	/**
	 * Login Server port
	 */
	@Property(key = "loginserver.network.client.port", defaultValue = "2106", propertyTransformer = IntegerT.class)
	public static int LOGIN_PORT;

	/**
	 * Login Server bind ip
	 */
	@Property(key = "loginserver.network.client.host", defaultValue = "localhost", propertyTransformer = StringT.class)
	public static String LOGIN_BIND_ADDRESS;

	/**
	 * Login Server port
	 */
	@Property(key = "loginserver.network.gameserver.port", defaultValue = "9014", propertyTransformer = IntegerT.class)
	public static int GAME_PORT;

	/**
	 * Login Server bind ip
	 */
	@Property(key = "loginserver.network.gameserver.host", defaultValue = "*", propertyTransformer = StringT.class)
	public static String GAME_BIND_ADDRESS;

	/**
	 * Number of Threads that will handle io read (>= 0)
	 */
	@Property(key = "loginserver.network.nio.threads.read", defaultValue = "0", propertyTransformer = IntegerT.class)
	public static int NIO_READ_THREADS;

	/**
	 * Number of Threads that will handle io write (>= 0)
	 */
	@Property(key = "loginserver.network.nio.threads.write", defaultValue = "0", propertyTransformer = IntegerT.class)
	public static int NIO_WRITE_THREADS;

	
	/**
	 * Enable\disable flood protector from 1 ip on account login
	 */

	
	@Property(key = "loginserver.server.pingpong", defaultValue = "true", propertyTransformer = BooleanT.class)
	public static boolean ENABLE_PINGPONG;
	
	@Property(key = "loginserver.server.pingpong.delay", defaultValue = "3000", propertyTransformer = IntegerT.class)
	public static int PINGPONG_DELAY;
	
	@Property(key = "loginserver.excluded.ips", defaultValue = "", propertyTransformer = StringT.class)
	public static String EXCLUDED_IP;
	
	@Property(key = "loginserver.server.launcher.enabled", defaultValue = "false", propertyTransformer = BooleanT.class)
	public static boolean LAUNCHER_ENABLED;
	
	@Property(key = "loginserver.server.security.ip.enable", defaultValue = "false", propertyTransformer = BooleanT.class)
	public static boolean SECURITY_IP_ENABLE;
}
