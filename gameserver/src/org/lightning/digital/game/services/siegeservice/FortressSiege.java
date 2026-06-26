/*
 * This file is part of aion-lightning <aion-lightning.org>.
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
package org.lightning.digital.game.services.siegeservice;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.lightning.digital.game.configs.main.LoggingConfig;
import org.lightning.digital.game.configs.main.SiegeConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.SiegeDAO;
import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerCommonData;
import org.lightning.digital.game.model.siege.ArtifactLocation;
import org.lightning.digital.game.model.siege.FortressLocation;
import org.lightning.digital.game.model.siege.SiegeModType;
import org.lightning.digital.game.model.siege.SiegeRace;
import org.lightning.digital.game.model.team.legion.Legion;
import org.lightning.digital.game.model.team.legion.LegionRank;
import org.lightning.digital.game.model.templates.siegelocation.SiegeLegionReward;
import org.lightning.digital.game.model.templates.siegelocation.SiegeMercenaryZone;
import org.lightning.digital.game.model.templates.siegelocation.SiegeReward;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.services.SiegeService;
import org.lightning.digital.game.services.mail.AbyssSiegeLevel;
import org.lightning.digital.game.services.mail.MailFormatter;
import org.lightning.digital.game.services.mail.SiegeResult;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.knownlist.Visitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.Lists;

/**
 * Object that controls siege of certain fortress. Siege object is not reusable. New siege = new instance.
 * <p/>
 *
 * @author SoulKeeper
 */
public class FortressSiege extends Siege<FortressLocation> {

   private static final Logger log = LoggerFactory.getLogger("SIEGE_LOG");
   private final Map<Integer, MercenaryLocation> activeMercenaryLocs = new ConcurrentHashMap<>();
   private final AbyssPointsListener addAPListener = new AbyssPointsListener(this);
   private int oldLegionId;

   public FortressSiege(FortressLocation fortress) {
	  super(fortress);
   }

   @Override
   public void onSiegeStart() {
	  if (LoggingConfig.LOG_SIEGE)
		 log.info("[SIEGE] > Siege started. [FORTRESS:" + getSiegeLocationId() + "] [RACE: " + getSiegeLocation().getRace() + "] [LegionId:" + getSiegeLocation().getLegionId() + "]");
	  // Mark fortress as vulnerable
	  getSiegeLocation().setVulnerable(true);

	  // Let the world know where the siege are
	  broadcastState(getSiegeLocation());

	  // Clear fortress from enemys
	  getSiegeLocation().clearLocation();

	  // Register abyss points listener
	  // We should listen for abyss point callbacks that players are earning
	  AbyssPointsService.getApCallbacks().add(addAPListener);

	  // Remove all and spawn siege NPCs
	  deSpawnNpcs(getSiegeLocationId());
	  spawnNpcs(getSiegeLocationId(), getSiegeLocation().getRace(), SiegeModType.SIEGE);
	  initSiegeBoss();
	  this.oldLegionId = getSiegeLocation().getLegionId();
	  
	  // Mercenaries
	  initMercenaryZones();
   }  

   private void initMercenaryZones() {
  	 if (getSiegeLocation().getRace().equals(SiegeRace.BALAUR)) //no mercs for balaur
		return;
  	 List<SiegeMercenaryZone> mercs = getSiegeLocation().getSiegeMercenaryZones();
  	 if (mercs == null || mercs.isEmpty())
  		 return;
  	 for (SiegeMercenaryZone zone : mercs) {
  		 MercenaryLocation mLoc = new MercenaryLocation(zone, getSiegeLocation().getRace(), getSiegeLocationId());
  			 activeMercenaryLocs.put(zone.getId(), mLoc);
  	 }
   }

