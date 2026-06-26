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
package org.lightning.digital.game.services.custom;

import java.util.List;

import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.engines.html.HTMLEngine;
import org.lightning.digital.game.engines.html.handler.HTMLHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author ViAl
 * 
 * 
		DOTA2 number of kills without dying (streaks):
		DoubleKill - 2 kills
    Killing Spree - 3 kills
    Dominating - 4 kills
    Mega Kill - 5 kills
    Unstoppable - 6 kills
    Wicked Sick - 7 kills
    Monster kill - 8 kills
    Godlike - 9 kills
    Beyond Godlike - 10 kills and above
 *
 */
public class SoundMsgService {
	
	public static final String SOUND_SCHEMA_VAR = "sound";
	public static final int SOUND_SCHEMA_DEFAULT = 0;
	public static final int SOUND_SCHEMA_OFF = 1;
	public static final int SOUND_SCHEMA_LOL = 2;
	public static final int SOUND_SCHEMA_DOTA = 3;
	
	private static final Logger log = LoggerFactory.getLogger(TranslationService.class);
	
	public static void onEnterWorld(Player player) {
		try {
			if(!PvpServerConfig.SEND_SOUND_CHOOSE_DIALOG)
				return;
			if(getSoundSchema(player) == SOUND_SCHEMA_DEFAULT) {
				sendChooseSound(player);
			}
		}
		catch(Exception e) {
			log.error("TranslationService.onEnterWorld error", e);
		}
	}
	
	public static void sendChooseSound(Player player) {
		HTMLHandler handler = HTMLEngine.getInstance().getNotCachedHTMLHandler("choose_sound_schema");
		if(handler != null)
			HTMLEngine.getInstance().sendHandler(player, handler);
	}
	
	public static void setSoundSchema(Player player, int value) {
		player.setAccountVar(SOUND_SCHEMA_VAR, value, true);
		if(value == SOUND_SCHEMA_OFF) {
			TranslationService.getInstance().sendYellowMessage(player, "Кастомные звуки отключены. Для изменения звуковой схемы воспользуйтесь командой .sound",
				"Custom sounds disabled. To change sound schema use .sound player command");
		}
		else if(value == SOUND_SCHEMA_LOL) {
			TranslationService.getInstance().sendYellowMessage(player, "Включена озвучка из League of Legends. Для изменения звуковой схемы воспользуйтесь командой .sound",
				"League of Legends sounds enabled. To change sound schema use .sound player command");
		}
		else if(value == SOUND_SCHEMA_DOTA) {
			TranslationService.getInstance().sendYellowMessage(player, "Включена озвучка из DOTA. Для изменения звуковой схемы воспользуйтесь командой .sound",
				"DOTA sounds enabled. To change sound schema use .sound player command");
		}
	}
	
	public static int getSoundSchema(Player player) {
		if(!player.hasAccountVar(SOUND_SCHEMA_VAR))
			return SOUND_SCHEMA_DEFAULT;
		return player.getAccountVarInt(SOUND_SCHEMA_VAR);
	}
	
	public static boolean isMuted(Player player) {
		return getSoundSchema(player) == SOUND_SCHEMA_OFF;
	}
	
