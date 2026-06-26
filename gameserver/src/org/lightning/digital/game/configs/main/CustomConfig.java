/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.configs.main;

import com.aionemu.commons.configuration.Property;
import com.aionemu.commons.configuration.transformers.BooleanTransformer;

public class CustomConfig {

	  @Property(key = "cmd.remodel.toll.price", defaultValue = "100")
	  public static int CMD_REMODEL_TOLL_PRICE;
	/**
	 * Enables challenge tasks
	 */
	@Property(key = "gameserver.challenge.tasks.enabled", defaultValue = "false")
	public static boolean CHALLENGE_TASKS_ENABLED;
	
	/**
	 * Show premium account details on login
	 */
	@Property(key = "gameserver.premium.notify", defaultValue = "false")
	public static boolean PREMIUM_NOTIFY;

	/**
	 * Enable announce when a player succes enchant item 15
	 */
	@Property(key = "gameserver.enchant.announce.enable", defaultValue = "true")
	public static boolean ENABLE_ENCHANT_ANNOUNCE;

	/**
	 * Enable speaking between factions
	 */
	@Property(key = "gameserver.chat.factions.enable", defaultValue = "false")
	public static boolean SPEAKING_BETWEEN_FACTIONS;

	/**
	 * Minimum level to use whisper
	 */
	@Property(key = "gameserver.chat.whisper.level", defaultValue = "10")
	public static int LEVEL_TO_WHISPER;

	/**
	 * Allow opposite factions to bind in enemy territories
	 */
	@Property(key = "gameserver.cross.faction.binding", defaultValue = "false")
	public static boolean ENABLE_CROSS_FACTION_BINDING;

	/**
	 * Disable chain trigger rate (chain skill with 100% success)
	 */
	@Property(key = "gameserver.skill.chain.triggerrate", defaultValue = "true")
	public static boolean SKILL_CHAIN_TRIGGERRATE;

	/**
	 * Unstuck delay
	 */
	@Property(key = "gameserver.unstuck.delay", defaultValue = "3600")
	public static int UNSTUCK_DELAY;

	/**
	 * The price for using dye command
	 */
	@Property(key = "gameserver.admin.dye.price", defaultValue = "1000000")
	public static int DYE_PRICE;

	/**
	 * Base Fly Time
	 */
	@Property(key = "gameserver.base.flytime", defaultValue = "60")
	public static int BASE_FLYTIME;

	/**
	 * Friendlist size
	 */
	@Property(key = "gameserver.friendlist.size", defaultValue = "90")
	public static int FRIENDLIST_SIZE;

	/**
	 * Basic Quest limit size
	 */
	@Property(key = "gameserver.basic.questsize.limit", defaultValue = "40")
	public static int BASIC_QUEST_SIZE_LIMIT;

	/**
	 * Basic Quest limit size
	 */
	@Property(key = "gameserver.basic.cubesize.limit", defaultValue = "10")
	public static int BASIC_CUBE_SIZE_LIMIT;
	
	 /**
	 * Npc Cube Expands limit size
	 */
	@Property(key = "gameserver.npcexpands.limit", defaultValue = "5")
	public static int NPC_CUBE_EXPANDS_SIZE_LIMIT;
	
	@Property(key = "gameserver.instance.disabled", defaultValue = "true")
	public static boolean INSTANCE_DISABLED;


	/**
	 * Enable instances mob always aggro player ignore level
	 */
	@Property(key = "gameserver.instances.mob.aggro", defaultValue = "300080000,300090000,300060000")
	public static String INSTANCES_MOB_AGGRO;

	/**
	 * Enable instances cooldown filtring
	 */
	@Property(key = "gameserver.instances.cooldown.filter", defaultValue = "0")
	public static String INSTANCES_COOL_DOWN_FILTER;

	/**
	 * Instances formula
	 */
	@Property(key = "gameserver.instances.cooldown.rate", defaultValue = "1")
	public static int INSTANCES_RATE;

	/**
	 * Enable Kinah cap
	 */
	@Property(key = "gameserver.enable.kinah.cap", defaultValue = "false")
	public static boolean ENABLE_KINAH_CAP;

	/**
	 * Kinah cap value
	 */
	@Property(key = "gameserver.kinah.cap.value", defaultValue = "999999999")
	public static long KINAH_CAP_VALUE;

