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
package org.lightning.digital.game.services.custom;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.templates.Description;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_RENAME;
import org.lightning.digital.game.templates.npcLanguage.NpcLanguageTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



/**
 * @author WeRn
 *
 */
public class NpcLanguageNameService {

	private static final Logger log = LoggerFactory.getLogger(NpcLanguageNameService.class);
	
	public NpcLanguageNameService() {
		log.info("[NpcLanguageNameService]: load service.");
	}
	
	public void renameNpc(Player player, Npc npc) {
		NpcLanguageTemplate nl = DataManager.NPC_LANGUAGE_DATA.getNpcLanguages(npc.getNpcId());
		if (nl != null) {
			if (nl.isEnabled() && !npc.isPortalEvent()) {
				PacketSendUtility.sendPacket(player, new SM_RENAME(npc.getObjectId(), 
						nl.getNpcLanguage(player.getLanguage()).getName(),
						nl.getNpcLanguage(player.getLanguage()).getName()));
			}
		}	
	}
	
	public void renameEventPortal(Player player, Npc npc) {
		Description name = npc.getPortalEventTemplate().getDescriptions().getDescription(player.getLanguage());
		PacketSendUtility.sendPacket(player, new SM_RENAME(npc.getObjectId(), name.getName(), name.getName()));
	}
	
	public static final NpcLanguageNameService getInstance() {
		return SingletonHolder.instance;
	}
	
	private static class SingletonHolder {
		protected static final NpcLanguageNameService instance = new NpcLanguageNameService();
	}
}