	public static void sendDoubleKill(String event, Player player) {
		if(isMuted(player)) {
			TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, "Вы сделали DOUBLEKILL!", "You've made DOUBLEKILL!");
			return;
		}
		switch(getSoundSchema(player)) {
			case SOUND_SCHEMA_DEFAULT:
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, "Вы сделали DOUBLEKILL!", "You've made DOUBLEKILL!");
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401902));
				break;
			case SOUND_SCHEMA_LOL:
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, "Вы сделали DOUBLEKILL!", "You've made DOUBLEKILL!");
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401902));
				break;
			case SOUND_SCHEMA_DOTA:
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, "Вы сделали DOUBLEKILL!", "You've made DOUBLEKILL!");
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402001));
				break;
		}
	}
	
	public static void sendTripleKill(String event, Player player) {
		TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, "Вы сделали TRIPLEKILL!", "You've made TRIPLEKILL!");
		if(isMuted(player)) {
			return;
		}
		switch(getSoundSchema(player)) {
			case SOUND_SCHEMA_DEFAULT:
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, "Вы сделали TRIPLEKILL!", "You've made TRIPLEKILL!");
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401903));
				break;
			case SOUND_SCHEMA_LOL:
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, "Вы сделали TRIPLEKILL!", "You've made TRIPLEKILL!");
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401903));
				break;
			case SOUND_SCHEMA_DOTA:
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, "Вы сделали TRIPLEKILL!", "You've made TRIPLEKILL!");
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402007));
				break;
		}
	}
	
	public static void sendQuadraKill(String event, Player killer, List<Player> recipients) {
		for(Player player : recipients) {
			if(isMuted(player)) {
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " сделал QUADRAKILL!", killer.getName()+ " made QUADRAKILL!");
				return;
			}
			
			switch(getSoundSchema(player)) {
				case SOUND_SCHEMA_DEFAULT:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " сделал QUADRAKILL!", killer.getName()+ " made QUADRAKILL!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401904));
					break;
				case SOUND_SCHEMA_LOL:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " сделал QUADRAKILL!", killer.getName()+ " made QUADRAKILL!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401904));
					break;
				case SOUND_SCHEMA_DOTA:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " сделал ULTRAKILl!", killer.getName()+ " made ULTRAKILl!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402008));
					break;
			}
		}
	}
	
	public static void sendPentaKill(String event, Player killer, List<Player> recipients) {
		for(Player player : recipients) {
			if(isMuted(player)) {
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " сделал PENTAKILL!", killer.getName()+ " made PENTAKILL!");
				return;
			}
			
			switch(getSoundSchema(player)) {
				case SOUND_SCHEMA_DEFAULT:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " сделал PENTAKILL!", killer.getName()+ " made PENTAKILL!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401905));
					break;
				case SOUND_SCHEMA_LOL:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " сделал PENTAKILL!", killer.getName()+ " made PENTAKILL!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401905));
					break;
				case SOUND_SCHEMA_DOTA:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " сделал MEGAKILL!", killer.getName()+ " made MEGAKILL!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402003));
					break;
			}
		}
	}
	
	public static void sendHexaKill(String event, Player killer, List<Player> recipients) {
		for(Player player : recipients) {
			if(isMuted(player)) {
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " неудержим!", killer.getName()+ " are UNSTOPABLE!");
				return;
			}
			
			switch(getSoundSchema(player)) {
				case SOUND_SCHEMA_DEFAULT:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " неудержим!", killer.getName()+ " are UNSTOPABLE!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401910));
					break;
				case SOUND_SCHEMA_LOL:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " неудержим!", killer.getName()+ " are UNSTOPABLE!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401910));
					break;
				case SOUND_SCHEMA_DOTA:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " неудержим!", killer.getName()+ "  are UNSTOPABLE!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402009));
					break;
			}
		}
	}
	
	public static void sendSevenKill(String event, Player killer, List<Player> recipients) {
		for(Player player : recipients) {
			if(isMuted(player)) {
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " - божественно!", killer.getName()+ " is GODLIKE!");
				return;
			}
			
			switch(getSoundSchema(player)) {
				case SOUND_SCHEMA_DEFAULT:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " - божественно!", killer.getName()+ " is GODLIKE!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401907));
					break;
				case SOUND_SCHEMA_LOL:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " - божественно!", killer.getName()+ " is GODLIKE!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401907));
					break;
				case SOUND_SCHEMA_DOTA:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " - божественно!", killer.getName()+ "  is wicked sick!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402010));
					break;
			}
		}
	}
	
	public static void sendTenKill(String event, Player killer, List<Player> recipients) {
		for(Player player : recipients) {
			if(isMuted(player)) {
				TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " - легендарно!", killer.getName()+ " is LEGENDARY!");
				return;
			}
			
			switch(getSoundSchema(player)) {
				case SOUND_SCHEMA_DEFAULT:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " - легендарно!", killer.getName()+ " is LEGENDARY!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401909));
					break;
				case SOUND_SCHEMA_LOL:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " - легендарно!", killer.getName()+ " is LEGENDARY!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401909));
					break;
				case SOUND_SCHEMA_DOTA:
					TranslationService.getInstance().sendGroupLeaderMessageOnCenter(player, event, killer.getName()+ " сделал MONSTER KILL!", killer.getName()+ "  made MONSTER KILL!");
					PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402004));
					break;
			}
		}
	}
	
}