	/**
	 * Enable AP cap
	 */
	@Property(key = "gameserver.enable.ap.cap", defaultValue = "false")
	public static boolean ENABLE_AP_CAP;

	/**
	 * AP cap value
	 */
	@Property(key = "gameserver.ap.cap.value", defaultValue = "1000000")
	public static long AP_CAP_VALUE;

	/**
	 * Enable GP cap
	 */
	@Property(key = "gameserver.enable.gp.cap", defaultValue = "false")
	public static boolean ENABLE_GP_CAP;
	
	/**
	 * AP cap value
	 */
	@Property(key = "gameserver.gp.cap.value", defaultValue = "1000000")
	public static long GP_CAP_VALUE;
	
	/**
	 * Enable EXP cap
	 */
	@Property(key = "gameserver.enable.exp.cap", defaultValue = "false")
	public static boolean ENABLE_EXP_CAP;

	/**
	 * EXP cap value
	 */
	@Property(key = "gameserver.exp.cap.value", defaultValue = "48000000")
	public static long EXP_CAP_VALUE;

	/**
	 * Enable no AP in mentored group.
	 */
	@Property(key = "gameserver.noap.mentor.group", defaultValue = "false")
	public static boolean MENTOR_GROUP_AP;


	/**
	 * Time in milliseconds in which players are limited for killing one player
	 */
	@Property(key = "gameserver.pvp.dayduration", defaultValue = "86400000")
	public static long PVP_DAY_DURATION;
	
	/**
	 * Allowed Kills in configuered time for full AP. Move to separate config when more pvp options.
	 */
	@Property(key = "gameserver.pvp.maxkills", defaultValue = "5")
	public static int MAX_DAILY_PVP_KILLS;

	/**
	 * Add a reward to player for pvp kills
	 */
	@Property(key = "gameserver.kill.reward.enable", defaultValue = "false")
	public static boolean ENABLE_KILL_REWARD;

	/**
	 * Kills needed for item reward
	 */
	@Property(key = "gameserver.kills.needed1", defaultValue = "5")
	public static int KILLS_NEEDED1;
	@Property(key = "gameserver.kills.needed2", defaultValue = "10")
	public static int KILLS_NEEDED2;
	@Property(key = "gameserver.kills.needed3", defaultValue = "15")
	public static int KILLS_NEEDED3;

	/**
	 * Item Rewards
	 */
	@Property(key = "gameserver.item.reward1", defaultValue = "186000031")
	public static int REWARD1;
	@Property(key = "gameserver.item.reward2", defaultValue = "186000030")
	public static int REWARD2;
	@Property(key = "gameserver.item.reward3", defaultValue = "186000096")
	public static int REWARD3;

	/**
	 * Show dialog id and quest id
	 */
	@Property(key = "gameserver.dialog.showid", defaultValue = "true")
	public static boolean ENABLE_SHOW_DIALOGID;
	
	/**
	 * Enable one kisk restriction
	 */
	@Property(key = "gameserver.kisk.restriction.enable", defaultValue = "true")
	public static boolean ENABLE_KISK_RESTRICTION;

	@Property(key = "gameserver.dispute.enable", defaultValue = "true")
	public static boolean DISPUTE_ENABLED;
	@Property(key = "gameserver.dispute.random.chance", defaultValue = "50")
	public static int DISPUTE_RND_CHANCE;
	@Property(key = "gameserver.dispute.random.schedule", defaultValue = "0 0 2 ? * *")
	public static String DISPUTE_RND_SCHEDULE;
	@Property(key = "gameserver.dispute.fixed.schedule", defaultValue = "0 0 4 ? * *")
	public static String DISPUTE_FXD_SCHEDULE;

	@Property(key = "gameserver.rift.enable", defaultValue = "true")
	public static boolean RIFT_ENABLED;
	@Property(key = "gameserver.rift.duration", defaultValue = "1")
	public static int RIFT_DURATION;
	
	@Property(key = "gameserver.vortex.enable", defaultValue = "true")
	public static boolean VORTEX_ENABLED;
	@Property(key = "gameserver.vortex.brusthonin.schedule", defaultValue = "0 0 16 ? * SAT")
	public static String VORTEX_BRUSTHONIN_SCHEDULE;
	@Property(key = "gameserver.vortex.theobomos.schedule", defaultValue = "0 0 16 ? * SUN")
	public static String VORTEX_THEOBOMOS_SCHEDULE;
	@Property(key = "gameserver.vortex.duration", defaultValue = "1")
	public static int VORTEX_DURATION;

