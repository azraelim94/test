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

/**
 * @author WeRn
 */
public class PremiumConfig {

	@Property(key = "gameserver.premium.tempering.plume.enabled", defaultValue = "false")
	public static boolean TEMPERING_PLUME_ENABLED;

	@Property(key = "gameserver.premium.tempering.accessories.enabled", defaultValue = "false")
	public static boolean TEMPERING_ACCESSORIES_ENABLED;
	
	@Property(key = "gameserver.premium.tempering.plume.chance", defaultValue = "5")
	public static int TEMPERING_PLUME_CHANCE;
	
	@Property(key = "gameserver.premium.tempering.accessories.chance", defaultValue = "5")
	public static int TEMPERING_ACCESSORIES_CHANCE;
	
	@Property(key = "gameserver.premium.buff.enabled", defaultValue = "false")
	public static boolean BUFF_ENABLED;
	
	@Property(key = "gameserver.premium.buff.id", defaultValue = "12138")
	public static int BUFF_ID;
	
	@Property(key = "gameserver.premium.online.bonus.rate", defaultValue = "1.0")
	public static float PREMIUM_ONLINE_BONUS_RATE;
}
