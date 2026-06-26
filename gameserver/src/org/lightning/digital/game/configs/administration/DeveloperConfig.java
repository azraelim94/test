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
package org.lightning.digital.game.configs.administration;

import com.aionemu.commons.configuration.Property;
import com.aionemu.commons.configuration.transformers.BooleanTransformer;
import com.aionemu.commons.configuration.transformers.IntegerTransformer;

/**
 * @author ATracer
 */
public class DeveloperConfig {

	/**
	 * if false - not spawns will be loaded
	 */
	@Property(key = "gameserver.developer.spawn.enable", defaultValue = "true")
	public static boolean SPAWN_ENABLE;

	/**
	 * if true - checks spawns being outside any known zones
	 */
	@Property(key = "gameserver.developer.spawn.check", defaultValue = "false")
	public static boolean SPAWN_CHECK;

	/**
	 * if set, adds specified stat bonus for items with random bonusess
	 */
	@Property(key = "gameserver.developer.itemstat.id", defaultValue = "0")
	public static int ITEM_STAT_ID;

	/**
	 * Display random number of item bonus for devs 
	 */
	@Property(key = "gameserver.developer.itemstat.rnd", defaultValue = "false")
	public static boolean SHOW_ITEM_STAT_RND;
	

	@Property(key = "gameserver.developer.special.access.level", defaultValue = "5", propertyTransformer = IntegerTransformer.class)
	public static int SPECIAL_DEVELOPER_ACCESS_LEVEL;
	
	@Property(key = "gameserver.developer.send.server.packets", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean SEND_SERVER_PACKETS_IN_CHAT;
	
	@Property(key = "gameserver.developer.send.client.packets", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean SEND_CLIENT_PACKETS_IN_CHAT;
	
	@Property(key = "gameserver.developer.send.console.server.packets", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean SEND_SERVER_PACKETS_IN_CONSOLE;
	
	@Property(key = "gameserver.developer.send.console.client.packets", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean SEND_CLIENT_PACKETS_IN_CONSOLE;
	
}