	@Property(key = "gameserver.serialkiller.enable", defaultValue = "true")
	public static boolean SERIALKILLER_ENABLED;
	@Property(key = "gameserver.serialkiller.handledworlds", defaultValue = "210020000,210040000,210050000,210070000,220020000,220040000,220070000,220080000")
	public static String SERIALKILLER_WORLDS = "";
	@Property(key = "gameserver.serialkiller.kills.refresh", defaultValue = "10")
	public static int SERIALKILLER_REFRESH;
	@Property(key = "gameserver.serialkiller.kills.decrease", defaultValue = "1")
	public static int SERIALKILLER_DECREASE;
	@Property(key = "gameserver.serialkiller.level.diff", defaultValue = "5")
	public static int SERIALKILLER_LEVEL_DIFF;
	@Property(key = "gameserver.serialkiller.1st.rank.kills", defaultValue = "1")
	public static int KILLER_1ST_RANK_KILLS;
	@Property(key = "gameserver.serialkiller.2nd.rank.kills", defaultValue = "10")
	public static int KILLER_2ND_RANK_KILLS;
	@Property(key = "gameserver.serialkiller.3nd.rank.kills", defaultValue = "30")
	public static int KILLER_3ND_RANK_KILLS;
		
	@Property(key = "gameserver.reward.service.enable", defaultValue = "false")
	public static boolean ENABLE_REWARD_SERVICE;
	
	/**
	 * Limits Config
	 */
	@Property(key = "gameserver.limits.enable", defaultValue = "true")
	public static boolean LIMITS_ENABLED;

	@Property(key = "gameserver.limits.update", defaultValue = "0 0 0 * * ?")
	public static String LIMITS_UPDATE;

	@Property(key = "gameserver.chat.text.length", defaultValue = "150")
	public static int MAX_CHAT_TEXT_LENGHT;

	@Property(key = "gameserver.abyssxform.afterlogout", defaultValue = "false")
	public static boolean ABYSSXFORM_LOGOUT;

	@Property(key = "gameserver.instance.duel.enable", defaultValue = "true")
	public static boolean INSTANCE_DUEL_ENABLE;

	@Property(key = "gameserver.ride.restriction.enable", defaultValue = "true")
	public static boolean ENABLE_RIDE_RESTRICTION;
	
	@Property(key = "gameserver.quest.questdatakills", defaultValue = "true")
	public static boolean QUESTDATA_MONSTER_KILLS;

	@Property(key = "gameserver.commands.admin.dot.enable", defaultValue = "false")
	public static boolean ENABLE_ADMIN_DOT_COMMANDS;

	/**
	 * Enables sell apitems
	 */
	@Property(key = "gameserver.selling.apitems.enabled", defaultValue = "true")
	public static boolean SELLING_APITEMS_ENABLED;
	
	@Property(key = "character.deletion.time.minutes", defaultValue = "5")
	public static int CHARACTER_DELETION_TIME_MINUTES;
	
	@Property(key = "autogroup.requests.cancelling.allowed", defaultValue = "true")
	public static boolean AUTOGROU_REQUESTS_CANCELLING_ALLOWED;
    
    @Property(key = "gameserver.req.stigmaStone", defaultValue = "true")
	public static boolean REQ_STIGMA_STONE;
    
    @Property(key = "online.godstone.disabled", defaultValue = "false")
    public static boolean GODSTONE_DISABLED;
    
    @Property(key = "godstone.reduse.rate", defaultValue = "2")
    public static int GOD_STONE_REDUCE_RATE;
    
    @Property(key = "online.time.bonus.enabled", defaultValue = "false")
    public static boolean ONLINE_BONUSES_ENABLED;
    
    @Property(key = "online.time.bonus.lifetime", defaultValue = "5")
    public static int ONLINE_BONUSES_LIFETIME;
    
	@Property(key = "gameserver.figature.enable", defaultValue = "true")
	public static boolean FATIGUE_SYSTEM_ENABLED;
	
	@Property(key = "gameserver.atreian.passport.enable", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean ATREIAN_PASSPORT_ENABLE;
	
	@Property(key = "gameserver.ban.event.for.new.players.minutes", defaultValue = "60")
	public static int BAN_EVENT_FOR_NEW_PLAYERS_MINUTES;
}