/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.gameobjects;

import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_CUSTOM_SETTINGS;
import org.lightning.digital.game.network.aion.serverpackets.SM_TRANSFORM;
import org.lightning.digital.game.skillengine.model.TransformType;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.knownlist.Visitor;

/**
 * @author Rolandas
 */
public class TransformModel {

	private Creature owner;
	
	private int modelId;
	private int originalModelId;
	private int eventModelId;
	private TransformType originalType;
	private TransformType transformType;
	private int panelId;
	private boolean isActive = false;
	private TribeClass transformTribe;
	private TribeClass overrideTribe;
	
	//restrictions
	protected int banUseSkills;
	protected int banMovement;
	protected int res1;
	protected int res2;
	protected int res3;
	protected int res5;
	protected int res6;

	public TransformModel(Creature creature) {
		if (creature instanceof Player) {
			this.originalType = TransformType.PC;
		}
		else {
			this.originalType = TransformType.NONE;
		}
		this.originalModelId = creature.getObjectTemplate().getTemplateId();
		this.transformType = TransformType.NONE;
		
		this.owner = creature;
	}

	public void apply(int modelId) {
		this.apply(modelId, originalType, 0, 0, 0, 0, 0, 0, 0, 0);
	}
	/**
	 * Function that activates transform
	 * @param modelId
	 * @param type
	 * @param panelId
	 * @param banUseSkills
	 * @param banMovement
	 * @param res1
	 * @param res2
	 * @param res3
	 * @param res5
	 * @param res6
	 */
	public void apply(int modelId, TransformType type, int panelId, int banUseSkills, int banMovement, int res1, int res2, int res3, int res5, int res6) {
		//reset
		if (modelId == 0 || modelId == originalModelId) {
			this.modelId = originalModelId;
			this.transformType = originalType;
			this.panelId = 0;
			this.banUseSkills = 0;
			this.banMovement = 0;
			this.res1 = 0;
			this.res2 = 0;
			this.res3 = 0;
			this.res5 = 0;
			this.res6 = 0;
			this.isActive = false;
		} 
		//set new
		else {
			this.modelId = modelId;
			this.transformType = type;
			this.panelId = panelId;
			this.banUseSkills = banUseSkills;
			this.banMovement = banMovement;
			this.res1 = res1;
			this.res2 = res2;
			this.res3 = res3;
			this.res5 = res5;
			this.res6 = res6;
			this.isActive = true;
		}
		
		this.updateVisually();
	}
	
	private void updateVisually() {
		PacketSendUtility.broadcastPacketAndReceive(owner, new SM_TRANSFORM(owner));
	}
	
	private void updateTribeVisually() {
		if (owner instanceof Npc) {
			owner.getKnownList().doOnAllPlayers(new Visitor<Player>() {
				@Override
				 public void visit(Player player) {
						PacketSendUtility.sendPacket(player, new SM_CUSTOM_SETTINGS(owner.getObjectId(), 0, owner.getType(player), 0));
				 }
			 });
		} else if (owner instanceof Player) {
			owner.getKnownList().doOnAllNpcs(new Visitor<Npc>() {
				@Override
				 public void visit(Npc npc) {
						PacketSendUtility.sendPacket((Player)owner, new SM_CUSTOM_SETTINGS(npc.getObjectId(), 0, npc.getType(owner), 0));
				 }
			 });
		}
	}
	/**
	 * @return the modelId
	 */
	public int getModelId() {
		if (isActive && modelId > 0)
			return modelId;
		if (eventModelId > 0)
			return eventModelId;
		else
			return originalModelId;
	}
	/**
	 * use this functions for events, when you want players/npcs to have such model(skin) for the
	 * whole duration of the event, even after getting for example Feared, or after using candys etc.
	 * You need to set it on the start of the event and then unset with setEventModelId(0)
	 * @param eventModelId the eventModelId to set
	 */
	public void setEventModelId(int eventModelId) {
		this.eventModelId = eventModelId;
	}

/**
	 * @return the type
	 */
	public TransformType getType() {
		if (isActive)
			return transformType;
		return originalType;
	}

	/**
	 * @return the panelId
	 */
	public int getPanelId() {
		if (isActive)
			return panelId;
		return 0;
	}

	public boolean isActive() {
		return this.isActive;
	}

	/**
	 * @return the transformTribe
	 */
	public TribeClass getTribe() {
		if (isActive && transformTribe != null)
			return transformTribe;
		return overrideTribe;
	}

	/**
	 * @param transformTribe the transformTribe to set
	 */
	public void setTribe(TribeClass transformTribe, boolean override) {
		if (override)
			this.overrideTribe = transformTribe;
		else
			this.transformTribe = transformTribe;
			
		this.updateTribeVisually();
	}

	
	/**
	 * @return the banUseSkills
	 */
	public int getBanUseSkills() {
		if (isActive)
			return banUseSkills;
		else
			return 0;
	}
	
	/**
	 * @return the banMovement
	 */
	public int getBanMovement() {
		if (isActive)
			return banMovement;
		else
			return 0;
	}

	/**
	 * @return the res1
	 */
	public int getRes1() {
		if (isActive)
			return res1;
		else
			return 0;
	}
	
	/**
	 * @return the res2
	 */
	public int getRes2() {
		if (isActive)
			return res2;
		else
			return 0;
	}

	/**
	 * @return the res3
	 */
	public int getRes3() {
		if (isActive)
			return res3;
		else
			return 0;
	}

	/**
	 * @return the res5
	 */
	public int getRes5() {
		if (isActive)
			return res5;
		else
			return 0;
	}

	/**
	 * @return the res6
	 */
	public int getRes6() {
		if (isActive)
			return res6;
		else
			return 0;
	}
}