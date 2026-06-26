/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package org.lightning.digital.game.model.instance.playerreward;

import org.lightning.digital.game.model.Race;

/**
 *
 * @author Tibald
 */
public class IronWallFrontPlayerReward extends InstancePlayerReward {
	
	private Race race;
	private int fragmentedCeramium, ironWarFrontBox, baseReward, bonusReward, gloryPoints;
	
	public IronWallFrontPlayerReward(Integer object, Race race) {
		super(object);
		this.race = race;
	}
	
	public Race getRace() {
		return race;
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
	
	public void setIronWarFrontBox(int ironWarFrontBox) {
		this.ironWarFrontBox = ironWarFrontBox;
	}

	public int getIronWarFrontBox() {
		return ironWarFrontBox;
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
 
}
