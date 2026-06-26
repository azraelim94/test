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
package org.lightning.digital.game.handlers.adminCommands;

import org.lightning.digital.game.controllers.attack.AggroInfo;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.engines.spawn.models.ClusteredNpc;
import org.lightning.digital.game.model.CreatureType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Gatherable;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.npcFaction.ENpcFactionQuestState;
import org.lightning.digital.game.model.gameobjects.player.npcFaction.NpcFaction;
import org.lightning.digital.game.model.gameobjects.siege.SiegeNpc;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.model.templates.walker.WalkerTemplate;
import org.lightning.digital.game.restrictions.RestrictionsManager;
import org.lightning.digital.game.services.TownService;
import org.lightning.digital.game.services.TribeRelationService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.PositionUtil;

/**
 * @author WeRn
 *
 */
@AdminCommandName("info")
public class InfoAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		VisibleObject target = player.getTarget();
		
		if (target instanceof Player) {
			Player p = (Player) target;
			PacketSendUtility.sendMessage(player, "[Info about " + p.getName() +"]"
				+ "\nPlayer Id: " + p.getObjectId()
				+ "\nMap ID: " + p.getWorldId()
				+ "\nX: " + p.getPosition().getX() + " / Y: " + p.getPosition().getY()
				+ " / Z: " + p.getPosition().getZ() + " / Heading: " + p.getPosition().getHeading()
				+ "\n Town ID: "+TownService.getInstance().getTownResidence(p)
				+ "\n Tribe: "+ p.getTribe()
				+ "\n TribeBase: "+ p.getBaseTribe());

			PacketSendUtility.sendMessage(player, "[Stats]"
				+ "\nPvP attack: " + p.getGameStats().getStat(StatEnum.PVP_ATTACK_RATIO, 0).getCurrent() * 0.1f + "%"
				+ "\nPvP p. attack: " + p.getGameStats().getStat(StatEnum.PVP_ATTACK_RATIO_PHYSICAL, 0).getCurrent() * 0.1f + "%"
				+ "\nPvP m. attack: " + p.getGameStats().getStat(StatEnum.PVP_ATTACK_RATIO_MAGICAL, 0).getCurrent() * 0.1f + "%"
				+ "\nPvP defend: " + p.getGameStats().getStat(StatEnum.PVP_DEFEND_RATIO, 0).getCurrent() * 0.1f + "%"
				+ "\nPvP p. defend: " + p.getGameStats().getStat(StatEnum.PVP_DEFEND_RATIO_PHYSICAL, 0).getCurrent() * 0.1f + "%"
				+ "\nPvP m. defend: " + p.getGameStats().getStat(StatEnum.PVP_DEFEND_RATIO_MAGICAL, 0).getCurrent() * 0.1f + "%"
				+ "\nCast Time Boost: +" + (p.getGameStats().getStat(StatEnum.BOOST_CASTING_TIME, 1000).getCurrent() * 0.1f - 100) + "%"
				+ "\nAttack Speed: " + p.getGameStats().getAttackSpeed().getCurrent() * 0.001f
				+ "\nMovement Speed: " + p.getGameStats().getMovementSpeedFloat()
				+ "\n----------Main Hand------------\nAttack: " + p.getGameStats().getMainHandPAttack().getCurrent()
				+ "\nAccuracy: " + p.getGameStats().getMainHandPAccuracy().getCurrent()
				+ "\nCritical: " + p.getGameStats().getMainHandPCritical().getCurrent()
				+ "\n------------Off Hand------------\nAttack: " + p.getGameStats().getOffHandPAttack().getCurrent()
				+ "\nAccuracy: " + p.getGameStats().getOffHandPAccuracy().getCurrent()
				+ "\nCritical: " + p.getGameStats().getOffHandPCritical().getCurrent()
				+ "\n-------------Magical-------------\nAttack: " + p.getGameStats().getMainHandMAttack().getCurrent()
				+ "\nAccuracy: " + p.getGameStats().getMAccuracy().getCurrent()
				+ "\nCritical: " + p.getGameStats().getMCritical().getCurrent()
				+ "\nBoost: " + p.getGameStats().getMBoost().getCurrent()
				+ "\n-------------Protect--------------\nPhysical Defence: " + p.getGameStats().getPDef().getCurrent()
				+ "\nBlock: " + p.getGameStats().getBlock().getCurrent()
				+ "\nParry: " + p.getGameStats().getParry().getCurrent()
				+ "\nEvasion: " + p.getGameStats().getEvasion().getCurrent()
				+ "\nMagic Resist: " + p.getGameStats().getMResist().getCurrent());

			for (int i = 0; i < 2; i++) {
				NpcFaction faction = p.getNpcFactions().getActiveNpcFaction(i == 0);
				if (faction != null) {
					PacketSendUtility.sendMessage(player, p.getName() + " have join to " + (i == 0 ? "mentor" : "daily") + " faction: " + DataManager.NPC_FACTIONS_DATA.getNpcFactionById(faction.getId()).getName()
						+ "\nCurrent quest state: " + faction.getState().name()
						+ (faction.getState().equals(ENpcFactionQuestState.COMPLETE) ? ("\nNext after: " + ((faction.getTime() - System.currentTimeMillis() / 1000) / 3600f) + " h.") : ""));
				}
			}
			PacketSendUtility.sendMessage(player, "[Life stats]"
												 + "\nisAlive: " + !p.getLifeStats().isAlreadyDead()
												 + "\nHP: " + p.getLifeStats().getCurrentHp() + " / " + p.getLifeStats().getMaxHp()
												 + "\nMP: " + p.getLifeStats().getCurrentMp() + " / " + p.getLifeStats().getMaxMp());
			PacketSendUtility.sendMessage(player, "[Current Zone Info]"
					+ "\nPvP: " + p.isInsidePvPZone());
		}
		else if (target instanceof Summon) {
			Summon summon = (Summon) player.getTarget();
			PacketSendUtility.sendMessage(player, "[Current Zone Info]"
					+ "\nPvP: " + summon.isInsidePvPZone());

			int asmoDmg = 0;
			int elyDmg = 0;
			int npcDmg = 0;
			PacketSendUtility.sendMessage(player, "[AgroList]");
			for (AggroInfo ai : summon.getAggroList().getList()) {
				if (!(ai.getAttacker() instanceof Creature))
					continue;
				Creature master = ((Creature) ai.getAttacker()).getMaster();
				if (master == null)
					continue;
				if (master instanceof Player) {
					Player pp = (Player) master;
					PacketSendUtility.sendMessage(pp, "Name: " + pp.getName() + " Dmg: " + ai.getDamage());
					if (pp.getRace() == Race.ASMODIANS)
						asmoDmg += ai.getDamage();
					else
						elyDmg += ai.getDamage();
				}
				else
					npcDmg += ai.getDamage();
			}
			PacketSendUtility.sendMessage(player, "[TotalDmg]" + "\n(A) Dmg: " + asmoDmg + "\n(E) Dmg: " + elyDmg + "\n(N) Dmg: " + npcDmg);
		}
		else if (target instanceof Npc) {
			Npc npc = (Npc) player.getTarget();
			PacketSendUtility.sendMessage(player,
				"[Info about target]" 
					+ "\nName: " + npc.getName() 
					+ "\nId: " + npc.getNpcId() + " / ObjectId: " + player.getTarget().getObjectId() + " / StaticId: " + npc.getSpawn().getStaticId()
					+ "\nMap ID: " + player.getTarget().getWorldId()
					+ "\nX: " + player.getTarget().getX() + " / Y: " + player.getTarget().getY()
					+ " / Z: " + player.getTarget().getZ() + " / Heading: " + player.getTarget().getHeading()
					+ " / Angle: " + PositionUtil.getAngleToTarget(player, player.getTarget()) + " \n Town ID:"+TownService.getInstance().getTownIdByPosition((Creature) target));
			if (npc instanceof SiegeNpc){
				SiegeNpc siegeNpc = (SiegeNpc)npc;
				PacketSendUtility.sendMessage(player,
					"[Siege info]" + "\nSiegeId: "+ siegeNpc.getSiegeId() + "\nSiegeRace: "+ siegeNpc.getSiegeRace());
			}
			PacketSendUtility.sendMessage(player, "Tribe: " + npc.getTribe()
				+ "\n TribeBase: " + npc.getBaseTribe()
				+ "\nRace: " + npc.getObjectTemplate().getRace()
				+ "\nNpcType: " + CreatureType.getCreatureType(npc.getType(player))
				+
				"\nTemplateType: "
				+ npc.getObjectTemplate().getNpcTemplateType().name() + "\nAbyssType: "
				+ npc.getObjectTemplate().getAbyssNpcType().name() + "\nAI: " + npc.getAi2().getName() + "\n NpcRating: "+npc.getObjectTemplate().getRating().name());
			PacketSendUtility.sendMessage(
					player,
				"[Relations to target]" + "\nisEnemy: " + player.isEnemy(npc) + "\ncanAttack: "
					+ RestrictionsManager.canAttack(player, target) + "\n[Relations to you]" + "\nisEnemy: " + npc.isEnemy(player)
					+ "\nisAggressive: " + TribeRelationService.isAggressive(npc, player));
			PacketSendUtility.sendMessage(player, "[Life stats]" + "\nHP: " + npc.getLifeStats().getCurrentHp()
				+ " / " + npc.getLifeStats().getMaxHp() + "\nMP: " + npc.getLifeStats().getCurrentMp()
				+ " / " + npc.getLifeStats().getMaxMp()
				+ "\nXP: " + npc.getObjectTemplate().getStatsTemplate().getMaxXp());
			PacketSendUtility.sendMessage(player, "[Sense range]" + "\nRadius: " + npc.getAggroRange()
				+ "\nSide: " + npc.getObjectTemplate().getBoundRadius().getSide() + " / Front: " + npc.getObjectTemplate().getBoundRadius().getFront()
				+ "\nDirectional bound: " + PositionUtil.getDirectionalBound(npc, player, true)
				+ "\nDistance: " + (npc.getAggroRange() + PositionUtil.getDirectionalBound(npc, player, true))
				+ "\nCollision: " + (npc.getAggroRange() - npc.getCollision()));

			PacketSendUtility.sendMessage(player, "[Current Zone Info]"
					+ "\nPvP: " + npc.isInsidePvPZone());

			int asmoDmg = 0;
			int elyDmg = 0;
			int npcDmg = 0;
			PacketSendUtility.sendMessage(player, "[AgroList]");
			for (AggroInfo ai : npc.getAggroList().getList()) {
				if (!(ai.getAttacker() instanceof Creature))
					continue;
				Creature master = ((Creature) ai.getAttacker()).getMaster();
				if (master == null)
					continue;
				if (master instanceof Player) {
					Player p = (Player) master;
					PacketSendUtility.sendMessage(player, "Name: " + p.getName() + " Dmg: " + ai.getDamage());
					if (p.getRace() == Race.ASMODIANS)
						asmoDmg += ai.getDamage();
					else
						elyDmg += ai.getDamage();
				}
				else
					npcDmg += ai.getDamage();
			}
			PacketSendUtility.sendMessage(player, "[TotalDmg]" + "\n(A) Dmg: " + asmoDmg + "\n(E) Dmg: " + elyDmg + "\n(N) Dmg: " + npcDmg);
			if (npc.getSpawn().getWalkerId() != null)
			{
				WalkerTemplate template = DataManager.WALKER_DATA.getWalkerTemplate(npc.getSpawn().getWalkerId());
				if (template != null) {
					PacketSendUtility.sendMessage(player, "[Route]" + "\nRouteId: " + npc.getSpawn().getWalkerId() + " (Reversed: "
						+ template.isReversed() + ")" + "\nRandomWalk: " + npc.getSpawn().getRandomWalk());
					if (npc.getWalkerGroup() != null) {
						ClusteredNpc snpc = npc.getWalkerGroup().getClusterData(npc);
						PacketSendUtility.sendMessage(player, "[Group]" + "\nType: " + npc.getWalkerGroup().getWalkType() + 
							" / XDelta: " + snpc.getXDelta() + " / YDelta: " + snpc.getYDelta() + " / Index: " + snpc.getWalkerIndex());						
					}
				}
			}
		}
		else if (target instanceof Gatherable) {
			Gatherable gather = (Gatherable) target;
			PacketSendUtility.sendMessage(player, "[Info about gather]\n" + "Name: " + gather.getName()
				+ "\nId: " + gather.getObjectTemplate().getTemplateId() + " / ObjectId: " + player.getTarget().getObjectId()
				+ "\nMap ID: " + player.getTarget().getWorldId()
				+ "\nX: " + player.getTarget().getX() + " / Y: " + player.getTarget().getY() + " / Z: " + player.getTarget().getZ()
				+ " / Heading: " + player.getTarget().getHeading());
		}
	}

}
