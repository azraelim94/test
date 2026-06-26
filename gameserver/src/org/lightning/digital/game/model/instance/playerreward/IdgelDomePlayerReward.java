/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package org.lightning.digital.game.model.instance.playerreward;

import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.InstanceBuff;

/**
 *
 * @author WeRn
 */
public class IdgelDomePlayerReward extends InstancePlayerReward {

	private EventTeam team;
	private int fragmentedCeramium, idgelDomeBox, idgelDomeBoxCount, baseReward, bonusReward, gloryPoints;
	private InstanceBuff boostMorale;

	public IdgelDomePlayerReward(Integer object, EventTeam team) {
		super(object);
		this.team = team;
		boostMorale = new InstanceBuff(15);
	}

	public EventTeam getTeam() {
		return team;
	}

	public void setGloryPoints(int gloryPoints) {
		this.gloryPoints = gloryPoints;
	}

	public int getGloryPoints() {
		return gloryPoints;
	}

	public void setFragmentedCeramium(int fragmentedCeramium) {
		this.fragmentedCeramium = fragmentedCeramium;
	}

	public int getFragmentedCeramium() {
		return fragmentedCeramium;
	}

	public void setIdgelDomeBox(int idgelDomeBox) {
		this.idgelDomeBox = idgelDomeBox;
	}

	public int getIdgelDomeBox() {
		return idgelDomeBox;
	}
	
	public void setIdgelDomeBoxCount(int count) {
		this.idgelDomeBoxCount = count;
	}
	
	public int getIdgelDomeBoxCount() {
		return idgelDomeBoxCount;
	}

	public void setBonusReward(int bonusReward) {
		this.bonusReward = bonusReward;
	}

	public void setBaseReward(int baseReward) {
		this.baseReward = baseReward;
	}

	public int getBonusReward() {
		return bonusReward;
	}

	public int getBaseReward() {
		return baseReward;
	}
	
	public boolean hasResurrectionBuff() {
	    return boostMorale.hasInstanceBuff();
	 }
	  
	  public void applyResurrectionBuff(Player paramPlayer) {
	    this.boostMorale.applyEffect(paramPlayer, 30 * 1000);
	 }
	  
	  public void endResurrectionBuff(Player paramPlayer) {
	    this.boostMorale.endEffect(paramPlayer);
	 }
	
	public int getRemaningTime() {
        int time = boostMorale.getRemaningTime();
        if (time >= 0 && time < 20) {
            return 20 - time;
        }
        return 0;
	}
}
   