/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 * aion-emu is free software: you can redistribute it and/or modify it under the
 * terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 *
 * aion-emu is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR
 * A PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with
 * aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.configs.administration.AdminConfig;
import org.lightning.digital.game.configs.main.AutoGroupConfig;
import org.lightning.digital.game.configs.main.EventsConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.Pet;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.StorageType;
import org.lightning.digital.game.model.templates.windstreams.Location2D;
import org.lightning.digital.game.model.templates.windstreams.WindstreamTemplate;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.aion.serverpackets.SM_ACCOUNT_PROPERTIES;
import org.lightning.digital.game.network.aion.serverpackets.SM_CUBE_UPDATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_HOUSE_OBJECTS;
import org.lightning.digital.game.network.aion.serverpackets.SM_INSTANCE_COUNT_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_MOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.network.aion.serverpackets.SM_UPGRADE_ARCADE;
import org.lightning.digital.game.network.aion.serverpackets.SM_WINDSTREAM_ANNOUNCE;
import org.lightning.digital.game.services.AutoGroupService;
import org.lightning.digital.game.services.SerialKillerService;
import org.lightning.digital.game.services.SiegeService;
import org.lightning.digital.game.services.WeatherService;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.services.rift.RiftInformer;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.models.WorldMapType;

/**
 * Client is saying that level[map] is ready.
 *
 * @author WeRn
 */
public class CM_LEVEL_READY extends AionClientPacket {

	public CM_LEVEL_READY(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
	}

	@Override
	protected void runImpl() {
		Player activePlayer = getConnection().getActivePlayer();
		
		/**
		 * needed to init all variables in instance script
		 * if remove - some players could have DC's, because SM_PLAYER_INFO makes
		 * calls of player instance handler
		 */
		WorldActionService.getInstance().onBeforeSpawn(activePlayer); 

		if (!activePlayer.getCommonData().isOnline())
			activePlayer.getCommonData().setOnline(true);

		if (activePlayer.getHouseRegistry() != null)
			sendPacket(new SM_HOUSE_OBJECTS(activePlayer));
		if (activePlayer.isInInstance()) {
			sendPacket(new SM_INSTANCE_COUNT_INFO(activePlayer.getWorldId(), activePlayer.getInstanceId()));
		}
		sendPacket(new SM_PLAYER_INFO(activePlayer, false));
		activePlayer.getController().startProtectionActiveTask();
		if (getConnection().getAccount().getAccessLevel() >= AdminConfig.GM_PANEL) 
			sendPacket(new SM_ACCOUNT_PROPERTIES(true));
		else
			sendPacket(new SM_ACCOUNT_PROPERTIES(false));
		sendPacket(new SM_MOTION(activePlayer.getObjectId(), activePlayer.getMotions().getActiveMotions()));

		WindstreamTemplate template = DataManager.WINDSTREAM_DATA.getStreamTemplate(activePlayer.getPosition().getMapId());
		Location2D location;
		if (template != null)
			for (int i = 0; i < template.getLocations().getLocation().size(); i++) {
				location = template.getLocations().getLocation().get(i);
				sendPacket(new SM_WINDSTREAM_ANNOUNCE(location.getFlyPathType().getId(), template.getMapid(), location.getId(),
						location.getState()));
			}
		location = null;
		template = null;

		/**
		 * Spawn player into the world.
		 */
		// If already spawned, despawn before spawning into the world
		if (activePlayer.isSpawned())
			World.getInstance().despawn(activePlayer);
		World.getInstance().spawn(activePlayer);

		activePlayer.getController().refreshZoneImpl();

		// SM_SHIELD_EFFECT, SM_ABYSS_ARTIFACT_INFO3
		if (activePlayer.isInSiegeWorld()) {
			SiegeService.getInstance().onEnterSiegeWorld(activePlayer);
		}

		// SM_SERIAL_KILLER
		SerialKillerService.getInstance().onEnterMap(activePlayer);
		
		// SM_RIFT_ANNOUNCE
		RiftInformer.sendRiftsInfo(activePlayer);

		// SM_AUTO_GROUP's
		if (AutoGroupConfig.AUTO_GROUP_ENABLE) {
			AutoGroupService.getInstance().onEnterWorld(activePlayer);
		}

		//SM_UPGRADE_ARCADE
		if(EventsConfig.ENABLE_EVENT_ARCADE)
			sendPacket(new SM_UPGRADE_ARCADE(true));

		// SM_NEARBY_QUESTS
		activePlayer.getController().updateNearbyQuests();

		// SM_QUEST_REPEAT
		// activePlayer.getController().updateRepeatableQuests();

		/**
		 * Loading weather for the player's region
		 */
		WeatherService.getInstance().loadWeather(activePlayer);
		
		// Player controller
		activePlayer.getController().onEnterWorld();

		// zone channel message (is this must be here?)
		if (!WorldMapType.getWorld(activePlayer.getWorldId()).isPersonal())
			sendPacket(new SM_SYSTEM_MESSAGE(1390122, activePlayer.getPosition().getInstanceId()));



		activePlayer.getEffectController().updatePlayerEffectIcons(null);
		sendPacket(SM_CUBE_UPDATE.cubeSize(StorageType.CUBE, activePlayer));

		Pet pet = activePlayer.getPet();
		if (pet != null && !pet.isSpawned())
			World.getInstance().spawn(pet);
		activePlayer.setPortAnimation(0);
		

	}

}