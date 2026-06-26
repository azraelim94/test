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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.model.ChatType;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemCooldown;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_COOLDOWN;
import org.lightning.digital.game.network.aion.serverpackets.SM_MESSAGE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SKILL_COOLDOWN;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;


/**
 * @author ViAl
 *
 */
@AIName("instructor_nagiba")
public class InstructorNagibaAI2 extends NpcAI2 {

	private static final int SPEAK_COOLDOWN_SECONDS = 5;

	private Map<Integer,Long> visitedPlayersCD = new HashMap<Integer, Long>();
	
	@Override
	protected void handleDialogStart(Player player) {
		super.handleDialogStart(player);
		if(!canUse(player)) {
			PacketSendUtility.sendPacket(player, new SM_MESSAGE(getOwner().getObjectId(), getOwner().getName(), "Откатить умения можно 1 раз в "+SPEAK_COOLDOWN_SECONDS+" секунд", ChatType.NORMAL));
			return;
		}
		else {
			this.visitedPlayersCD.put(player.getObjectId(), System.currentTimeMillis() + SPEAK_COOLDOWN_SECONDS * 1000);
			removeCooldowns(player);
			
			player.getLifeStats().increaseHp(TYPE.HP, player.getLifeStats().getMaxHp(), 0, LOG.REGULAR);
			player.getLifeStats().increaseMp(TYPE.MP, player.getLifeStats().getMaxMp(), 0, LOG.REGULAR);
		}
	}
	
	private void removeCooldowns(Player player) {
		List<Integer> delayIds = new ArrayList<Integer>();
		if (player.getSkillCoolDowns() != null) {
			long currentTime = System.currentTimeMillis();
			for (Entry<Integer, Long> en : player.getSkillCoolDowns().entrySet()) {
				int delayId = en.getKey();
				if(delayId == 177 && player.getPlayerClass() != PlayerClass.SPIRIT_MASTER)
				player.setSkillCoolDown(delayId, currentTime);
				boolean shouldReset = true;
				for(Integer skillID : DataManager.SKILL_DATA.getSkillsForCooldownId(delayId)) {
					SkillTemplate st = DataManager.SKILL_DATA.getSkillTemplate(skillID);
					if(st == null)
						continue;
					if(st.isDeityAvatar()) {
						shouldReset = false;
						break;
					}
					if(st.getStartconditions() != null && st.getDpCondition() != null) {
						shouldReset = false;
						break;
					}
				}
				//if(notRemovableCooldowns.contains(delayId))
				//	continue;
				//if(expireTime - currentTime > MAXIMUM_REMOVE_TIME)
				//	continue;
				if(shouldReset)
					player.setSkillCoolDown(delayId, currentTime);
			}
			PacketSendUtility.sendPacket(player, new SM_SKILL_COOLDOWN(player.getSkillCoolDowns()));
		}
		delayIds.clear();
		if (player.getItemCoolDowns() != null) {
			for (Entry<Integer, ItemCooldown> en : player.getItemCoolDowns().entrySet())
			{
				if(en.getKey() == 23)
					continue;
				delayIds.add(en.getKey());
				/*if(en.getKey() == 11)
					delayIds.add(en.getKey());
				else if(en.getKey() == 12)
					delayIds.add(en.getKey());
				else if(en.getKey() == 14)
					delayIds.add(en.getKey());*/
			}

			for (Integer delayId : delayIds)
				player.addItemCoolDown(delayId, 0, 0);

			delayIds.clear();
			PacketSendUtility.sendPacket(player, new SM_ITEM_COOLDOWN(player.getItemCoolDowns()));
		}
		String messageRu =  "Откат умений сброшен, НР и МР восстановлены";
		String messageEn =  "Skill cooldown reset, HP and MP restored";
		if(player.getLanguage() == Language.RUSSIAN)
			PacketSendUtility.sendPacket(player, new SM_MESSAGE(getOwner().getObjectId(), getOwner().getName(), messageRu, ChatType.NORMAL));
		else
			PacketSendUtility.sendPacket(player, new SM_MESSAGE(getOwner().getObjectId(), getOwner().getName(), messageEn, ChatType.NORMAL));
	}
	
	private boolean canUse(Player player) {
		if(!this.visitedPlayersCD.containsKey(player.getObjectId()))
			return true;
		Long expireTime = this.visitedPlayersCD.get(player.getObjectId());
		if(System.currentTimeMillis() >= expireTime)
			return true;
		else
			return false;
	}
}
