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
package org.lightning.digital.game.handlers.events;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.engines.events.models.ObjectStatus;
import org.lightning.digital.game.engines.events.services.BattlegroundRewardsService;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 *
 */
@EventID(10200)
public class SystemTakeEventHandler extends GeneralEventHandler {

	private Map<EventTeam, Integer> points = new HashMap<EventTeam, Integer>();
	private long startTime;
	private int currentStage;
	private int PREPARE_TIME = 30;
	private int EVENT_TIME = 10 * 60;
	public boolean isFinished = false;
	public boolean isStarted = false;
	private Future<?> endEvent;

	@Override
	public void onEventCreate(WorldMapInstance inst) {
		super.onEventCreate(inst);
		startEvent();
		changeStage(1);
	}

	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
		super.applyRoot(player);
		if (player.getEventSettings().getEventTeam() == EventTeam.GREEN) {
			TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "Вы присоеденились к GREEN team.", "You joined the GREEN team.");
		}
		else if (player.getEventSettings().getEventTeam() == EventTeam.BLUE) {
			TranslationService.getInstance().sendColorMessage(player, Color.BLUE, "Вы присоеденились к BLUE team.", "You joined the BLUE team.");
		}	
		if (!this.isFinished) {
			sendTimer(player);
		}
	}
	
	@Override
	public void onLeaveEvent(Player player) {
		super.onLeaveEvent(player);
	}
	
	private void startEvent() {
		ThreadPoolManager.getInstance().schedule(() -> {
			for (Player player : instance.getPlayersInside()) {
				TranslationService.getInstance().sendColorMessageOnCenter(player, Color.INFO, 
						"Захватывайте устройства, убивайте врагов чтобы победить!",
						"Capture devices, kill enemies to win!");
			}
		}, 15 * 1000);
		ThreadPoolManager.getInstance().schedule(() -> {
			for (Player player : instance.getPlayersInside()) {
				TranslationService.getInstance().sendColorMessageOnCenter(player, Color.INFO, 
						"Победит тот, кто наберет больше очков.",
						"Wins the one who scores more points.");
			}
		}, 20 * 1000);
		ThreadPoolManager.getInstance().schedule(() -> {
			isStarted = true;
			changeStage(2);
			endEvent();
			for (Player player : instance.getPlayersInside()) {
				TranslationService.getInstance().sendColorMessageOnCenter(player, Color.INFO, 
						"Начали!",
						"Go!");
				cancelRoot(player);
			}
			spawnEventObject(701990, 860.6665f, 947.1022f, 297.34778f, (byte) 13, 0, 0);
			spawnEventObject(701990, 857.4386f, 592.6377f, 297.2529f, (byte) 113, 0, 0);
			spawnEventObject(701990, 574.0894f, 518.2904f, 310.56363f, (byte) 23, 0, 0);
			spawnEventObject(701990, 545.2853f, 767.1876f, 299.61633f, (byte) 59, 0, 0);
			spawnEventObject(701990, 564.3972f, 1024.253f, 313.00613f, (byte) 36, 0, 0);
		}, PREPARE_TIME * 1000);	
	}
	
	private void endEvent() {
		ThreadPoolManager.getInstance().schedule(() -> {
			eventFinish();
		}, EVENT_TIME * 1000); 
	}
	
	private void eventFinish() {
		canEndEvent();
		isFinished = true;
		for(Npc npc : instance.getNpcs()) {
			npc.getController().onDelete();
		}
		for (Player player : instance.getPlayersInside()) {
			TranslationService.getInstance().sendColorMessageOnCenter(player, Color.INFO, 
					"Время вышло!.",
					"time out!");
			PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, 0));
		}
		for (Player player : instance.getPlayersInside()) {
			if (computeWinnerTeam() == EventTeam.BLUE)
				TranslationService.getInstance().sendColorMessage(player, Color.INFO, "Победила команда BLUE!", "BLUE team is win!");
			else if (computeWinnerTeam() == EventTeam.GREEN)
				TranslationService.getInstance().sendColorMessage(player, Color.INFO, "Победила команда GREEN!", "GREEN team is win!");
			if (player.getEventSettings().getEventTeam() == computeWinnerTeam()) {
				BattlegroundRewardsService.getInstance().onReward(player, 23, ObjectStatus.WINNER);
			}
			else {
				BattlegroundRewardsService.getInstance().onReward(player, 23, ObjectStatus.LOOSER);
			}
		}
		for (Player player : instance.getPlayersInside()) {
			TeleportService2.teleportFromEvent(player);
		}
		EventService.getInstance().destroyInstance(instance);
	}
	
	private EventTeam computeWinnerTeam() {
		Entry<EventTeam, Integer> winnerEntry = points.entrySet().stream().max((p1, p2) -> p1.getValue().compareTo(p2.getValue())).get();
		return winnerEntry.getKey();
	}
	
	private void changeStage(int newStage) {
		this.startTime = System.currentTimeMillis();
		this.currentStage = newStage;
		if(newStage == 2) {
			for(Player p : instance.getPlayersInside())
				sendTimer(p);
		}
	}
	
	private void sendTimer(Player p) {
		switch(currentStage) {
			case 1: {
				int restTime = (int) (PREPARE_TIME - (System.currentTimeMillis() - this.startTime) / 1000);
				PacketSendUtility.sendPacket(p, new SM_QUEST_ACTION(0, restTime));
				break;
			}
			case 2: {
				int restTime = (int) (EVENT_TIME - (System.currentTimeMillis() - this.startTime) / 1000);
				PacketSendUtility.sendPacket(p, new SM_QUEST_ACTION(0, restTime));
				break;
			}
		}
	}
	
	private void canEndEvent() {
		if(this.endEvent != null) {
			this.endEvent.cancel(true);
			this.endEvent = null;
		}
	}
	
	@Override
	public String getPlayerName(Player player) {
		return player.getObjectId().toString();
	}
	
	@Override
	public boolean isLegionNameOverride(Player player) {
		return true;
	}
	
	@Override
	public String getLegionName(Player player) {
		switch(player.getEventSettings().getEventTeam()) {
			case GREEN:
				return "GREEN TEAM";
			case BLUE:
				return "BLUE TEAM";
			default:
				return "NONE TEAM";
		}
	}
	
	@Override
	public boolean onRevive(Player player, int skillId) {
		super.onRevive(player, skillId);
 		SkillEngine.getInstance().applyEffectDirectly(19145, player, player, 5000);
		teleportToStartPoint(player);
		return true;
	}
	
	@Override
	public boolean onDie(Player player, Creature lastAttacker) {
		if(player.getAggroList().getMostPlayerDamage() != null)
			lastAttacker = player.getAggroList().getMostPlayerDamage();
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0, player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		if (lastAttacker instanceof Player) {
			Player killer = (Player) lastAttacker;
			if(super.checkHWID(player, ((Player) lastAttacker)) && super.checkMAC(player, ((Player) lastAttacker))) {
				if (PvpService.getInstance().getKillsFor(killer.getObjectId(), player.getObjectId()) < 40) {
					PvpService.getInstance().doReward(player);
					increasePoints(killer.getEventSettings().getEventTeam(), 3);
				}
			}
		}
		else if (lastAttacker.getMaster() instanceof Player) {
			Player killer = (Player) lastAttacker.getMaster();
			if (super.checkHWID(player, killer) && super.checkMAC(player, killer)) {
				if (PvpService.getInstance().getKillsFor(killer.getObjectId(), player.getObjectId()) < 40) {
					PvpService.getInstance().doReward(player);
					increasePoints(killer.getEventSettings().getEventTeam(), 3);
				}
			}
		}
		boolean showPacket = player.hasResurrectBase() ? false : true;
		if (showPacket) {
			PacketSendUtility.sendPacket(player, new SM_DIE(player.canUseRebirthRevive(), player.haveSelfRezItem(), 0, 8));
		}
		return true;
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {	
		switch(npc.getNpcId()) {
			case 701990:
				
				int green = npc.getAggroList().getDamageForEventTeam(EventTeam.GREEN);
				int blue = npc.getAggroList().getDamageForEventTeam(EventTeam.BLUE);
				
				if (green > blue) {
					increasePoints(EventTeam.GREEN, 10);
				}
				else if (blue > green) {
					increasePoints(EventTeam.BLUE, 10);
				}
				
				npc.getController().onDelete();
				if (npc.getX() == 860.6665f)
					spawn(1);
				else if (npc.getX() == 857.4386f)
					spawn(2);
				else if (npc.getX() == 574.0894f)
					spawn(3);		
				else if (npc.getX() == 545.2853f)
					spawn(4);			
				else if (npc.getX() == 564.3972f)
					spawn(5);
				break;
		}
	}
	
	private void spawn(int id) {
		ThreadPoolManager.getInstance().schedule(() -> {
			switch(id) {
				case 1:
					spawnEventObject(701990, 860.6665f, 947.1022f, 297.34778f, (byte) 13, 0, 0);
					break;
				case 2:
					spawnEventObject(701990, 857.4386f, 592.6377f, 297.2529f, (byte) 113, 0, 0);
					break;
				case 3:
					spawnEventObject(701990, 574.0894f, 518.2904f, 310.56363f, (byte) 23, 0, 0);
					break;
				case 4:
					spawnEventObject(701990, 545.2853f, 767.1876f, 299.61633f, (byte) 59, 0, 0);
					break;
				case 5:
					spawnEventObject(701990, 564.3972f, 1024.253f, 313.00613f, (byte) 36, 0, 0);
					break;
			}
		}, Rnd.get(60, 120) * 1000);
	}
	
	private void increasePoints(EventTeam team, int count) {
		if(!points.containsKey(team)) {
			points.put(team, 0);
		}
		int oldPoints = this.points.get(team);
		int newPoints = oldPoints + count;
		this.points.put(team, newPoints);
		for (Player player : instance.getPlayersInside()) {
			TranslationService.getInstance().sendColorMessage(player, Color.LIGHT_PURPLE, 
					team.getName() + " team получает " + count + " очков.",
					team.getName() + " team added " + count + " points.");
		}
		
		if (this.points.get(team) >= 80) {
			eventFinish();
		}
	}
	

	public void teleportToStartPoint(Player player) {
		List<Point> templatePoints = eventTemplate.getEntryPoints().getPoints();
		Point point = null;
		if (player.getEventSettings().getEventTeam() == EventTeam.GREEN)
			point = templatePoints.get(0);
		else if (player.getEventSettings().getEventTeam() == EventTeam.BLUE)
			point = templatePoints.get(1);
		
		if (point != null)
			super.teleportToEvent(player, point.getX(), point.getY(), point.getZ(), (byte) point.getH());
	}
	
	@Override
	public boolean canUseItem(Player player, Item item) {
		if(!super.canUseItem(player, item))
			return true;
		switch (item.getItemId()) {
			case 164000010:
			case 161000004:
			case 161001004:
			case 161000005:
			case 161000003:
				return false;
		}
		return true;
		}
	
	@Override
	public boolean canUseSkill(Player player, Skill skill) {
		if(!super.canUseSkill(player, skill))
			return false;
		
		if(skill.getSkillTemplate().hasRebirthEffect() || skill.getSkillTemplate().hasResurrectEffect()) {
			TranslationService.getInstance().sendMessage(player, "Использование воскрешающих скиллов запрещено", "Can't use ressurection skills here");
			return false;
		}
		return true;
	}
}
