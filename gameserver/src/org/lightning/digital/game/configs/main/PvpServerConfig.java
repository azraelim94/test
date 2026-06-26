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
package org.lightning.digital.game.configs.main;

import com.aionemu.commons.configuration.Property;
import com.aionemu.commons.configuration.transformers.BooleanTransformer;
import com.aionemu.commons.configuration.transformers.FloatTransformer;
import com.aionemu.commons.configuration.transformers.IntegerTransformer;
import com.aionemu.commons.configuration.transformers.StringTransformer;


/**
 * @author WeRn
 *
 */
public class PvpServerConfig {
	
	/*
	 * General Section:
	 */
	@Property(key = "pvp.server.enabled", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean PVP_SERVER_ENABLED;
	
	/**
	 * Playerm settings:
	 */
	@Property(key = "pvp.server.unlimited.items.enabled", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean UNLIMITED_ITEMS_ENABLED;
	
	@Property(key = "pvp.server.bandit.service.enabled", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean BANDIT_SERVICE_ENABLED;

	/**
	 * 
	 * NOOBS SECTION
	 * 
	 */
	@Property(key = "noobs.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean NOOBS_ENABLED;
	
	@Property(key = "noobs.status.duration.days", defaultValue = "7", propertyTransformer = IntegerTransformer.class)
	public static int NOOBS_STATUS_DURATION_DAYS;
	
	@Property(key = "noobs.expand.cube", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean NEW_CHARACTERS_EXPAND_CUBE;
	
	@Property(key = "noobs.max.level", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean NEW_CHARACTERS_MAX_LEVEL;
	
	@Property(key = "noobs.max.stigma.open", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean NEW_CHARACTERS_MAX_STIGMA;

	@Property(key = "noobs.fullcrafting.skills", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean NEW_CHARACTERS_FULL_CRAFTING_SKILLS;

	@Property(key = "noobs.increased.abyss.rank", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean NEW_CHARACTERS_INCREASED_ABYSS_RANK;

	@Property(key = "noobs.add.starting.items", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean NEW_CHARACTERS_ADD_STARTING_ITEMS;

	@Property(key = "noobs.infinite.scrolls.and.potions", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean NEW_CHARACTERS_INFINITE_SCROLLS_AND_POTIONS;

	@Property(key = "noobs.asmos.starting.point", defaultValue = "120010000 1467 1400 178 28", propertyTransformer = StringTransformer.class)
	public static String NEW_CHARACTERS_ASMOS_STARTING_POINT;

	@Property(key = "noobs.elyos.starting.point", defaultValue = "110010000 1442 1638 573 105", propertyTransformer = StringTransformer.class)
	public static String NEW_CHARACTERS_ELYOS_STARTING_POINT;
	
	@Property(key = "noobs.max.hp.increase", defaultValue = "0", propertyTransformer = IntegerTransformer.class)
	public static int NOOBS_MAX_HP_INCREASE;
	
	@Property(key = "noobs.legions.enabled", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean NOOBS_LEGIONS_ENABLED;
	
	@Property(key = "noobs.asmo.legion.name", defaultValue = "Novice Asmodians", propertyTransformer = StringTransformer.class)
	public static String NOOBS_ASMO_LEGION_NAME;
	
	@Property(key = "noobs.elyos.legion.name", defaultValue = "Novice Elyos", propertyTransformer = StringTransformer.class)
	public static String NOOBS_ELYOS_LEGION_NAME;
	
	@Property(key = "noobs.legions.announce", defaultValue = "Legion for novice players of your race.", propertyTransformer = StringTransformer.class)
	public static String NOOBS_LEGIONS_ANNOUNCE;
	
	@Property(key = "noobs.send.guide", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean NOOBS__SEND_GUIDE;
	
	/**
	 * 
	 * ENTERWORLD SECTION
	 * 
	 */
	@Property(key = "announce.player.enter.world", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean ANNOUNCE_PLAYER_ENTER_WORLD;
	
	@Property(key = "send.language.choose.dialog", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean SEND_LANGUAGE_CHOOSE_DIALOG;
	
	@Property(key = "send.sound.choose.dialog", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean SEND_SOUND_CHOOSE_DIALOG;
	
	@Property(key = "motd.russian", defaultValue = "", propertyTransformer = StringTransformer.class)
	public static String MOTD_RUSSIAN;
	
	@Property(key = "motd.english", defaultValue = "false", propertyTransformer = StringTransformer.class)
	public static String MOTD_ENGLISH;
	
	@Property(key = "motd.china", defaultValue = "false", propertyTransformer = StringTransformer.class)
	public static String MOTD_CHINA;
	/**
	 * 
	 * MMR SECTION
	 * 
	 */
	@Property(key = "mmr.max.points.win", defaultValue = "50", propertyTransformer = IntegerTransformer.class)
	public static int MMR_MAX_POINTS_WIN;
	
	@Property(key = "mmr.gain.ratio", defaultValue = "400", propertyTransformer = IntegerTransformer.class)
	public static int MMR_GAIN_RATIO;
	
	@Property(key = "mmr.win.ratio", defaultValue = "1", propertyTransformer = FloatTransformer.class)
	public static float MMR_WIN_RATIO;
	
	@Property(key = "mmr.draw.ratio", defaultValue = "0.5", propertyTransformer = FloatTransformer.class)
	public static float MMR_DRAW_RATIO;
	
	@Property(key = "mmr.defeat.ratio", defaultValue = "0", propertyTransformer = FloatTransformer.class)
	public static float MMR_DEFEAT_RATIO;
	/**
	 * 
	 * EVENTS SECTION
	 * 
	 */
	@Property(key = "announce.registration.on.event", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean ANNOUNCE_REGISTRATION_ON_EVENT;
	
	@Property(key = "announce.event.readiness", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean ANNOUNCE_EVENT_READINESS;
	
	@Property(key = "announce.team.readiness", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean ANNOUNCE_TEAM_READINESS;
	/**
	 * 
	 * DIFFERENT SECTION
	 * 
	 */
	@Property(key = "packetbroadcaster.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean PACKETBROADCASTER_ENABLED;
	
	@Property(key = "achievements.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean ACHIEVEMENTS_ENABLED;
	
	@Property(key = "craft.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean CRAFT_ENABLED;
	
	@Property(key = "godstones.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean GODSTONES_ENABLED;
	
	@Property(key = "character.details.always.opened", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean CHARACTER_DETAILS_ALWAYS_OPENED;
	
	@Property(key = "increased.rank.limits", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean INCREASED_RANK_LIMITS;

	@Property(key = "online.time.bonus.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean ONLINE_BONUSES_ENABLED;

	@Property(key = "online.time.bonus.lifetime", defaultValue = "5", propertyTransformer = IntegerTransformer.class)
	public static int ONLINE_BONUSES_LIFETIME;

	@Property(key = "lottery.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean LOTTERY_ENABLED;

	@Property(key = "lottery.end.expression", defaultValue = "0 */59 * ? * *", propertyTransformer = StringTransformer.class)
	public static String LOTTERY_END_EXPRESSION;

	@Property(key = "lottery.bets.values", defaultValue = "10,20,30,50", propertyTransformer = StringTransformer.class)
	public static String LOTTERY_BETS_VALUES;

	@Property(key = "lottery.min.players.required", defaultValue = "2", propertyTransformer = IntegerTransformer.class)
	public static int LOTTERY_MIN_PLAYERS_REQUIRED;
	
	@Property(key = "lottery.bet.type", defaultValue = "toll", propertyTransformer = StringTransformer.class)
	public static String LOTTERY_BET_TYPE;

	@Property(key = "influence.pvpbonus.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean INFLUENCE_PVPBONUS_ENABLED;

	@Property(key = "conspiracy.system.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean CONSPIRACY_SYSTEM_ENABLED;

	@Property(key = "godstone.reduse.rate", defaultValue = "2", propertyTransformer = IntegerTransformer.class)
	public static int GOD_STONE_REDUCE_RATE;
	
	@Property(key = "star1officer.gp.loss.per.day", defaultValue = "7", propertyTransformer = IntegerTransformer.class)
	public static int STAR1_OFFICER_GP_LOSS;
	
	@Property(key = "star2officer.gp.loss.per.day", defaultValue = "14", propertyTransformer = IntegerTransformer.class)
	public static int STAR2_OFFICER_GP_LOSS;
	
	@Property(key = "star3officer.gp.loss.per.day", defaultValue = "28", propertyTransformer = IntegerTransformer.class)
	public static int STAR3_OFFICER_GP_LOSS;
	
	@Property(key = "star4officer.gp.loss.per.day", defaultValue = "49", propertyTransformer = IntegerTransformer.class)
	public static int STAR4_OFFICER_GP_LOSS;
	
	@Property(key = "star5officer.gp.loss.per.day", defaultValue = "107", propertyTransformer = IntegerTransformer.class)
	public static int STAR5_OFFICER_GP_LOSS;
	
	@Property(key = "general.gp.loss.per.day", defaultValue = "119", propertyTransformer = IntegerTransformer.class)
	public static int GENERAL_GP_LOSS;
	
	@Property(key = "greatgeneral.gp.loss.per.day", defaultValue = "122", propertyTransformer = IntegerTransformer.class)
	public static int GREAT_GENERAL_GP_LOSS;
	
	@Property(key = "commander.gp.loss.per.day", defaultValue = "127", propertyTransformer = IntegerTransformer.class)
	public static int COMMANDER_GP_LOSS;
	
	@Property(key = "supremecommander.gp.loss.per.day", defaultValue = "147", propertyTransformer = IntegerTransformer.class)
	public static int SUPREME_COMMANDER_GP_LOSS;
	
	@Property(key = "kill.series.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean KILL_SERIES_ENABLED;
	
	@Property(key = "guru.service.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean GURU_SERVICE_ENABLED;
	
	@Property(key = "guru.setter.expression", defaultValue = "0 00 21 * * ?", propertyTransformer = StringTransformer.class)
	public static String GURU_SETTER_EXPRESSION;
	
	@Property(key = "loot.with.full.inventory.enabled", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean LOOT_WITH_FULL_INVENTORY;
	
	@Property(key = "charge.disable.rank.condition", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean CHARGE_DISABLE_RANK_CONDITION;
	
	
	
	@Property(key = "pvp.config.atrein.passport.only.premium", defaultValue = "true", propertyTransformer = BooleanTransformer.class)
	public static boolean ATREIAN_PASSPORT_ONLY_PREMIUM;
	
	@Property(key = "pvp.config.avatar.skill.item.need", defaultValue = "false", propertyTransformer = BooleanTransformer.class)
	public static boolean AVATAR_SKILL_NEED_ITEM;
  
}
