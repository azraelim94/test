/*
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.Map.Entry;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PortalCooldown;
import org.lightning.digital.game.model.gameobjects.player.PortalCooldownList;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author nrg
 */
public class SM_INSTANCE_INFO extends AionServerPacket {

    private Player player;
    private boolean isAnswer;
    private int cooldownId;
    private int worldId;
    private TemporaryPlayerTeam<?> playerTeam;

    public SM_INSTANCE_INFO(Player player, boolean isAnswer, TemporaryPlayerTeam<?> playerTeam) {
        this.player = player;
        this.isAnswer = isAnswer;
        this.playerTeam = playerTeam;
        this.worldId = 0;
        this.cooldownId = 0;
    }

    public SM_INSTANCE_INFO(Player player, int instanceId) {
        this.player = player;
        this.isAnswer = false;
        this.playerTeam = null;
        this.worldId = instanceId;
        this.cooldownId = DataManager.INSTANCE_COOLTIME_DATA.getInstanceCooltimeByWorldId(instanceId) != null ? DataManager.INSTANCE_COOLTIME_DATA.getInstanceCooltimeByWorldId(instanceId).getId() : 0;
    }

    @Override
    protected void writeImpl(AionConnection con) {
        boolean hasTeam = playerTeam != null;
        writeC(!isAnswer ? 0x2 : hasTeam ? 0x1 : 0x0);
        writeD(cooldownId);
        writeC(0x00); //unk1	

        if (isAnswer) {
            if (hasTeam) {	//all cooldowns from team
                writeH(playerTeam.getMembers().size());

                for (Player p : playerTeam.getMembers()) {
                    PortalCooldownList cooldownList = p.getPortalCooldownList();
                    writeD(p.getObjectId());
                    writeH(cooldownList.size());

                    for (Entry<Integer, PortalCooldown> i : cooldownList.getPortalCoolDowns().entrySet()) {
                        writeD(DataManager.INSTANCE_COOLTIME_DATA.getInstanceCooltimeByWorldId(i.getKey()).getId());
                        writeD(0x00);
                        writeD((int) (i.getValue().getReuseTime() - System.currentTimeMillis()) / 1000);
                        writeD(DataManager.INSTANCE_COOLTIME_DATA.getInstanceMaxCountByWorldId(i.getKey()));
                        writeD(-i.getValue().getEnterCount());
                        writeC(1); // 4.8
                    }
                    writeS(p.getName());
                }
            } else {	//current cooldowns of player
                writeH(1);
                PortalCooldownList cooldownList = player.getPortalCooldownList();
                writeD(player.getObjectId());
                writeH(cooldownList.size());

                for (Entry<Integer, PortalCooldown> i : cooldownList.getPortalCoolDowns().entrySet()) {
                    writeD(DataManager.INSTANCE_COOLTIME_DATA.getInstanceCooltimeByWorldId(i.getKey()).getId());
                    writeD(0x00);
                    writeD((int) (i.getValue().getReuseTime() - System.currentTimeMillis()) / 1000);
                    writeD(DataManager.INSTANCE_COOLTIME_DATA.getInstanceMaxCountByWorldId(i.getKey()));
                    writeD(-i.getValue().getEnterCount());
                    writeC(1); // 4.8
                }
                writeS(player.getName());
            }
        } else {
            if (cooldownId == 0) {	//all current cooldowns from player
                writeH(1);
                PortalCooldownList cooldownList = player.getPortalCooldownList();
                writeD(player.getObjectId());
                writeH(cooldownList.size());

                for (Entry<Integer, PortalCooldown> i : cooldownList.getPortalCoolDowns().entrySet()) {
                    writeD(DataManager.INSTANCE_COOLTIME_DATA.getInstanceCooltimeByWorldId(i.getKey()).getId());
                    writeD(0x00);
                    writeD((int) (i.getValue().getReuseTime() - System.currentTimeMillis()) / 1000);
                    writeD(DataManager.INSTANCE_COOLTIME_DATA.getInstanceMaxCountByWorldId(i.getKey()));
                    writeD(-i.getValue().getEnterCount());
                    writeC(1); // 4.8
                }
                writeS(player.getName());
            } else {	//just new cooldown from instance enter
                writeH(1);
                writeD(player.getObjectId());
                writeH(1);
                writeD(cooldownId);
                writeD(0x00);
                long time = player.getPortalCooldownList().getPortalCooldownTime(worldId);
                writeD((time == 0 ? 0 : ((int) (time - System.currentTimeMillis()) / 1000)));
                writeD(DataManager.INSTANCE_COOLTIME_DATA.getInstanceMaxCountByWorldId(worldId));
                PortalCooldown cooldown = player.getPortalCooldownList().getPortalCooldown(worldId);
                writeD(cooldown == null ? 0 : -cooldown.getEnterCount());
				writeC(1); // 4.8
                writeS(player.getName());
            }
        }
    }
}
