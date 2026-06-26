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
package org.lightning.digital.game.engines.commands.player;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CountDownLatch;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.PlayerCommandListener;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.GameEngine;

/**
 * @author WeRn
 *
 */
public class PlayerCommandEngine implements GameEngine {

	private static final Logger log = LoggerFactory.getLogger(PlayerCommandEngine.class);
	private Map<String, GeneralPlayerCommandHandler> handlers = new HashMap<>();
	private Map<String, Boolean> commandData = new HashMap<>();
	
	@Override
	public void load(CountDownLatch progressLatch) {
		try {
			log.info("[PlayerCommandEngine]: Load engine.");
			//Load commands data
			this.commandData = DataManager.PLAYER_COMMANDS_DATA.getPlayerCommands();
			//Load commands handler
			PlayerCommandListener listener = new PlayerCommandListener();
			for (Entry<String, Class<? extends GeneralPlayerCommandHandler>> i : listener.getHandlers().entrySet()) {
				if (handlers.containsKey(i.getKey())) {
					log.warn("[PlayerCommandEngine]: Player command: " + i.getKey().toString() + " is already. Fail load command.");
					return;
				}
				if (!commandData.containsKey(i.getKey())) {
					log.warn("[PlayerCommandEngine]: Player command: " + i.getKey().toString() + " do not have inclusions. Fail load command.");
					return;
				}
				try {
					GeneralPlayerCommandHandler command = (GeneralPlayerCommandHandler) i.getValue().newInstance();
					//Проверка включена ли команда
					if (!commandData.get(i.getKey()).booleanValue())
						continue;
					this.handlers.put(i.getKey(), command);
				} 
				catch (InstantiationException e) {
					throw new GameServerError("[PlayerCommandEngine]: Failed to initialize PlayerCommandEngine.", e);
				} 
				catch (IllegalAccessException e) {
					throw new GameServerError("[PlayerCommandEngine]: Failed to initialize ConsleCommandEngine.", e);
				}
			}
			log.info("[PlayerCommandEngine]: " + handlers.size() + " load entries.");
        } 
        catch (Exception e) {
            throw new GameServerError("Can't initialize player command handlers.", e);
        } 
        finally {
            if (progressLatch != null)
                progressLatch.countDown();
        }
	}

	@Override
	public void shutdown() {
		handlers.clear();
		commandData.clear();
	}
	
	private GeneralPlayerCommandHandler getCommand(String text) {
		String alias = text.split(" ")[0];
		GeneralPlayerCommandHandler cmd = this.handlers.get(alias);
		return cmd;
	}
	
	public boolean handleCommand(Player player, String text) {
		if (text.split(" ").length == 0) {
			return false;
		}
		if (!text.startsWith(".")) {
			return false;
		}
		GeneralPlayerCommandHandler cmd = getCommand(text.substring(1));
		if (cmd != null && cmd instanceof GeneralPlayerCommandHandler) {
			cmd.process(player, text.substring(1));
			return true;
		} 
		else {
			log.warn("Command: " + text + ". Fail");
			return false;
		}
	}
	
	public int getSize() {
		return handlers.size();
	}

	public static final PlayerCommandEngine getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final PlayerCommandEngine instance = new PlayerCommandEngine();
	}
}
