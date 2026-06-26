/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.aionemu.chatserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.chatserver.configs.Config;
import com.aionemu.chatserver.network.netty.NettyServer;
import com.aionemu.chatserver.service.BroadcastService;
import com.aionemu.chatserver.service.ChatService;
import com.aionemu.chatserver.service.GameServerService;
import com.aionemu.chatserver.service.RestartService;
import com.aionemu.chatserver.utils.IdFactory;
import com.lightning.digital.core.utils.SavingLogs;

/**
 * @author WeRn
 */
public class ChatServer {

	private static final Logger log = LoggerFactory.getLogger(ChatServer.class);
        
	public static void main(String[] args) {
		long start = System.currentTimeMillis();
            
		SavingLogs.initalizeLoggger();

		Config.load();
		IdFactory.getInstance();
		GameServerService.getInstance();
		BroadcastService.getInstance();
		ChatService.getInstance();
		NettyServer.getInstance();
        RestartService.getInstance();
                
		Runtime.getRuntime().addShutdownHook(ShutdownHook.getInstance());
		log.info("LD Chat Server started in " + (System.currentTimeMillis() - start) / 1000 + " seconds.");
	}
}