   @Override
   public void onSiegeFinish() {
	  if (LoggingConfig.LOG_SIEGE) {
		 SiegeRaceCounter winner = getSiegeCounter().getWinnerRaceCounter();
		 if (isBossKilled() && winner != null)
			log.info("[SIEGE] > Siege finished. [FORTRESS:" + getSiegeLocationId() + "] [OLD RACE: " + getSiegeLocation().getRace() + "] [OLD LegionId:" + getSiegeLocation().getLegionId() + "] [NEW RACE: " + winner.getSiegeRace() + "] [NEW LegionId:" + (winner.getWinnerLegionId() == null ? 0 : winner.getWinnerLegionId()) + "]");
		 else
			log.info("[SIEGE] > Siege finished. No winner found [FORTRESS:" + getSiegeLocationId() + "] [RACE: " + getSiegeLocation().getRace() + "] [LegionId:" + getSiegeLocation().getLegionId() + "]");
	  }

	  // Unregister abyss points listener callback
	  // We really don't need to add abyss points anymore
	  AbyssPointsService.getApCallbacks().remove(addAPListener);

	  // Unregister siege boss listeners
	  // cleanup :)
	  unregisterSiegeBossListeners();

	  // despawn protectors and make fortress invulnerable
	  SiegeService.getInstance().deSpawnNpcs(getSiegeLocationId());
	  getSiegeLocation().setVulnerable(false);
	  getSiegeLocation().setUnderShield(false);

	  // Guardian deity general was not killed, fortress stays with previous
	  if (isBossKilled()) {
		 onCapture();
		 broadcastUpdate(getSiegeLocation());
	  } else {
	  	onDefended();
	  	broadcastState(getSiegeLocation());
	  }

	  SiegeService.getInstance().spawnNpcs(getSiegeLocationId(), getSiegeLocation().getRace(), SiegeModType.PEACE);

	  // Reward players and owning legion
	  // If fortress was not captured by balaur
	  if (SiegeRace.BALAUR != getSiegeLocation().getRace()) {
	  	SiegeRace winnerRace = getSiegeLocation().getRace();
	  	SiegeRace looserRace = winnerRace == SiegeRace.ASMODIANS ? SiegeRace.ELYOS : SiegeRace.ASMODIANS;

	  	switch(getSiegeLocation().getLocationId()) {
		  	case 1221: //кротан
		  	case 1231: //ткисас
		  	case 1241: //мирен
	  		case 7011: //кальдор
//	  			sendCustomRewardsForWin(getSiegeCounter().getRaceCounter(winnerRace));
	  			break;
	  		default:
	  		  	giveRewardsToLegion();
	  		  	if (getSiegeLocation().hasValidGpRewards())
	  		  		calculateLegionGloryPointsRewards();
	  		  	
	  			sendRewardsToParticipatedPlayers(getSiegeCounter().getRaceCounter(winnerRace), true);
	  			sendRewardsToParticipatedPlayers(getSiegeCounter().getRaceCounter(looserRace), false);
	  			break;
	  	}
	  }

	  // Update outpost status
	  // Certain fortresses are changing outpost ownership
	  updateOutpostStatusByFortress(getSiegeLocation());

	  // Update data in the DB
	  MySQLDataBaseLoader.get(SiegeDAO.class).updateSiegeLocation(getSiegeLocation());

	  if (isBossKilled()) {
		 getSiegeLocation().doOnAllPlayers(new Visitor<Player>() {

			@Override
			public void visit(Player player) {
			   if (SiegeRace.getByRace(player.getRace()) == getSiegeLocation().getRace()) {
					 AchievementEngine.getInstance().onKill(new AchievementEnv(getBoss(), player, 0));
					 QuestEngine.getInstance().onKill(new QuestEnv(getBoss(), player, 0, 0));
			   }
			}

		 });
	  }

   }

