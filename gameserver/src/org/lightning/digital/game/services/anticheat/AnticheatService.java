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
package org.lightning.digital.game.services.anticheat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.lightning.digital.game.configs.main.AnticheatConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.AnticheatDAO;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.ban.AccountBanService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
public class AnticheatService {
	
	private static LoggerType logger = LoggerType.ANTICHEAT;
	private static Map<Integer, PlayerAnticheatStatus> handlers = new ConcurrentHashMap<>();
	private static Map<Integer, AttackTime> attackPlayerMode = new ConcurrentHashMap<>();
	
	public AnticheatService() {
		LoggerManager.info("[AnticheatService]: Load service.", logger);
	}
	
	public void onPlayerLogin(Player player) {
		//put to handlers
		if (!handlers.containsKey(player.getObjectId())) {
			handlers.put(player.getObjectId(), new PlayerAnticheatStatus(player, player.getAccessLevel() > 1 ? true : false));
			LoggerManager.info("[AnticheatService]: Player: " + player.getObjectId() + " add to list anticheat system.", logger);
		}
	}
	
	public void onPlayerLogout(Player player) {
		//remove to handlers
		if (handlers.containsKey(player.getObjectId())) {
			handlers.remove(player.getObjectId());
			LoggerManager.info("[AnticheatService]: Player: " + player.getObjectId() + " remove to list anticheat system.", logger);
		}
		if (attackPlayerMode.containsKey(player.getObjectId())) {
			attackPlayerMode.remove(player.getObjectId());
		}
		MySQLDataBaseLoader.get(AnticheatDAO.class).onAttackCount(player);
	}
	
	public PlayerAnticheatStatus getPlayerStatus(Player player) {
		return handlers.get(player.getObjectId());
	}
	
	/**
	 * 
	 * onAttackTarget
	 */
	public void sendAttack(Player player, int damage) {
		if (player.getAnticheatSettings().getOnAttackTarget() >= AnticheatConfig.MAX_ATTACK_MODE_BAN) {
			AccountBanService.getInstance().addBan(player.getPlayerAccount().getId());
			player.getClientConnection().closeNow();
			LoggerManager.info("[AnticheatService]: Player: " + player.getObjectId() + " send ban. AnticheatSystem - OnAttackTarget.", logger);
			World.getInstance().doOnAllPlayers((Player) -> {
				TranslationService.getInstance().sendMessage(Player, "[Anticheat System]: Игрок " + Color.getColoredText(player.getName(), Color.RED) + " заблокирован за использование запрещенного ПО.");
			});
		}
		
		//расчет статов
		PlayerAnticheatStatus status = getPlayerStatus(player);
		if (getPlayerStatus(player).isAdmin())
			return;
		if (status.getAttackWarnCount() >= AnticheatConfig.MAX_ATTACK_MODE_WARN) {
			//db send
			MySQLDataBaseLoader.get(AnticheatDAO.class).onAttackUpdate(player);
			player.getClientConnection().closeNow();
			LoggerManager.info("[AnticheatService]: Player: " + player.getObjectId() + " send disconect. AnticheatSystem - OnAttackTarget.", logger);
			World.getInstance().doOnAllPlayers((Player) -> {
				TranslationService.getInstance().sendMessage(Player, "[Anticheat System]: Игрок " + Color.getColoredText(player.getName(), Color.RED) + " отключен от сервера за использование запрещенного ПО.");
			});
		}
		//добавляем в обработку модуля
		if (!attackPlayerMode.containsKey(player.getObjectId())) {
			attackPlayerMode.put(player.getObjectId(), new AttackTime(player));
		}
		AttackTime at = attackPlayerMode.get(player.getObjectId());
		at.incrementCount();
		switch(at.getCount()) {
			case 1:
				at.setTime1(System.currentTimeMillis());
				at.setDamage(damage);
				if (at.isActiv())
					checkAttackTime(at, 1, player);
				break;
			case 2:
				at.setTime2(System.currentTimeMillis());
				at.setDamage(damage);
				checkAttackTime(at, 2, player);
				at.clearCount();
				break;
		}
		
	}
	
	private void checkAttackTime(AttackTime at, int ac, Player player) {
		long diff = 0;
		switch(ac) {
			case 1:
				diff = at.getTime1() - at.getTime2();
				break;
			case 2:
				diff = at.getTime2() - at.getTime1();
				break;

		}
		if (diff < AnticheatConfig.ATTACK_TIME_DIFF) {
			getPlayerStatus(player).increaseAttackWarnCount();
			LoggerManager.info("[AnticheatService]: Player: " + player.getObjectId() + " send 1 warn to onAttackTarget mode. Diff time: " + diff + ".", logger);
		}
		
//		System.out.println("Player: " + player.getObjectId() + " send 1 warn to onAttackTarget mode. Diff time: " + diff + ".");
//		TranslationService.getInstance().sendMessage(at.getPlayer(), "AC: " + ac + " DIFF:" + diff);
	}
	
	/**
	 * 
	 * OnAttackSkill
	 */

    public static AnticheatService getInstance() {
        return SingletonHolder.instance;
    }
    
    private static final class SingletonHolder {
        protected static final AnticheatService instance = new AnticheatService();
    }
}
