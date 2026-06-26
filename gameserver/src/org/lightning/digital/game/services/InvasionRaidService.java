/**
 * This file is part of Aion-Lightning <aion-lightning.org>.
 *
 *  Aion-Lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 2 of the License, or
 *  (at your option) any later version.
 *
 *  Aion-Lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details. *
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Aion-Lightning.
 *  If not, see <http://www.gnu.org/licenses/>.
 *
 *
 * Credits goes to all Open Source Core Developer Groups listed below
 * Please do not change here something, ragarding the developer credits, except the "developed by XXXX".
 * Even if you edit a lot of files in this source, you still have no rights to call it as "your Core".
 * Everybody knows that this Emulator Core was developed by Aion Lightning 
 * @-Aion-Unique-
 * @-Aion-Lightning
 * @Aion-Engine
 * @Aion-Extreme
 * @Aion-NextGen
 * @Aion-Core Dev.
 */
package org.lightning.digital.game.services;

import com.aionemu.commons.services.CronService;

import javolution.util.FastMap;

import org.lightning.digital.game.configs.main.SiegeConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.raid.RaidLocation;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.raid.InvasionRaid;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.knownlist.Visitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Calendar;
import java.util.Map;


/**
 * @author Alcapwnd
 */
public class InvasionRaidService {

    private static final Logger log = LoggerFactory.getLogger(InvasionRaidService.class);
    private static final String RAID_SPAWN_SCHEDULE = SiegeConfig.RAID_SPAWN_SCHEDULE;
    private static final String RAID_SPAWN_SCHEDULE2 = SiegeConfig.RAID_SPAWN_SCHEDULE2;
    private static final String RAID_SPAWN_ALL_SCHEDULE = "0 0 21 ? * *";
    private final Map<Integer, InvasionRaid<?>> active = new FastMap<Integer, InvasionRaid<?>>().shared();
    private Map<Integer, RaidLocation> raids;
    private boolean disabled;
    private Calendar calendar = Calendar.getInstance();
    private int flagNpc = 832819;

    public void initRaidLocations() {
        if (!SiegeConfig.RAID_ENABLE) {
            disabled = true;
            log.info("Raids are disabled...");
        }
        log.info("Loading Raids...");
        raids = DataManager.RAID_DATA.getRaidLocations();
        log.info("Loaded " + raids.size() + " raids.");
    }

    public void initRaids() {
        if (disabled)
            return;
        log.info("Init Raids...");
        
        spawnFlags();
        
        log.info("Raid spawn schedule one: " + RAID_SPAWN_SCHEDULE);
        log.info("Raid spawn schedule two: " + RAID_SPAWN_SCHEDULE2);
        
        if (calendar.get(Calendar.DAY_OF_MONTH) == 11) {//On 11th every month all invasion monsters will spawn at 9pm
        	CronService.getInstance().schedule(() -> {
            	for (RaidLocation raid : getRaidLocation().values()) {
                    start(raid.getId());
                }
            }, RAID_SPAWN_ALL_SCHEDULE, true);
        } 
        else {
        	CronService.getInstance().schedule(() -> {
            	for (RaidLocation raid : getRaidLocation().values()) {
                    start(raid.getId());
                }
            }, RAID_SPAWN_SCHEDULE, true);
            
            CronService.getInstance().schedule(() -> {
            	for (RaidLocation raid : getRaidLocation().values()) {
                    start(raid.getId());
                }
            }, RAID_SPAWN_SCHEDULE2, true);//NOTE: shouldnt be the same with schedule 1
        }
        
    }
    
    private void spawnFlags() {
        for (RaidLocation rl : raids.values()) {
            SpawnTemplate spawn = SpawnEngine.addNewSpawn(rl.getWorldId(), flagNpc, rl.getX(), rl.getY(), rl.getZ(), (byte) rl.getH(), 0);
            SpawnEngine.spawnObject(spawn, 1);
        }
    }

    public Map<Integer, RaidLocation> getRaidLocation() {
        return raids;
    }

    public RaidLocation getRaidLocation(int id) {
        return raids.get(id);
    }

    public void start(final int id) {
        final InvasionRaid<?> raid;

        synchronized (this) {
            if (active.containsKey(id)) {
                return;
            }
            raid = new InvasionRaid<RaidLocation>(getRaidLocation(id));
            active.put(id, raid);
        }

        raid.start();
        broadcastSpawn(getRaidLocation(id));
    }

    public void stop(int id) {
        if (!isActive(id)) {
            log.info("Trying to stop not active raid:" + id);
            return;
        }

        InvasionRaid<?> raid;
        synchronized (this) {
            raid = active.remove(id);
        }

        if (raid == null || raid.isFinished()) {
            log.info("Trying to stop null or finished raid:" + id);
            return;
        }

        raid.stop(id);
    }

    public void capture(int id) {
        if (!isActive(id)) {
            log.info("Detecting not active raid.");
            return;
        }

        stop(id);
        broadcastUpdate(getRaidLocation(id));
    }

    public boolean isActive(int id) {
        return active.containsKey(id);
    }

    public InvasionRaid<?> getActiveRaid(int id) {
        return active.get(id);
    }

    public void broadcastUpdate(final RaidLocation raidLocation) {
        World.getInstance().getWorldMap(raidLocation.getWorldId()).getMainWorldMapInstance().doOnAllPlayers(new Visitor<Player>() {
            @Override
            public void visit(Player player) {
                if (isActive(raidLocation.getId())) {
                    player.getController().updateNearbyQuests();
                    PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402385));
                }
            }
        });
    }
    
    protected void broadcastSpawn(final RaidLocation raidLocation) {
    	World.getInstance().getWorldMap(raidLocation.getWorldId()).getMainWorldMapInstance().doOnAllPlayers(new Visitor<Player>() {
            @Override
            public void visit(Player player) {
                if (isActive(raidLocation.getId())) {
                    player.getController().updateNearbyQuests();
                    PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402385));
                }
            }
        });
    }

    public static InvasionRaidService getInstance() {
        return RaidServiceHolder.INSTANCE;
    }

    private static class RaidServiceHolder {

        private static final InvasionRaidService INSTANCE = new InvasionRaidService();
    }
}