   /**
 * @param raceCounter
 */


public void onCapture() {
	  SiegeRaceCounter winner = getSiegeCounter().getWinnerRaceCounter();

	  try {
		 // Players gain buffs on capture of some fortresses
		 applyWorldBuffs(winner.getSiegeRace(), getSiegeLocation().getRace());
	  }
	  catch (Exception e) {
		 log.error("Error while despawning mercenaries/applying buffs after capture, location " + getSiegeLocation().getLocationId(), e);
	  }
	  // Set new fortress and artifact owner race
	  getSiegeLocation().setRace(winner.getSiegeRace());
	  getArtifact().setRace(winner.getSiegeRace());
	  
	  //reset occupy count
	  getSiegeLocation().setOccupiedCount(1);
	  
	  if (this.oldLegionId != 0 && getSiegeLocation().hasValidGpRewards()) { //make sure holding GP are deducted on Capture
		 int oldLegionGeneral = LegionService.getInstance().getLegionBGeneral(this.oldLegionId);
		 if (oldLegionGeneral != 0) {
			PlayerCommonData BGeneral = MySQLDataBaseLoader.get(PlayerDAO.class).loadPlayerCommonData(oldLegionGeneral);
			if (BGeneral != null) {
				if (BGeneral.getPlayer().getAbyssRank().getGp() > 0)
					if (BGeneral.getPlayer().getAbyssRank().getGp() > 1000)
						GloryPointsService.getInstance().decrease(BGeneral.getPlayer(), 1000);
					else
						GloryPointsService.getInstance().decrease(BGeneral.getPlayer(), BGeneral.getPlayer().getAbyssRank().getGp());
			}
			Legion legion = LegionService.getInstance().getLegion(this.oldLegionId);
			legion.decreaseSiegeGloryPoints(1000);
			PlayerCommonData pcd = MySQLDataBaseLoader.get(PlayerDAO.class).loadPlayerCommonData(oldLegionGeneral);
			if (pcd != null) { // who knows? :D
				for (Player p : World.getInstance().getAllPlayers())
					PacketSendUtility.sendPacket(p, SM_SYSTEM_MESSAGE.STR_MSG_GLORY_POINT_LOSE_PERSONAL(pcd.getName(), 1000));
			}
		}
	  }

	  // If new race is balaur
	  if (SiegeRace.BALAUR == winner.getSiegeRace()) {
		 getSiegeLocation().setLegionId(0);
		 getArtifact().setLegionId(0);
	  }
	  else {
		 Integer topLegionId = winner.getWinnerLegionId();
		 getSiegeLocation().setLegionId(topLegionId != null ? topLegionId : 0);
		 getArtifact().setLegionId(topLegionId != null ? topLegionId : 0);
	  }
   }
   
   private void onDefended() {
  	 SiegeRace loserRace = getSiegeLocation().getRace() != SiegeRace.BALAUR ? (getSiegeLocation().getRace() == SiegeRace.ELYOS ? SiegeRace.ASMODIANS : SiegeRace.ELYOS) : SiegeRace.BALAUR;
	 
	 //Increase fortress occupied count
	 if (getSiegeLocation().getRace() != SiegeRace.BALAUR && getSiegeLocation().getTemplate().getMaxOccupyCount() > 0) {
		getSiegeLocation().increaseOccupiedCount();
	 }
	 
  	 try {
  		 // Players gain buffs for successfully defense / failed capture the fortress
  		 applyWorldBuffs(getSiegeLocation().getRace(), loserRace);
  	 }
  	 catch (Exception e) {
  		 log.error("Error while applying buffs after defense, location " + getSiegeLocation().getLocationId(), e);
  	 }
   }

