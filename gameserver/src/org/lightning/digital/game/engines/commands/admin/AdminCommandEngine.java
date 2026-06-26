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
package org.lightning.digital.game.engines.commands.admin;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CountDownLatch;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.AdminCommandListener;
import org.lightning.digital.game.model.Command;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.GameEngine;

/**
 * @author WeRn
 *
 */
public class AdminCommandEngine implements GameEngine {

	private static final Logger log = LoggerFactory.getLogger(AdminCommandEngine.class);
	private Map<String, GeneralAdminCommandHandler> handlers = new HashMap<>();
	private Map<String, Command> commands = new HashMap<>();

	@Override
	public void load(CountDownLatch progressLatch) {
		try {
			log.info("[AdminCommandEngine]: load engine.");
			// Load commands access levels
			commands = DataManager.ADMIN_COMMANDS_DATA.getAdminCommands();
			// Load commands handler
			AdminCommandListener listener = new AdminCommandListener();
			for (Entry<String, Class<? extends GeneralAdminCommandHandler>> i : listener.getHandlers().entrySet()) {
				if (handlers.containsKey(i.getKey())) {
					log.warn("[AdminCommandEngine]: Console command: " + i.getKey().toString() + " is already. Fail load command.");
					return;
				}
				if (!commands.containsKey(i.getKey())) {
					log.warn("[AdminCommandEngine]: Console command: " + i.getKey().toString() + " do not have access level. Fail load command.");
					return;
				}
				try {
					if (!commands.get(i.getKey()).isEnabled())
						continue;
					
					GeneralAdminCommandHandler command = (GeneralAdminCommandHandler) i.getValue().newInstance();				
					command.setAccessLevel(commands.get(i.getKey()).getAccessLevel());
					this.handlers.put(i.getKey(), command);
				} catch (InstantiationException e) {
					throw new GameServerError("[AdminCommandEngine]: Failed to initialize ConsleCommandEngine.", e);
				} catch (IllegalAccessException e) {
					throw new GameServerError("[AdminCommandEngine]: Failed to initialize ConsleCommandEngine.", e);
				}
			}
			log.info("[AdminCommandEngine]: " + handlers.size() + " load entries.");
        } 
        catch (Exception e) {
            throw new GameServerError("Can't initialize admin command handlers.", e);
        } 
        finally {
            if (progressLatch != null)
                progressLatch.countDown();
        }
	}

	@Override
	public void shutdown() {
		handlers.clear();
		commands.clear();
	}

	private GeneralAdminCommandHandler getCommand(String text) {
		GeneralAdminCommandHandler cmd = this.handlers.get(text.split(" ")[0]);
		return cmd;
	}

	public boolean handleCommand(Player player, String text) {
		if (text.split(" ").length == 0) {
			return false;
		}
		
		if (!text.startsWith("//")) {
			return false;
		}
		GeneralAdminCommandHandler cmd = getCommand(text.substring(2));
		if (cmd != null && cmd instanceof GeneralAdminCommandHandler) {
			cmd.process(player, text.substring(2));
			return true;
		} else {
			log.warn("Command: " + text + ". Fail");
			return false;
		}
	}

	public int getSize() {
		return handlers.size();
	}

	public static final AdminCommandEngine getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final AdminCommandEngine instance = new AdminCommandEngine();
	}
}
