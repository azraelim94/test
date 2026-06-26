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

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.configs.NetworkConfig;
import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.serverpackets.SM_PING;

/**
 * @author KID
 */
public class PingPongThread implements Runnable {

	private final Logger log = LoggerFactory.getLogger(PingPongThread.class);
	private GsConnection connection;
	public volatile boolean uptime = true;
	private SM_PING ping;
	private byte requests = 0;
	private int serverPID = -1;
	private boolean killProcess = false;
	
	public PingPongThread(GsConnection connection) {
		this.uptime = true;	
		this.connection = connection;
		this.ping = new SM_PING();
	}
	
	@Override
	public void run() {
		log.info("PingPong for gameserver #"+this.connection.getGameServerInfo().getId()+" has started.");
		while(uptime) {
			try {
				Thread.sleep(NetworkConfig.PINGPONG_DELAY);
			} 
			catch (InterruptedException e) {
				e.printStackTrace();
			}
			
			if(!uptime || validateResponse())
				return;
			
			try {
				connection.sendPacket(ping);
				requests++;
			}
			catch(Exception ex) {
				log.error("PingThread#"+connection.getGameServerInfo().getId(), ex);
			}
		}
	}
	
	public void onResponse(int pid) {
		requests--;
		this.serverPID = pid;
	}
	
	public boolean validateResponse() {
		if(requests >= 2) {
			uptime = false;
			log.info("Gameserver #"+connection.getGameServerInfo().getId()+" [PID="+this.serverPID+"] died, closing.");
			connection.close(false);
			if(killProcess && serverPID != -1) {
				if(System.getProperty("os.name").toLowerCase().indexOf("windows") != -1) {
					try {
						Runtime.getRuntime().exec("taskkill /pid " + serverPID + " /f");
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
			}
			return true;
		}
		else
			return false;
	}
	
	public void closeMe() {
		uptime = false;
	}
}