   private void applyWorldBuffs(SiegeRace wRace, SiegeRace lRace) {
	  final int loserSkillId;
	  final int winnerSkillId;
	  final int floc = getSiegeLocation().getLocationId();
	  final Race winningRace = wRace != SiegeRace.BALAUR ? (wRace == SiegeRace.ELYOS ? Race.ELYOS : Race.ASMODIANS) : null;
	  final Race losingRace = lRace != SiegeRace.BALAUR ? (lRace == SiegeRace.ELYOS ? Race.ELYOS : Race.ASMODIANS) : null;

	  switch (floc) {
	  	case 1131: 
	  		loserSkillId = 0;
	  		winnerSkillId = 12147;
	  		break;
	  	case 1132: 
	  		loserSkillId = 0;
	  		winnerSkillId = 12148;
	  		break;
	  	case 1141: 
	  		loserSkillId = 0;
	  		winnerSkillId = 12149;
	  		break;
	  	case 1221:
	  		loserSkillId = 0;
	  		winnerSkillId = 12075;
	  		break;
	  	case 1231:
	  		loserSkillId = 0;
	  		winnerSkillId = 12076;
	  		break;
	  	case 1241:
	  		loserSkillId = 0;
	  		winnerSkillId = 12077;
	  		break;
	  	case 1251:
	  		loserSkillId = 0;
	  		winnerSkillId = 12074;
	  		break;
	  	case 2011:
	  		loserSkillId = 0;
	  		winnerSkillId = 12155;
	  		break;
	  	case 2021:
	  		loserSkillId = 0;
	  		winnerSkillId = 12156;
	  		break;
	  	case 3011:
	  		loserSkillId = 0;
	  		winnerSkillId = 12157;
	  		break;
	  	case 3021:
	  		loserSkillId = 0;
	  		winnerSkillId = 12158;
	  		break;
	  	default:
	  		return;
	  }

	  World.getInstance().doOnAllPlayers(new Visitor<Player>() {

		 @Override
		 public void visit(Player player) {
			 if (floc == 1131 || floc == 1132 || floc == 1141 || floc == 1221 || floc == 1231 || floc == 1241 || floc == 1251) {
				 if (player.getWorldId() == 400010000) {
					 if (winningRace != null && player.getRace().equals(winningRace)) {
						 SkillEngine.getInstance().applyEffectDirectly(winnerSkillId, player, player, 0);
					 }
					 else if (losingRace != null && player.getRace().equals(losingRace) && loserSkillId != 0) {
						 SkillEngine.getInstance().applyEffectDirectly(loserSkillId, player, player, 0);
					 }
				 }
			 } else if (floc == 2011 || floc == 2021 || floc == 3011 || floc == 3021) {
				 if (player.getWorldId() == 220070000 || player.getWorldId() == 600010000 || player.getWorldId() == 210050000) {
					 if (winningRace != null && player.getRace().equals(winningRace)) {
						 SkillEngine.getInstance().applyEffectDirectly(winnerSkillId, player, player, 0);
					 }
					 else if (losingRace != null && player.getRace().equals(losingRace) && loserSkillId != 0) {
						 SkillEngine.getInstance().applyEffectDirectly(loserSkillId, player, player, 0);
					 }
				 }
			 } else if (floc == 5011 || floc == 6011 || floc == 6021) {
				 if (player.getWorldId() == 600050000 || player.getWorldId() == 600060000) {
					 if (winningRace != null && player.getRace().equals(winningRace)) {
						 SkillEngine.getInstance().applyEffectDirectly(winnerSkillId, player, player, 0);
					 }
					 else if (losingRace != null && player.getRace().equals(losingRace) && loserSkillId != 0) {
						 SkillEngine.getInstance().applyEffectDirectly(loserSkillId, player, player, 0);
					 }
				 }
			 } 
		 }		 
	  });
   }

