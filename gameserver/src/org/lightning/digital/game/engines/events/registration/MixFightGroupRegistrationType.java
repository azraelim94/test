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

import org.lightning.digital.game.configs.administration.AdminConfig;
import org.lightning.digital.game.engines.events.services.CustomEventsService;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.geometry.Point3D;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 *
 */
public class MixFightGroupRegistrationType extends EventRegistrations {

	private static final MixFightGroupRegistrationType instance = new MixFightGroupRegistrationType();

	public static MixFightGroupRegistrationType getInstance() {
		return instance;
	}

	@Override
	public boolean canRegister(Player player, CustomEvent event) {
		int playersRequired = event.getRegProperties().getPlayersRequired()
				/ event.getRegProperties().getTeamsRequired();
		if (!player.isInGroup2()) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR,
					"Для регистрации необходимо состоять в группе из " + playersRequired + " человек.",
					"To register you have to be in the party with at least " + playersRequired + " members.");
			return false;
		}
		if (player.getPlayerGroup2().getLeaderObject().getObjectId() != player.getObjectId()) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR,
					"Для регистрации необходимо быть лидером группы.", "To register you have to be party leader.");
			return false;
		}
		if (event.getRegProperties().isNoobEvent()) {
			if (!player.isNoob() && player.getAccessLevel() < AdminConfig.GM_LEVEL) {
				TranslationService.getInstance().sendColorMessage(player, Color.ERROR,
						"Вход возможен только в статусе новичка.", "Entrance allowed only in novice status.");
				return false;
			}
		}
		if (player.getPlayerGroup2().getOnlineMembers().size() != playersRequired) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR,
					"Для регистрации необходимо состоять в группе из " + playersRequired + " человек.",
					"To register you have to be in the party with at least " + playersRequired + " members.");
			return false;
		}
		if (hasCoolDown(player, event)) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
			return false;
		}

		List<PlayerGroup> groupsRegistered = CustomEventsService.getInstance().getRegisteredGroups()
				.get(event.getEventId());

		if (groupsRegistered.contains(player.getPlayerGroup2())) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR,
					"Ваша группа уже зарегистрирована на участие в этом ивенте.",
					"Your party is already registered on this event.");
			super.closeRegistrationEventGroup(player, groupsRegistered);
			return false;
		}
		return super.checkMembers(player, player.getPlayerGroup2(), event);
	}

	@Override
	public boolean canStart(CustomEvent event) {
		int playersPerGroup = event.getRegProperties().getPlayersRequired()
				/ event.getRegProperties().getTeamsRequired();
		List<PlayerGroup> groups = CustomEventsService.getInstance().getRegisteredGroups().get(event.getEventId());
		int groupMatches = 0;
		for (PlayerGroup pg : groups) {
			if (event.getRegProperties().isMaxPlayersRequired()) {
				if (pg.getOnlineMembers().size() >= playersPerGroup)
					groupMatches++;
			} else {
				if (pg.getOnlineMembers().size() >= 2)
					groupMatches++;
			}
		}
		if (event.getRegProperties().isMaxPlayersRequired() == false && groupMatches > 0) {
			return true;
		} else if (groupMatches >= event.getRegProperties().getTeamsRequired()) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public void start(CustomEvent event) {
		List<PlayerGroup> group = CustomEventsService.getInstance().getRegisteredGroups().get(event.getEventId());
		List<PlayerGroup> participants = new ArrayList<PlayerGroup>();
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		for (int i = 0; i < group.size(); i++) {
			PlayerGroup participant = group.get(i);
			if (event.getRegProperties().isMaxPlayersRequired() && participant.getOnlineMembers().size() < playersPerTeam)
				continue;

			if (participants.size() < event.getRegProperties().getTeamsRequired()) {
				participants.add(participant);
			} else {
				break;
			}
		}
		group.removeAll(participants);
		WorldMapInstance inst = null;
		if (event.isPermanentInstance()) {
			inst = event.getEventInstance();
		} else {
			inst = EventService.getInstance().getNextAvailableEventInstance(event);
		}

		int groupsCounter = 0;
		int playersPerGroup = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		for (PlayerGroup pg : participants) {
			if (groupsCounter >= event.getRegProperties().getTeamsRequired())
				break;

			int playersCounter = 0;

			Point newPosition = event.getEntryPoints().getPoints().get(Rnd.get(0, event.getEntryPoints().getPoints().size() - 1));
			Point3D resPos = new Point3D(newPosition.getX(), newPosition.getY(), newPosition.getZ());
			for (Player player : pg.getOnlineMembers()) {
				if (playersCounter >= playersPerGroup) {
					break;
				}
				if (super.checkCooldown(player, event))
					continue;
				
				
				EventService.getInstance().registerPlayerWithEvent(inst, player);
				TeleportService2.teleportTo(player, event.getWorldId(), inst.getInstanceId(), resPos.getX(), resPos.getY(), resPos.getZ(), (byte) player.getHeading());
				super.cooldownEvent(player, event);
			}
			groupsCounter++;
		}
		participants.clear();
	}

	@Override
	public void teleport(CustomEvent event, List<TemporaryPlayerTeam<?>> participants, WorldMapInstance inst) {
		// TODO Auto-generated method stub

	}
}
