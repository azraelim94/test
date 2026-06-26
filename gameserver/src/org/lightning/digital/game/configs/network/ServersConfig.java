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

import java.net.InetSocketAddress;

import com.aionemu.commons.configuration.Property;
import com.aionemu.commons.configuration.transformers.BooleanTransformer;
import com.aionemu.commons.configuration.transformers.InetSocketAddressTransformer;
import com.aionemu.commons.configuration.transformers.StringTransformer;

/**
 * @author WeRn
 *
 */
public class ServersConfig {

    @Property(key = "gameserver.network.login.address", defaultValue = "localhost:9014", propertyTransformer = InetSocketAddressTransformer.class)
    public static InetSocketAddress LOGIN_ADDRESS;

    @Property(key = "gameserver.network.login.password", defaultValue = "", propertyTransformer = StringTransformer.class)
    public static String LOGIN_PASSWORD;
    
    
    @Property(key = "gameserver.network.chat.server.enabled", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
    public static boolean CHAT_SERVER_ENABLED;
    
    @Property(key = "gameserver.network.chat.address", defaultValue = "localhost:9021", propertyTransformer = InetSocketAddressTransformer.class)
    public static InetSocketAddress CHAT_ADDRESS;
    
    @Property(key = "gameserver.network.chat.password", defaultValue = "", propertyTransformer = StringTransformer.class)
    public static String CHAT_PASSWORD;
    
   
    @Property(key = "gameserver.network.discord.server.enabled", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
    public static boolean DISCORD_SERVER_ENABLED;

    @Property(key = "gameserver.network.discord.address", defaultValue = "localhost:9022", propertyTransformer = InetSocketAddressTransformer.class)
    public static InetSocketAddress DISCORD_ADDRESS;
    
    @Property(key = "gameserver.network.discord.password", defaultValue = "", propertyTransformer = StringTransformer.class)
    public static String DISCORD_PASSWORD;
    
    
    @Property(key = "gameserver.network.logger.server.enabled", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
    public static boolean LOGGER_SERVER_ENABLED;

    @Property(key = "gameserver.network.logger.address", defaultValue = "localhost:9023", propertyTransformer = InetSocketAddressTransformer.class)
    public static InetSocketAddress LOGGER_ADDRESS;
    
    @Property(key = "gameserver.network.logger.password", defaultValue = "", propertyTransformer = StringTransformer.class)
    public static String LOGGER_PASSWORD;
}