   protected void giveRewardsToLegion() {
	  try {
		 // We do not give rewards if fortress was captured for first time
	   // Retailcheck: Rewards are given to legion after conquering
		 /*if (isBossKilled()) {
			if (LoggingConfig.LOG_SIEGE)
			   log.info("[SIEGE] > [FORTRESS:" + getSiegeLocationId() + "] [RACE: " + getSiegeLocation().getRace() + "] [LEGION :" + getSiegeLocation().getLegionId() + "] Legion Reward not sending because fortress was captured(siege boss killed).");
			return;
		 } */

		 // Legion with id 0 = not exists?
		 if (getSiegeLocation().getLegionId() == 0) {
			if (LoggingConfig.LOG_SIEGE)
			   log.info("[SIEGE] > [FORTRESS:" + getSiegeLocationId() + "] [RACE: " + getSiegeLocation().getRace() + "] [LEGION :" + getSiegeLocation().getLegionId() + "] Legion Reward not sending because fortress not owned by any legion.");
			return;
		 }

		 List<SiegeLegionReward> legionRewards = getSiegeLocation().getLegionReward();
		 int legionBGeneral = LegionService.getInstance().getLegionBGeneral(getSiegeLocation().getLegionId());
		 if (legionBGeneral != 0) {
			PlayerCommonData BGeneral = MySQLDataBaseLoader.get(PlayerDAO.class).loadPlayerCommonData(legionBGeneral);
			if (LoggingConfig.LOG_SIEGE) {
			   log.info("[SIEGE] > [FORTRESS:" + getSiegeLocationId() + "] [RACE: " + getSiegeLocation().getRace() + "] Legion Reward in process... LegionId:"
					   + getSiegeLocation().getLegionId() + " General Name:" + BGeneral.getName());
			}
			if (legionRewards != null) {
			   for (SiegeLegionReward medalsType : legionRewards) {
				  if (LoggingConfig.LOG_SIEGE) {
					 log.info("[SIEGE] > [Legion Reward to: " + BGeneral.getName() + "] ITEM RETURN "
							 + medalsType.getItemId() + " ITEM COUNT " + medalsType.getCount() * SiegeConfig.SIEGE_MEDAL_RATE);
				  }
				  MailFormatter.sendAbyssRewardMail(getSiegeLocation(), BGeneral, AbyssSiegeLevel.NONE, SiegeResult.PROTECT, System.currentTimeMillis(), medalsType.getItemId(), medalsType.getCount() * SiegeConfig.SIEGE_MEDAL_RATE, 0);

			   }
			}
		 }
	  }
	  catch (Exception e) {
		 log.error("[SIEGE] Error while calculating legion reward for fortress siege. Location:" + getSiegeLocation().getLocationId(), e);
	  }
   }

   protected void calculateLegionGloryPointsRewards() {
  	 try {
  		 int winnerLegionId = getSiegeLocation().getLegionId();
  		 if (winnerLegionId == 0)
  			 return;
  		 int legionBGeneral = LegionService.getInstance().getLegionBGeneral(winnerLegionId);

  		 boolean defenceSuccessful = winnerLegionId == this.oldLegionId;
  		 if (defenceSuccessful) {
  			 if (legionBGeneral != 0) {
  				 List<Integer> deputies = LegionService.getInstance().getMembersByRank(winnerLegionId, LegionRank.DEPUTY);
  				 int gpReward = Math.round(500 / (1 + deputies.size()));
  				 PlayerCommonData BGeneral = MySQLDataBaseLoader.get(PlayerDAO.class).loadPlayerCommonData(legionBGeneral);
  				 if (BGeneral != null) {
  					 GloryPointsService.getInstance().increase(BGeneral.getPlayer(), gpReward);} //TODO ровно 1000
  				 
  				 for (int playerObjId : deputies) {
  					 Player p = World.getInstance().findPlayer(playerObjId);
  					 if (p != null)
  						 GloryPointsService.getInstance().increase(p, gpReward);
  				 }
  			 }
  		 }
  		 else {
  			 if (legionBGeneral != 0) {
  				 PlayerCommonData BGeneral = MySQLDataBaseLoader.get(PlayerDAO.class).loadPlayerCommonData(legionBGeneral);
  				 if (BGeneral != null) {
  					 GloryPointsService.getInstance().increase(BGeneral.getPlayer(), 1000); //TODO ровно 1000
  				 }
  				 Legion legion = LegionService.getInstance().getLegion(winnerLegionId);
  				 legion.increaseSiegeGloryPoints(1000);
  			 }
  		 }
  	 }
  	 catch (Exception e) {
  		 log.error("Error while calculating glory points reward for fortress siege.", e);
  	 }
   }
   
