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

import org.lightning.digital.game.configs.main.GSConfig;
import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.html.HTMLEngine;
import org.lightning.digital.game.engines.html.handler.HTMLHandler;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.TranslationType;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.templates.translationTemplates.TranslationTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
public class TranslationService {

	private static final String LANG_VAR = "lang";
	private static final Logger log = LoggerFactory.getLogger(TranslationService.class);
	private static final TranslationService instance = new TranslationService();
	
	public static TranslationService getInstance() {
		return instance;
	}	
	
	public void onEnterWorld(Player player) {
		try {
			player.setLanguage(Language.valueOf(GSConfig.DEFAULT_LANGUAGE));
			if(!PvpServerConfig.SEND_LANGUAGE_CHOOSE_DIALOG)
				return;
			String lang = player.getAccountVarStr(LANG_VAR);
			if(lang == null) {
				sendChooseLanguageDialog(player);
			}
			else {
				player.setLanguage(Language.valueOf(lang));
			}
		}
		catch(Exception e) {
			log.error("TranslationService.onEnterWorld error", e);
		}
	}
	
	public void sendChooseLanguageDialog(Player player) {
		HTMLHandler handler = HTMLEngine.getInstance().getNotCachedHTMLHandler("choose_language");
		if(handler != null)
			HTMLEngine.getInstance().sendHandler(player, handler);
	}
	
	public void setLanguage(Player player, Language lang) {
		player.setLanguage(lang);
		player.setAccountVar(LANG_VAR, lang.toString(), true);
		switch(player.getLanguage()) {
			case RUSSIAN:
				sendTranslationMessage(player, 100000);
				sendTranslationMessage(player, 100001);
				if(!"".equals(PvpServerConfig.MOTD_RUSSIAN) && player.getLanguage() == Language.RUSSIAN) {
					PacketSendUtility.sendWhiteMessageOnCenter(player, PvpServerConfig.MOTD_RUSSIAN);
				}
				break;
			case ENGLISH:
				sendTranslationMessage(player, 100000);
				sendTranslationMessage(player, 100001);
				if(!"".equals(PvpServerConfig.MOTD_ENGLISH) && player.getLanguage() == Language.ENGLISH) {
					PacketSendUtility.sendWhiteMessageOnCenter(player, PvpServerConfig.MOTD_ENGLISH);
				}
				break;
			case CHINA:
				sendTranslationMessage(player, 100000);
				sendTranslationMessage(player, 100001);
				if(!"".equals(PvpServerConfig.MOTD_CHINA) && player.getLanguage() == Language.CHINA) {
					PacketSendUtility.sendWhiteMessageOnCenter(player, PvpServerConfig.MOTD_CHINA);
				}
				break;
		}
	}
	
	public void sendMessage(Player player, Object... params) {
		try {
			PacketSendUtility.sendMessage(player, params[player.getLanguage().getId()].toString());
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(player, params[0].toString());
		}
	}
	
	public void sendBrightYellowMessage(Player player, Object... params) {
		try {
			PacketSendUtility.sendBrightYellowMessage(player, params[player.getLanguage().getId()].toString());
		}
		catch(Exception e) {
			PacketSendUtility.sendBrightYellowMessage(player, params[0].toString());
		}
	}
	
	public void sendBrightYellowMessageOnCenter(Player player, Object... params) {
		try {
			PacketSendUtility.sendBrightYellowMessageOnCenter(player, params[player.getLanguage().getId()].toString());
		}
		catch(Exception e) {
			PacketSendUtility.sendBrightYellowMessageOnCenter(player, params[0].toString());
		}
	}
	
	public void sendWhiteMessage(Player player, Object... params) {
		try {
			PacketSendUtility.sendWhiteMessage(player, params[player.getLanguage().getId()].toString());
		}
		catch(Exception e) {
			PacketSendUtility.sendWhiteMessage(player, params[0].toString());
		}
	}
	
	public void sendWhiteMessageOnCenter(Player player, Object... params) {
		try {
			PacketSendUtility.sendWhiteMessageOnCenter(player, params[player.getLanguage().getId()].toString());
		}
		catch(Exception e) {
			PacketSendUtility.sendWhiteMessageOnCenter(player, params[0].toString());
		}
	}
	
	public void sendYellowMessage(Player player, Object... params) {
		try {
			PacketSendUtility.sendYellowMessage(player, params[player.getLanguage().getId()].toString());
		}
		catch(Exception e) {
			PacketSendUtility.sendYellowMessage(player, params[0].toString());
		}
	}
	
	public void sendYellowMessageOnCenter(Player player, Object... params) {
		try {
			PacketSendUtility.sendYellowMessageOnCenter(player, params[player.getLanguage().getId()].toString());
		}
		catch(Exception e) {
			PacketSendUtility.sendYellowMessageOnCenter(player, params[0].toString());
		}
	}
	
