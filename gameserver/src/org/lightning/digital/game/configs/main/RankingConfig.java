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

/**
 * @author Sarynth
 */
public class RankingConfig {

	@Property(key = "gameserver.topranking.updaterule", defaultValue = "0 0 0 * * ?")
	public static String TOP_RANKING_UPDATE_RULE;
	
	@Property(key = "gameserver.topranking.daily.gploss.time", defaultValue = "0 0 12 * * ?")
	public static String TOP_RANKING_DAILY_GP_LOSS_TIME;
	
	@Property(key = "gameserver.topranking.small.cache", defaultValue = "false")
	public static boolean TOP_RANKING_SMALL_CACHE;
	
	@Property(key = "gameserver.topranking.max.offline.days", defaultValue = "0")
	public static int TOP_RANKING_MAX_OFFLINE_DAYS;
	
	@Property(key = "ladder.topranking.updaterule", defaultValue = "0 0 0 * * ?")
	public static String LADDER_TOP_RANKING_UPDATE_RULE;
	
	@Property(key = "ladder.topranking.small.cache", defaultValue = "false")
	public static boolean LADDER_TOP_RANKING_SMALL_CACHE;
	
	@Property(key = "ladder.topranking.max.offline.days", defaultValue = "0")
	public static int LADDER_TOP_RANKING_MAX_OFFLINE_DAYS;
}