   /**
 	 * Will send rewards to players who participated in this siege.
 	 * 
 	 * @param damageCounter
 	 * @param isWinner
 	 */
 	protected void sendRewardsToParticipatedPlayers(SiegeRaceCounter damage, boolean isWinner) {
 		try {
 			Map<Integer, Long> playerAbyssPoints = damage.getPlayerAbyssPoints();
 			List<Integer> topPlayersIds = Lists.newArrayList(playerAbyssPoints.keySet());
 			SiegeResult result = isBossKilled() ? SiegeResult.OCCUPY : SiegeResult.DEFENDER;
 			
 			int i = 0;
 			List<SiegeReward> playerRewards = getSiegeLocation().getReward();
 			int rewardLevel = 0;			
 			for (SiegeReward topGrade : playerRewards) {
 				AbyssSiegeLevel level = AbyssSiegeLevel.getLevelById(++rewardLevel);
 				for (int rewardedPC = 0; i < topPlayersIds.size() && rewardedPC < topGrade.getTop(); ++i) {
 					Integer playerId = topPlayersIds.get(i);
 					PlayerCommonData pcd = MySQLDataBaseLoader.get(PlayerDAO.class).loadPlayerCommonData(playerId);
 					++rewardedPC;
 					if (isWinner) {
 						Player p = pcd.getPlayer();
 	 					if (p != null) {
 	 						AbyssPointsService.getInstance().increase(p, topGrade.getAp());
 	 					}
						MailFormatter.sendAbyssRewardMail(getSiegeLocation(), pcd, level, result, System.currentTimeMillis(), topGrade.getItemId(),
						   topGrade.getCount(), 0);
						
						if (LoggingConfig.LOG_SIEGE) {
						   log.info("[SIEGE]  > [FORTRESS:" + getSiegeLocationId() + "] [RACE: " + getSiegeLocation().getRace() + "] Player Reward to: " + pcd.getName() + "] ITEM RETURN "
						  + topGrade.getItemId() + " ITEM COUNT " + topGrade.getCount() * SiegeConfig.SIEGE_MEDAL_RATE);
						}
					}
					else {
					   MailFormatter.sendAbyssRewardMail(getSiegeLocation(), pcd, level, SiegeResult.FAIL, System.currentTimeMillis(), 0,
						   0, 0); //TODO: Check Siege Result
					}

 					if (getSiegeLocation().hasValidGpRewards()) {
 						Player p = World.getInstance().findPlayer(playerId);
 						if (p != null)
 							GloryPointsService.getInstance().increase(p, isWinner ? topGrade.getGpForWin() : topGrade.getGpForDefeat());
 					}
 				}
 			}
			if (!isBossKilled()) {
			   result = isWinner ? SiegeResult.EMPTY : SiegeResult.FAIL;
			   while (i < topPlayersIds.size()) {
				  Integer playerId = topPlayersIds.get(i);
				  PlayerCommonData pcd = MySQLDataBaseLoader.get(PlayerDAO.class).loadPlayerCommonData(playerId);
				  //Send Announcement Mails without reward to the rest
				  MailFormatter.sendAbyssRewardMail(getSiegeLocation(), pcd, AbyssSiegeLevel.NONE, result, System.currentTimeMillis(), 0, 0, 0);
				  i++;
			   }
		 }
 		} catch (Exception e) {
 			log.error("[SIEGE] Error while calculating rewards for fortress siege.", e);
 		}
 	}

   @Override
   public boolean isEndless() {
	  return false;
   }

   @Override
   public void addAbyssPoints(Player player, int abysPoints) {
	  getSiegeCounter().addAbyssPoints(player, abysPoints);
   }

   protected ArtifactLocation getArtifact() {
	  return SiegeService.getInstance().getFortressArtifacts().get(getSiegeLocationId());
   }

   protected boolean hasArtifact() {
	  return getArtifact() != null;
   }
   
   public MercenaryLocation getMercenaryLocationByZoneId(int zoneId) {
  	 return activeMercenaryLocs.get(zoneId);
   }
}