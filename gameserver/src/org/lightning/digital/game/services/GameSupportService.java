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
package org.lightning.digital.game.services;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author WeRn
 *
 */
public class GameSupportService {
	
	private static final Logger log = LoggerFactory.getLogger(GameSupportService.class);
	private static final String notice = "<AIONMIX SUPPORT>: Нужна помощь по игре? Список Game Supports online .gsupp // Need a help? Type .gsupp and whisper.";
	private List<Player> supportPlayer;
	private static GameSupportService instance = new GameSupportService();
	
	public static GameSupportService getInstance() {
		return instance;
	}
	
	public GameSupportService() {
		log.info("[GameSupportService]: Load service.");
		this.supportPlayer = new ArrayList<>();
		ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			for(Player player : World.getInstance().getAllPlayers()) {
				TranslationService.getInstance().sendWhiteMessageOnCenter(player, notice);
			}
			log.info("[GameSupportService]: send game support notice.");
		}, 10 * 60 * 1000, 60 * 60 * 1000);
	}
	
	public String sendGameSupport() {
		StringBuilder sb = new StringBuilder();
		sb.append("Game Support online list:\n");
		sb.append("------------------------------\n");
		for(Player player : getSupportPlayer()) {
			if (player.getAccessLevel() == 1) {
				if (player.getRace() == Race.ELYOS) {
					sb.append(Color.getColoredText(player.getName(), Color.GREEN) + ": Game Support\n");
				}
				if (player.getRace() == Race.ASMODIANS) {
					sb.append(Color.getColoredText(player.getName(), Color.BLUE) + ": Game Support\n");
				}
			}
		}
		sb.append("------------------------------");
		return sb.toString();
	}

	public List<Player> getSupportPlayer() {
		return supportPlayer;
	}
	
	public void onEnterWorld(Player player) {
		if (player.getAccessLevel() == 1) {
			getSupportPlayer().add(player);
		}
	}
	
	public void onLeaveWorld(Player player) {
		if (getSupportPlayer().contains(player)) {
			getSupportPlayer().remove(player);
		}
	}
}
