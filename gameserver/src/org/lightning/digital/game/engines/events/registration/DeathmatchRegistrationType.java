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
package org.lightning.digital.game.engines.events.registration;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.engines.events.services.CustomEventsService;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.custom.bg.BgService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class DeathmatchRegistrationType extends EventRegistrations {

	private static final DeathmatchRegistrationType instance = new DeathmatchRegistrationType();
	
	public static DeathmatchRegistrationType getInstance() {
		return instance;
	}

	@Override
	public boolean canRegister(Player player, CustomEvent event) {
		List<Player> playersRegistered = CustomEventsService.getInstance().getRegisteredPlayers().get(event.getEventId());
		if (playersRegistered.contains(player)) {
			TranslationService.getInstance().sendMessage(player, "Вы уже зарегистрировались на участие в этом ивенте.",
					"You already registered on this event.");
			return false;
		}
		if (event.getRegProperties().isNoobEvent()) {
			if (!player.isNoob()) {
				TranslationService.getInstance().sendMessage(player, "Вход возможен только в статусе новичка",
						"Entrance allowed only for players in novice status.");
				return false;
			}
		}
		if (event.getRegProperties().getRequiredItemId() != 0) {
			if (player.getInventory().getItemCountByItemId(event.getRegProperties().getRequiredItemId()) == 0) {
				TranslationService.getInstance().sendMessage(player, "Для регистрации необходим предмет [item: "+event.getRegProperties().getRequiredItemId()+"].",
						"To register you need to have [item: "+event.getRegProperties().getRequiredItemId()+"].");
				return false;
			}
			else {
				player.getInventory().decreaseByItemId(event.getRegProperties().getRequiredItemId(), 1);
			}
		}
		if (event.getRegProperties().getRaceBalanceValue() != 0 && player.getRace() == Race.ELYOS) {
			if (event.getEventInstance().getElyPlayersInside().size() - event.getEventInstance().getAsmoPlayersInside().size() > event.getRegProperties().getRaceBalanceValue()) {
				TranslationService.getInstance().sendMessage(player, 
						"Вход невозможен до тех пор пока Элийцев больше на " + event.getRegProperties().getRaceBalanceValue() +  " человек."
								  + "\nЭлийцев внутри: " + event.getEventInstance().getElyPlayersInside().size() 
								  + "\nАсмодиан внутри: " + event.getEventInstance().getAsmoPlayersInside().size(),
						"Entrance is not allowed while elyos count is bigger on " + event.getRegProperties().getRaceBalanceValue() +  " players."
										  + "\nЭлийцев внутри: " + event.getEventInstance().getElyPlayersInside().size() 
										  + "\nАсмодиан внутри: " + event.getEventInstance().getAsmoPlayersInside().size());
				return false;
			}
		}
		if (event.getRegProperties().getRaceBalanceValue() != 0 && player.getRace() == Race.ASMODIANS) {
			if (event.getEventInstance().getAsmoPlayersInside().size() - event.getEventInstance().getElyPlayersInside().size() > event.getRegProperties().getRaceBalanceValue()) {
				TranslationService.getInstance().sendMessage(player, 
						"Вход невозможен до тех пор пока Асмодиан больше на " + event.getRegProperties().getRaceBalanceValue() +  "человек."
								  + "\nЭлийцев внутри: " + event.getEventInstance().getElyPlayersInside().size() 
								  + "\nАсмодиан внутри: " + event.getEventInstance().getAsmoPlayersInside().size(),
						"Entrance is not allowed while asmodians count is bigger on " + event.getRegProperties().getRaceBalanceValue() +  "человек."
								  + "\nЭлийцев внутри: " + event.getEventInstance().getElyPlayersInside().size() 
								  + "\nАсмодиан внутри: " + event.getEventInstance().getAsmoPlayersInside().size());
			}
		}
		if (event.getRegProperties().getElyPlayersSize() != 0 && player.getRace() == Race.ELYOS) {
			if (event.getEventInstance().getElyPlayersInside().size() > event.getRegProperties().getElyPlayersSize()) {
				TranslationService.getInstance().sendMessage(player, "Свободных мест нет.",
						"No free places.");
				return false;
			}
		}
		if (event.getRegProperties().getPlayerTeamSize() != 0) {
			if (player.isInTeam() && player.getCurrentTeam().size() > event.getRegProperties().getPlayerTeamSize()) {
				TranslationService.getInstance().sendMessage(player, "Вход возможен в команде до " + event.getRegProperties().getPlayerTeamSize() + " человек.",
						"Entrance allowed for teams not bigger than " + event.getRegProperties().getPlayerTeamSize() + " players.");
				return false;
			}
		}
		if (event.getRegProperties().getAsmoPlayersSize() != 0 && player.getRace() == Race.ASMODIANS) {
			if (event.getEventInstance().getAsmoPlayersInside().size() > event.getRegProperties().getAsmoPlayersSize()) {
				TranslationService.getInstance().sendMessage(player, "Свободных мест нет.",
						"No free places.");
				return false;
			}
		}
		if (hasCoolDown(player, event)) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
			return false;
		}
		if(!isAllowedClass(player, event)) {
			TranslationService.getInstance().sendMessage(player, "Вы не подходите по классу. Допустимые классы:"+event.aClasses+". Перемещение невозможно.",
					"Your class is in restricted classes list. Allowed classes:"+event.aClasses+". Can't register.");
			return false;
		}
		if(event.getRegProperties().isNoNoobPlayer() && player.isNoob()) {
			TranslationService.getInstance().sendMessage(player, "К сожалению в данном ивенте запрещено участие новичков.",
					"Sorry, but no novice players on this event.");
			return false;
		}
		if(player.getLevel() < event.getRegProperties().getMinLevel()) {
			TranslationService.getInstance().sendMessage(player, "Минимальный уровень: "+event.getRegProperties().getMinLevel()+". Вы не проходите по уровню.",
					"Minimum level: "+event.getRegProperties().getMinLevel()+". You doesn't matches this criteria.");
			return false;
		}
		if(player.getLevel() > event.getRegProperties().getMaxLevel()) {
			TranslationService.getInstance().sendMessage(player, "Максимальный уровень: "+event.getRegProperties().getMaxLevel()+". Вы не проходите по уровню.",
					"Maximum level: "+event.getRegProperties().getMaxLevel()+". You doesn't matches this criteria.");
			return false;
		}
		if(event.getRegProperties().isNoSameClasses() && player.isInGroup2()) {
			for(Player member : player.getPlayerGroup2().getMembers()) {
				if(member.getObjectId() != player.getObjectId() && member.getPlayerClass() == player.getPlayerClass()) {
					TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещены повторяющиеся классы. Повторяется: "+member.getPlayerClass(),
							"No duplicate classes on this event. Duplicate class: "+member.getPlayerClass());
					return false;
				}
			}
		}
		if(event.getRegProperties().isNoSameClasses() && player.isInAlliance2()) {
			for(Player member : player.getPlayerAlliance2().getMembers()) {
				if(member.getObjectId() != player.getObjectId() && member.getPlayerClass() == player.getPlayerClass()) {
					TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещены повторяющиеся классы. Повторяется: "+member.getPlayerClass(),
							"No duplicate classes on this event. Duplicate class: "+member.getPlayerClass());
					return false;
				}
			}
		}
		if(event.getRegProperties().isNoSameProfessions() && player.isInGroup2()) {
			for(Player m : player.getPlayerGroup2().getMembers()) {
				if(player.getObjectId() != m.getObjectId()) {
					if(isUniqueProfession(player.getPlayerClass()) && isUniqueProfession(m.getPlayerClass())) {
						TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещены повторяющиеся профессии. Повторяется: "+PlayerClass.getStartingClassFor(player.getPlayerClass()),
								"No duplicate classes on this event. Duplicate class: "+PlayerClass.getStartingClassFor(player.getPlayerClass()));
						return false;
					}
				}
			}
		}
		if(event.getRegProperties().isNoSameProfessions() && player.isInAlliance2()) {
			for(Player m : player.getPlayerAlliance2().getMembers()) {
				if(player.getObjectId() != m.getObjectId()) {
					if(isUniqueProfession(player.getPlayerClass()) && isUniqueProfession(m.getPlayerClass())) {
						TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещены повторяющиеся профессии. Повторяется: "+player.getPlayerClass(),
								"No duplicate classes on this event. Duplicate class: "+player.getPlayerClass());
						return false;
					}
				}
			}
		}
		if(player.isInGroup2()) {
			PlayerClass[] uniqueClasses = event.getRegProperties().getUniqueClasses();
			int match = 0;
			for(PlayerClass pc : uniqueClasses) {
				for(Player m : player.getPlayerGroup2().getMembers()) {
					if(m.getPlayerClass() == pc)
						match++;
					if(match > 1) {
						TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещен повтор следующих классов: " +event.getRegProperties().uClasses,
								"No more than one player of next classes allowed on this event: "+event.getRegProperties().uClasses);
						return false;
					}
				}
			}
		}
		if(player.isInAlliance2()) {
			PlayerClass[] uniqueClasses = event.getRegProperties().getUniqueClasses();
			int match = 0;
			for(PlayerClass pc : uniqueClasses) {
				for(Player m : player.getPlayerAlliance2().getMembers()) {
					if(m.getPlayerClass() == pc)
						match++;
					if(match > 1) {
						TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещен повтор следующих классов: " +event.getRegProperties().uClasses,
								"No more than one player of next classes allowed on this event: "+event.getRegProperties().uClasses);
						return false;
					}
				}
			}
		}
		if(player.isInAlliance2()) {
			if(player.getPlayerAlliance2().getTeamType() == TeamType.AUTO_GROUP) {
				TranslationService.getInstance().sendMessage(player, "Ваш альянс уже зарегистрирован на участие в командном ивенте. Ожидайте начала.",
						"Your alliance already registered on team event. Wait for event start.");
				return false;
			}
		}
		return true;
	}

	@Override
	public boolean canStart(CustomEvent event) {
		List<Player> playersRegistered = CustomEventsService.getInstance().getRegisteredPlayers().get(event.getEventId());
		List<Player> offlinePlayers = new ArrayList<Player>();
		int onlinePlayersCount = 0;
		for (Player p : playersRegistered) {
			if (p.isOnline()) {
				onlinePlayersCount++;
			}
			else {
				offlinePlayers.add(p);
			}
		}
		playersRegistered.removeAll(offlinePlayers);
		offlinePlayers.clear();
		if(event.getRegProperties().isMaxPlayersRequired() == false && onlinePlayersCount > 0) {
			return true;
		}
		else if (onlinePlayersCount >= event.getRegProperties().getPlayersRequired()) {
			return true;
		}
		else {
			return false;
		}
	}

	@Override
	public void start(CustomEvent event) {
		List<Player> playersRegistered = CustomEventsService.getInstance().getRegisteredPlayers().get(event.getEventId());
		List<Player> participants = new ArrayList<Player>();
		for(int i=0; i < playersRegistered.size(); i++) {
			if(participants.size() < event.getRegProperties().getPlayersRequired()) {
				Player participant = playersRegistered.get(i);
				participants.add(participant);
			}
			else {
				break;
			}
		}
		playersRegistered.removeAll(participants);
		WorldMapInstance instance = null;
		if (event.isPermanentInstance())
			instance = event.getEventInstance();
		else
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		
		int i = 0;
		for(Player player : participants) {
			Point point = event.getEntryPoints().getPoints().get(i);
			if(event.getRegProperties().isRemoveGroup()) {
				if (player.isInGroup2()) {
					PlayerGroupService.removePlayer(player);
				}
				else if (player.isInAlliance2()) {
					PlayerAllianceService.removePlayer(player);
				}
			}
			if(event.getRegProperties().isSpawnPersonalRegistrator()) {
				BgService.getInstance().closeWaitWindow(player);
				BgService.getInstance().closeRegIcon(player);
			}
			EventService.getInstance().registerPlayerWithEvent(instance, player);
			TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), point.getX(), point.getY(), point.getZ(), (byte) point.getH());
			super.cooldownEvent(player, event);
			i++;
		}
		participants.clear();
	}

	@Override
	public void teleport(CustomEvent event, List<TemporaryPlayerTeam<?>> participants, WorldMapInstance inst) {
		// TODO Auto-generated method stub
		
	}
}
