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
package org.lightning.digital.game.model.instance.instancereward;

import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.geometry.Point3D;
import org.lightning.digital.game.model.instance.playerreward.EternalBastionPlayerReward;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.network.aion.instanceinfo.EternalBastionScoreInfo;
import org.lightning.digital.game.network.aion.serverpackets.SM_INSTANCE_SCORE;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAY_MOVIE;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class EternalBastionReward extends InstanceReward<EternalBastionPlayerReward> {

	private int basicAP;
	private int points;
	private int npcKills;
	private int rank = 7;
	private int collections;
	public long instanceTime;
	protected WorldMapInstance instance;
	private Point3D startPositionL;
	private Point3D startPositionD;
	private int pointsCount = 1;
	private int firstReward;
	private int secondReward;
	private int thirdReward;
	private boolean isSuccess = false;

	public EternalBastionReward(Integer mapId, int instanceId, WorldMapInstance instance) {
		super(mapId, instanceId);
		this.instance = instance;
	}

	public void portToPosition(Player player) {
        if (player.getRace() == Race.ASMODIANS) {
            TeleportService2.teleportTo(player, mapId, instanceId, startPositionD.getX(), startPositionD.getY(), startPositionD.getZ(), TeleportAnimation.BEAM_ANIMATION);       
        } 
        else {
            TeleportService2.teleportTo(player, mapId, instanceId, startPositionL.getX(), startPositionL.getY(), startPositionL.getZ(), TeleportAnimation.BEAM_ANIMATION);          
        }
    }
	
	@Override
	public void clear() {
		super.clear();
	}
	
	public void regPlayerReward(Player player) {
		int mapId = this.getMapId();
		if (mapId == 300540000) {
			PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE(1, 1, 28, 0));
			switch (pointsCount) {
				case 1:
					this.addPoints((int) 20000);
					pointsCount++;
					break;
				default:
					break;
			}
		}
		if (!containPlayer(player.getObjectId())) {
			addPlayerReward(new EternalBastionPlayerReward(player.getObjectId()));
		}
	}

	@Override
	public void addPlayerReward(EternalBastionPlayerReward reward) {
		super.addPlayerReward(reward);
	}

	@Override
	public EternalBastionPlayerReward getPlayerReward(Integer object) {
		return (EternalBastionPlayerReward) super.getPlayerReward(object);
	}

	public int getTime() {
		long result = System.currentTimeMillis() - instanceTime;
		if (result < 180000) {
			return (int) (180000 - result);
		}
		else if (result < 1800000) {
			return (int) (1800000 - (result - 60000));
		}
		return 0;
	}
	
	public void sendPacket(AionServerPacket packet) {
		instance.doOnAllPlayers((Player) -> {
			PacketSendUtility.sendPacket(Player, packet);
		});
	}

	public void sendPacket() {	
		instance.doOnAllPlayers((Player) -> { 
			PacketSendUtility.sendPacket(Player, new SM_INSTANCE_SCORE(new EternalBastionScoreInfo(this), getInstanceReward(), getTime()));
		});
	}
	
	public void setInstanceStartTime() {
		this.instanceTime = System.currentTimeMillis();
	}

	public void addPoints(int points) {
		this.points += points;
	}

	public int getPoints() {
		return points;
	}

	public void addNpcKill() {
		npcKills++;
	}

	public int getNpcKills() {
		return npcKills;
	}

	public void setRank(int rank) {
		this.rank = rank;
	}

	public int getRank() {
		return rank;
	}

	public void addGather() {
		collections++;
	}

	public int getGatherCollections() {
		return collections;
	}

	public int getBasicAP() {
		return basicAP;
	}

	public void setBasicAP(int ap) {
		this.basicAP = ap;
	}

	public int getFirstReward() {
		return firstReward;
	}

	public void setFirstReward(int firstReward) {
		this.firstReward = firstReward;
	}

	public int getSecondReward() {
		return secondReward;
	}

	public void setSecondReward(int secondReward) {
		this.secondReward = secondReward;
	}

	public int getThirdReward() {
		return thirdReward;
	}

	public void setThirdReward(int thirdReward) {
		this.thirdReward = thirdReward;
	}

	public boolean isSuccess() {
		return isSuccess;
	}

	public void setSuccess(boolean isSuccess) {
		this.isSuccess = isSuccess;
	}
}
