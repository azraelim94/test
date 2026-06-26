/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique. If not, see <http://www.gnu.org/licenses/>..
 */
package org.lightning.digital.game.configs.network;

import java.net.InetAddress;

import com.aionemu.commons.configuration.Property;
import com.aionemu.commons.configuration.transformers.BooleanTransformer;
import com.aionemu.commons.configuration.transformers.InetAddressTransformer;
import com.aionemu.commons.configuration.transformers.IntegerTransformer;
import com.aionemu.commons.configuration.transformers.StringTransformer;

public class NetworkConfig {

//	@PropertyDescriptions("Host that will be used to listen for client connections")
	@Property(key = "gameserver.network.client.host", defaultValue = "*", propertyTransformer = StringTransformer.class)
	public static String GAME_BIND_ADDRESS;
	
//	@PropertyDescriptions("Port that will be used to listen for client connections")
	@Property(key = "gameserver.network.client.port", defaultValue = "7777", propertyTransformer = IntegerTransformer.class)
	public static int GAME_PORT;

//	@PropertyDescriptions("Maximum online players on the server")
	@Property(key = "gameserver.network.client.maxplayers", defaultValue = "100", propertyTransformer = IntegerTransformer.class)
	public static int MAX_ONLINE_PLAYERS;

//	@PropertyDescriptions("Connections IP address to game clients")
	@Property(key = "gameserver.network.connections.ip.address", defaultValue = "127.0.0.1", propertyTransformer = InetAddressTransformer.class)
	public static InetAddress CONNECTIONS_IP_ADDRESS;
	
//	@PropertyDescriptions("Game Server ID")
	@Property(key = "gameserver.network.game.gsid", defaultValue = "0", propertyTransformer = IntegerTransformer.class)
	public static int GAMESERVER_ID;

	/**
	 * Number of Threads dedicated to be doing io read & write.
	 * There is always 1 acceptor thread.
	 * If value is < 1 - acceptor thread will also handle read & write.
	 * If value is > 0 - there will be given amount of read & write threads
	 * + 1 acceptor thread.
	 */
	@Property(key = "gameserver.network.nio.threads", defaultValue = "1", propertyTransformer = IntegerTransformer.class)
	public static int NIO_READ_WRITE_THREADS;

	/**
	 * Number of minimum threads that will be used to execute aion client packets.
	 */
	@Property(key = "gameserver.network.packet.processor.threads.min", defaultValue = "4", propertyTransformer = IntegerTransformer.class)
	public static int PACKET_PROCESSOR_MIN_THREADS;

	/**
	 * Number of maximum threads that will be used to execute aion client packets. 
	 */
	@Property(key = "gameserver.network.packet.processor.threads.max", defaultValue = "4", propertyTransformer = IntegerTransformer.class)
	public static int PACKET_PROCESSOR_MAX_THREADS;

	/**
	 * Threshold that will be used to decide when extra threads are not needed.
	 * (it doesn't have any effect if min threads == max threads)
	 */
	@Property(key = "gameserver.network.packet.processor.threshold.kill", defaultValue = "3", propertyTransformer = IntegerTransformer.class)
	public static int PACKET_PROCESSOR_THREAD_KILL_THRESHOLD;

	/**
	 * Threshold that will be used to decide when extra threads should be spawned.
	 * (it doesn't have any effect if min threads == max threads)
	 */
	@Property(key = "gameserver.network.packet.processor.threshold.spawn", defaultValue = "50", propertyTransformer = IntegerTransformer.class)
	public static int PACKET_PROCESSOR_THREAD_SPAWN_THRESHOLD;

	/**
	 * If unknown packets should be logged.
	 */
	@Property(key = "gameserver.network.display.unknownpackets", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean DISPLAY_UNKNOWNPACKETS;
	
	/**
	 * Close client for null mac addres or null hwID serial player account
	 */
	@Property(key = "network.close.nullable.network.addresses", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean CLOSE_NULLABLE_NETWORK_ADDRESSES;
}