	public void sendGroupLeaderMessageOnCenter(Player player, String sender, Object... params) {
		try {
			PacketSendUtility.sendGroupLeaderMessageOnCenter(player, sender, params[player.getLanguage().getId()].toString());
		}
		catch(Exception e) {
			PacketSendUtility.sendGroupLeaderMessageOnCenter(player, sender, params[0].toString());
		}
	}
	
	public void sendColorMessage(Player player, Color color, Object... params) {
		try {
			PacketSendUtility.sendMessage(player, Color.getColoredText(params[player.getLanguage().getId()].toString(), color));
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(player, Color.getColoredText(params[0].toString(), color));
		}
	}
	
	public void sendColorMessageOnCenter(Player player, Color color, Object... params) {
		try {
			PacketSendUtility.sendBrightYellowMessageOnCenter(player, Color.getColoredText(params[player.getLanguage().getId()].toString(), color));
		}
		catch(Exception e) {
			PacketSendUtility.sendBrightYellowMessageOnCenter(player, Color.getColoredText(params[0].toString(), color));
		}
	} 
	
	public void sendTranslationMessage(Player player, int translationId) {
		TranslationTemplate ml = DataManager.TRANSLATIONS_DATA.getMessagesLanguage(translationId);
		if (ml == null) {
			log.error("[TranslationService]: None translation message to id: " + translationId + ".");
			return;
		}

		String message = ml.getNpcLanguage(player.getLanguage()).getMessage();
		if (message == null) {
			log.error("[TranslationService]: Missing message by ID: " + translationId + " for language: " + player.getLanguage() + ".");
			return;
		}
		if (ml.getColor() != Color.NONE) {
			message = Color.getColoredText(message.toString(), ml.getColor());
		}
		
		if (ml.getMessageType() == TranslationType.ON_CHAT)
			PacketSendUtility.sendMessage(player, message);
		else
			PacketSendUtility.sendBrightYellowMessageOnCenter(player, message);

	}
	
	public void sendFormtTranslationMessage(Player player, int translationId, int argsCount, String[] args) {
		TranslationTemplate ml = DataManager.TRANSLATIONS_DATA.getMessagesLanguage(translationId);
		if (ml == null) {
			log.error("[TranslationService]: None translation message to id: " + translationId + ".");
			return;
		}

		String message = ml.getNpcLanguage(player.getLanguage()).getMessage();
		if (message == null) {
			log.error("[TranslationService]: Missing message by ID: " + translationId + " for language: " + player.getLanguage() + ".");
			return;
		}
		
		switch(argsCount) {
			case 1:
				message = String.format(message, args[0]);
				break;
			case 2:
				message = String.format(message, args[0], args[1]);
				break;
			case 3:
				message = String.format(message, args[0], args[1], args[2]);
				break;
			case 4:
				message = String.format(message, args[0], args[1], args[2], args[3]);
				break;
			case 5:
				message = String.format(message, args[0], args[1], args[2], args[3], args[4]);
				break;
		}
		
		if (ml.getColor() != Color.NONE) {
			message = Color.getColoredText(message.toString(), ml.getColor());
		}
		
		if (ml.getMessageType() == TranslationType.ON_CHAT)
			PacketSendUtility.sendMessage(player, message);
		else
			PacketSendUtility.sendBrightYellowMessageOnCenter(player, message);
	}
	
	//.faction player to player send message
	public String sendFactionMessage(Player player, String message) {
		StringBuilder sb = new StringBuilder();
		switch(player.getRace()) {
		case ELYOS:
			sb.append(Color.getColoredText(player.getName() + ": ", Color.AIONMIX_CHAT_ELYOS));
			break;
		case ASMODIANS:
			sb.append(Color.getColoredText(player.getName() + ": ", Color.AIONMIX_CHAT_ASMO));
	}
		sb.append(message);
		return sb.toString();
	}
	
	//.faction player to player send message
	public String sendRaceMessage(Player player, String message) {
		StringBuilder sb = new StringBuilder();
		switch(player.getRace()) {
		case ELYOS:
			sb.append(Color.getColoredText(player.getName() + ": ", Color.AIONMIX_CHAT_ELYOS));
			break;
		case ASMODIANS:
			sb.append(Color.getColoredText(player.getName() + ": ", Color.AIONMIX_CHAT_ASMO));
	}
		sb.append(message);
		return sb.toString();
	}
	
	//.faction player to admin send messages
	public String sendRaceAdminMessage(Player player, String message) {
		StringBuilder sb = new StringBuilder();
		switch(player.getRace()) {
			case ELYOS:
				sb.append(Color.getColoredText(player.getName() + ": ", Color.AIONMIX_CHAT_ELYOS));
				break;
			case ASMODIANS:
				sb.append(Color.getColoredText(player.getName() + ": ", Color.AIONMIX_CHAT_ASMO));
		}
		sb.append(message);
		return sb.toString();
	}
}
