/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.instance.playerreward;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.InstanceBuff;

/**
 *
 * @author xTz
 */
public class PvPArenaPlayerReward extends InstancePlayerReward {

   private int position;
   private int timeBonus;
   private float timeBonusModifier;
   private int basicAP;
   private int rankingAP;
   private int scoreAP;
   private int basicGP;
   private int rankingGP;
   private int scoreGP;
   private int basicCrucible;
   private int rankingCrucible;
   private int scoreCrucible;
   private int basicCourage;
   private int rankingCourage;
   private int scoreCourage;
   private int opportunity;
   private int gloryTicket;
   private int mithrilMedal;
   private int platinumMedal;
   private int ceramiumMedal;
   private int gloriousInsignia;
   private int lifeSerum;
   private int victoryReward;
   private int consolationReward;
   private int arenaSupply;
   private int arenaSuperiorSupply;
   private long logoutTime;
   private boolean isRewarded = false;
   private InstanceBuff boostMorale;

   public PvPArenaPlayerReward(Integer object, int timeBonus, byte buffId) {
	  super(object);
	  super.addPoints(13000);
	  this.timeBonus = timeBonus;
	  timeBonusModifier = ((float) this.timeBonus / (float) 660000);
	  boostMorale = new InstanceBuff(buffId);
   }

   public int getPosition() {
	  return position;
   }

   public void setPosition(int position) {
	  this.position = position;
   }

   public int getTimeBonus() {
	  return timeBonus > 0 ? timeBonus : 0;
   }

   public void updateLogOutTime() {
	  logoutTime = System.currentTimeMillis();
   }

   public void updateBonusTime() {
	  int offlineTime = (int) (System.currentTimeMillis() - logoutTime);
	  timeBonus -= offlineTime * timeBonusModifier;
   }

   public boolean isRewarded() {
	  return isRewarded;
   }

   public void setRewarded() {
	  isRewarded = true;
   }

   public int getBasicAP() {
	  return basicAP;
   }

   public int getRankingAP() {
	  return rankingAP;
   }

   public int getScoreAP() {
	  return scoreAP;
   }

   public void setBasicAP(int ap) {
	  this.basicAP = ap;
   }

   public void setRankingAP(int ap) {
	  this.rankingAP = ap;
   }

   public void setScoreAP(int ap) {
	  this.scoreAP = ap;
   }
   
   public void setBasicGP(int gp) {
	  this.basicGP = gp;
   }

   public void setRankingGP(int gp) {
	  this.rankingGP = gp;
   }

   public void setScoreGP(int gp) {
	  this.scoreGP = gp;
   }
   
   public int getBasicGP() {
	  return basicGP;
   }

   public int getRankingGP() {
	  return rankingGP;
   }

   public int getScoreGP() {
	  return scoreGP;
   }

   public float getParticipation() {
	  return (float) getTimeBonus() / timeBonus;
   }

   public int getBasicCrucible() {
	  return basicCrucible;
   }

   public int getRankingCrucible() {
	  return rankingCrucible;
   }

   public int getScoreCrucible() {
	  return scoreCrucible;
   }

   public void setCeramiumMedal(int ceramiumMedal) {
        this.ceramiumMedal = ceramiumMedal;
   }

   public void setBasicCrucible(int basicCrucible) {
	  this.basicCrucible = basicCrucible;
   }

   public void setRankingCrucible(int rankingCrucible) {
	  this.rankingCrucible = rankingCrucible;
   }

   public void setScoreCrucible(int scoreCrucible) {
	  this.scoreCrucible = scoreCrucible;
   }

   public void setBasicCourage(int basicCourage) {
	  this.basicCourage = basicCourage;
   }

   public void setRankingCourage(int rankingCourage) {
	  this.rankingCourage = rankingCourage;
   }

   public void setScoreCourage(int scoreCourage) {
	  this.scoreCourage = scoreCourage;
   }

   public int getBasicCourage() {
	  return basicCourage;
   }

   public int getRankingCourage() {
	  return rankingCourage;
   }

   public int getScoreCourage() {
	  return scoreCourage;
   }

   public int getOpportunity() {
	  return opportunity;
   }

   public void setOpportunity(int opportunity) {
	  this.opportunity = opportunity;
   }
   
   public int getGloryTicket() {
	  return gloryTicket;
   }

   public void setGloryTicket(int gloryTicket) {
	  this.gloryTicket = gloryTicket;
   }

   public int getVictoryReward() {
	  return victoryReward;
   }

   public void setVictoryReward(int victoryReward) {
	  this.victoryReward = victoryReward;
   }
   
   public int getConsolationReward() {
	  return consolationReward;
   }

   public void setConsolationReward(int consolationReward) {
	  this.consolationReward = consolationReward;
   }

   public int getMithrilMedal() {
	  return mithrilMedal;
   }

   public int getCeramiumMedal() {
        return ceramiumMedal;
   }
   
   public void setMithrilMedal(int mithrilMedal) {
	  this.mithrilMedal = mithrilMedal;
   }

   public int getPlatinumMedal() {
	  return platinumMedal;
   }

   public void setPlatinumMedal(int platinumMedal) {
	  this.platinumMedal = platinumMedal;
   }

   public int getGloriousInsignia() {
	  return gloriousInsignia;
   }

   public void setGloriousInsignia(int gloriousInsignia) {
	  this.gloriousInsignia = gloriousInsignia;
   }

   public int getLifeSerum() {
	  return lifeSerum;
   }

   public void setLifeSerum(int lifeSerum) {
	  this.lifeSerum = lifeSerum;
   }

   public int getArenaSupply() {
	  return arenaSupply;
   }
   
      
   public void setArenaSupply(int arenaSupply) {
	  this.arenaSupply = arenaSupply;
   }
   
   public int getArenaSuperiorSupply() {
	  return arenaSuperiorSupply;
   }

   public void setArenaSuperiorSupply(int arenaSuperiorSupply) {
	  this.arenaSuperiorSupply = arenaSuperiorSupply;
   }
   public int getScorePoints() {
	  return timeBonus + getPoints();
   }

   public boolean hasBoostMorale() {
	  return boostMorale.hasInstanceBuff();
   }

   public void applyBoostMoraleEffect(Player player) {
	  boostMorale.applyEffect(player, 20000);
   }

   public void endBoostMoraleEffect(Player player) {
	  boostMorale.endEffect(player);
   }

   public int getRemaningTime() {
	  int time = boostMorale.getRemaningTime();
	  if (time >= 0 && time < 20) {
		 return 20 - time;
	  }
	  return 0;
   }
}