/*
 *   Lightning Digital - Aion Game Server.
 *   Copyright (C) 2017 - 2019 Lightning Digital <lightning-digital.ru>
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
package org.lightning.digital.game.configs.network;

import com.aionemu.commons.configuration.Property;
import com.aionemu.commons.configuration.transformers.BooleanTransformer;
import com.aionemu.commons.configuration.transformers.IntegerTransformer;

/**
 * @author WeRn
 *
 */
public class FloodConfig {
	
	@Property(key = "gameserver.flood.connections.enable", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean ENABLE_FLOOD_CONNECTIONS;

	@Property(key = "gameserver.flood.tick", defaultValue = "1000", propertyTransformer = IntegerTransformer.class)
	public static int FLOOD_TICK;
	
	@Property(key = "gameserver.flood.short.warn", defaultValue = "10", propertyTransformer = IntegerTransformer.class)
	public static int FLOOD_SWARN;

	@Property(key = "gameserver.flood.short.reject", defaultValue = "20", propertyTransformer = IntegerTransformer.class)
	public static int FLOOD_SREJECT;

	@Property(key = "gameserver.network.flood.short.tick", defaultValue = "10", propertyTransformer = IntegerTransformer.class)
	public static int FLOOD_STICK;
	
	@Property(key = "gameserver.network.flood.long.warn", defaultValue = "30", propertyTransformer = IntegerTransformer.class)
	public static int FLOOD_LWARN;

	@Property(key = "gameserver.network.flood.long.reject", defaultValue = "60", propertyTransformer = IntegerTransformer.class)
	public static int FLOOD_LREJECT;

	@Property(key = "gameserver.network.flood.long.tick", defaultValue = "60", propertyTransformer = IntegerTransformer.class)
	public static int FLOOD_LTICK;
}
