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
package org.lightning.digital.game.handlers.ai.customSpawns;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lightning.digital.game.controllers.attack.AggroInfo;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.LetterType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.network.aion.serverpackets.SM_SHOW_NPC_ON_MAP;
import org.lightning.digital.game.services.mail.SystemMailService;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author ViAl
 *
 */
@AIName("custom_raid_boss")
public class CustomRaidBossAI2 extends AggressiveNpcAI2 {
	
	private static final int WINNER_BUFF_ID = 12136;
	private static final int WINNER_BUFF_DURATION = 7 * 60 * 60 * 1000;
	private Map<Integer, Player> rewardedPlayers = new HashMap<Integer,Player>();
	
	@Override
	protected void handleDied() {
		reward();
		super.handleDied();
	}
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		for(Player p : World.getInstance().getAllPlayers())
			PacketSendUtility.sendPacket(p, new SM_SHOW_NPC_ON_MAP(p, getOwner().getNpcId(), getOwner().getWorldId(), getOwner().getX(), getOwner().getY(), getOwner().getZ()));
	}

	private void reward() {
		int elyosDmg = getDamageForRace(Race.ELYOS);
		int asmosDmg = getDamageForRace(Race.ASMODIANS);
		Race winnerRace = elyosDmg > asmosDmg ? Race.ELYOS : Race.ASMODIANS;
		rewardTopDamagers(winnerRace);
		rewardParticipants(winnerRace);
		rewardPlayersInLocation(winnerRace);
		sendItemRewardsForWin(winnerRace);
		sendItemRewardsForLose(winnerRace);
		rewardedPlayers.clear();
	}
	
	private void rewardTopDamagers(Race winnerRace) {
		int i = 0;
		for (Player p : getTopDamagers(winnerRace)) {
			if (i < 10) {
				GloryPointsService.getInstance().increase(p, 300);
				rewardedPlayers.put(p.getObjectId(), p);
			} else if (i < 40) {
				GloryPointsService.getInstance().increase(p, 100);
				rewardedPlayers.put(p.getObjectId(), p);
			}
			i++;
		}
	}
	
	private void rewardParticipants(Race winnerRace) {
		for(AggroInfo aggro : getOwner().getAggroList().getList()) {
			if(aggro.getAttacker() instanceof Player && !rewardedPlayers.containsKey(aggro.getAttacker().getObjectId())) {
				if(((Player) aggro.getAttacker()).getRace() == winnerRace) {
					GloryPointsService.getInstance().increase((Player) aggro.getAttacker(), 100);
					rewardedPlayers.put(aggro.getAttacker().getObjectId(), (Player) aggro.getAttacker());
				}
			}
		}
	}
	
	private void rewardPlayersInLocation(Race winnerRace) {
		for(Player p : getOwner().getPosition().getWorldMapInstance().getPlayersInside()) {
			if(p.getRace() == winnerRace) {
				if(!rewardedPlayers.containsKey(p.getObjectId())) {
					GloryPointsService.getInstance().increase(p, 70);
					rewardedPlayers.put(p.getObjectId(), p);
				}
				SkillEngine.getInstance().applyEffectDirectly(WINNER_BUFF_ID, p, p, WINNER_BUFF_DURATION);
			}
			else {
				if(!rewardedPlayers.containsKey(p.getObjectId())) {
					GloryPointsService.getInstance().increase(p, 50);
					rewardedPlayers.put(p.getObjectId(), p);
				}
			}
		}
	}
	
	private void sendItemRewardsForWin(Race winnerRace) {
		int pcount = countPlayers(winnerRace);
		for(Player p : getOwner().getPosition().getWorldMapInstance().getPlayersInside()) {
			if(p.getRace() == winnerRace) {
				SystemMailService.getInstance().sendMail("AIONMIX", p.getName(), "Reward for raid boss!", "...", 162000124, getItemCount(5000, pcount), 0, LetterType.EXPRESS);
				SystemMailService.getInstance().sendMail("AIONMIX", p.getName(), "Reward for raid boss!", "...", 186000389, getItemCount(500, pcount), 0, LetterType.EXPRESS);
				SystemMailService.getInstance().sendMail("AIONMIX", p.getName(), "Reward for raid boss!", "...", 166500002, getItemCount(500, pcount), 0, LetterType.EXPRESS);
				SystemMailService.getInstance().sendMail("AIONMIX", p.getName(), "Reward for raid boss!", "...", 166020000, getItemCount(1000, pcount), 0, LetterType.EXPRESS);
				SystemMailService.getInstance().sendMail("AIONMIX", p.getName(), "Reward for raid boss!", "...", 164002111, getItemCount(5000, pcount), 0, LetterType.EXPRESS);
			}
		}
	}
	
	private void sendItemRewardsForLose(Race winnerRace) {
		int pcount = countPlayers(winnerRace == Race.ELYOS ? Race.ASMODIANS : Race.ELYOS);
		for(Player p : getOwner().getPosition().getWorldMapInstance().getPlayersInside()) {
			if(p.getRace() != winnerRace) {
				SystemMailService.getInstance().sendMail("AIONMIX", p.getName(), "Reward for raid boss!", "...", 162000124, getItemCount(3000, pcount), 0, LetterType.EXPRESS);
				SystemMailService.getInstance().sendMail("AIONMIX", p.getName(), "Reward for raid boss!", "...", 164002111, getItemCount(3000, pcount), 0, LetterType.EXPRESS);
				SystemMailService.getInstance().sendMail("AIONMIX", p.getName(), "Reward for raid boss!", "...", 166020000, getItemCount(300, pcount), 0, LetterType.EXPRESS);
			}
		}
	}
	
	private int countPlayers(Race race) {
		int count = 0;
		for(Player p : getOwner().getPosition().getWorldMapInstance().getPlayersInside())
			if(p.getRace() == race)
				count++;
		return count;
	}
	
	private int getItemCount(int itemsAvailable, int onlinePlayers) {
		int count = itemsAvailable / onlinePlayers;
		if(count <= 0)
			count = 1;
		return count;
	}
	
	private List<Player> getTopDamagers(Race race) {
		List<Player> resultList = new ArrayList<Player>();
		Collection<AggroInfo> aggro = getOwner().getAggroList().getList();
		List<AggroInfoComparable> comp = new ArrayList<AggroInfoComparable>();
		for(AggroInfo ai : aggro) {
			if(ai.getAttacker() instanceof Player && ((Player)ai.getAttacker()).getRace() == race)
				comp.add(new AggroInfoComparable(ai));
		}
		Collections.sort(comp);
		for(AggroInfoComparable aic : comp)
			resultList.add((Player) aic.getInfo().getAttacker());
		
		return resultList;
	}
	
	private int getDamageForRace(Race race) {
		int damage = 0;
		for(AggroInfo ai : getOwner().getAggroList().getList()) {
			if(ai.getAttacker() instanceof Player) {
				Player p = (Player) ai.getAttacker();
				if(p.getRace() == race)
					damage += ai.getDamage();
			}
			else if (ai.getAttacker() instanceof PlayerGroup) {
				if(((PlayerGroup) ai.getAttacker()).getRace() == race)
					damage += ai.getDamage();
			}
		}
		return damage;
	}
	
	private static class AggroInfoComparable implements Comparable<Object> {

		private AggroInfo info;
		
		public AggroInfoComparable(AggroInfo info) {
			this.info = info;
		}
		
		public AggroInfo getInfo() {
			return this.info;
		}
		
		@Override
		public int compareTo(Object o) {
			AggroInfoComparable obj = (AggroInfoComparable) o;
			if(obj.getInfo().getDamage() > this.info.getDamage())
				return 1;
			else if(obj.getInfo().getDamage() < this.info.getDamage())
				return -1;
			else
				return 0;
		}
		
	}

}
