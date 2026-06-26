/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.items;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.controllers.observer.ObserverType;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.ItemStoneListDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.model.templates.item.GodstoneInfo;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.item.ItemPacketService;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.properties.Properties.CastState;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;

/**
 * @author ATracer
 */
public class GodStone extends ItemStone {

	private static final Logger log = LoggerFactory.getLogger(GodStone.class);

	private final GodstoneInfo godstoneInfo;
	private ActionObserver actionListener;
	private final int probability;
	private final int probabilityLeft;
	private final int breakProb;
	private final int nonBreakCount;
	private final ItemTemplate godItem;
	private int activatedCount;

	public GodStone(int itemObjId, int itemId, int activatedCount, PersistentState persistentState) {
		super(itemObjId, itemId, 0, persistentState);
		ItemTemplate itemTemplate = DataManager.ITEM_DATA.getItemTemplate(itemId);
		godItem = itemTemplate;
		godstoneInfo = itemTemplate.getGodstoneInfo();

		if (godstoneInfo != null) {
			probability = godstoneInfo.getProbability();
			probabilityLeft = godstoneInfo.getProbabilityleft();
			breakProb = godstoneInfo.getBreakProb();
			nonBreakCount = godstoneInfo.getNonBreakCount();
			this.activatedCount = activatedCount;
		}
		else {
			probability = 0;
			probabilityLeft = 0;
			breakProb = 0;
			nonBreakCount = 0;
			log.warn("CHECKPOINT: Godstone info missing for item : " + itemId);
		}

	}

	/**
	 * @param player
	 */
	public void onEquip(final Player player) {
		if(!PvpServerConfig.GODSTONES_ENABLED)
			return;
		
		if (godstoneInfo == null || godItem == null)
			return;

		Item equippedItem = player.getEquipment().getEquippedItemByObjId(getItemObjId());
		long equipmentSlot = equippedItem.getEquipmentSlot();
		final int handProbability = (equipmentSlot & ItemSlot.MAIN_HAND.getSlotIdMask()) != 0 ? probability*10 : probabilityLeft*10; //factor 10 to reach same accuracy as resistance
		actionListener = new ActionObserver(ObserverType.ATTACK) {

			@Override
			public void attack(Creature creature) {
				int gsResistance = creature.getGameStats().getStat(StatEnum.PROC_REDUCE_RATE, 0).getCurrent();
				if (Rnd.get(0, (10000 * CustomConfig.GOD_STONE_REDUCE_RATE)) < handProbability - gsResistance) {
					Skill skill = SkillEngine.getInstance().getSkill(player, godstoneInfo.getSkillid(),
						godstoneInfo.getSkilllvl(), creature, godItem, false);
					skill.setFirstTargetRangeCheck(false);
					if (skill.canUseSkill(CastState.CAST_START)) {
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_SKILL_PROC_EFFECT_OCCURRED(skill.getSkillTemplate().getNameId()));
						Effect effect = new Effect(player, creature, skill.getSkillTemplate(), 1, 0, godItem);
						effect.initialize();			
						effect.applyEffect();
						effect = null;
						//Illusion Godstones
						if (breakProb > 0) {
						   increaseActivatedCount();
						   if (activatedCount > nonBreakCount && Rnd.get(0, 1000) < breakProb) {
							  //TODO: Delay 10 Minutes, send messages etc
							  //PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_BREAK_PROC_REMAIN_START(equippedItem.getNameId(), godItem.getNameId()));
							  breakGodstone(player, equippedItem);
						   }
						}
					}
				}
			}
		};

		player.getObserveController().addObserver(actionListener);
	}

	/**
	 * @param player
	 */
	public void onUnEquip(Player player) {
		if (actionListener != null)
			player.getObserveController().removeObserver(actionListener);

	}
	
	private void increaseActivatedCount() {
	   this.activatedCount++;
	   this.setPersistentState(PersistentState.UPDATE_REQUIRED);
	}
	
	public int getActivatedCount() {
	   return this.activatedCount;
	}
	
	private void breakGodstone(Player player, Item item) {
	   PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_BREAK_PROC(item.getNameId(), godItem.getNameId()));
	   onUnEquip(player);
	   item.setGodStone(null);
	   this.setPersistentState(PersistentState.DELETED);
	   MySQLDataBaseLoader.get(ItemStoneListDAO.class).storeGodStones(this);
	   ItemPacketService.updateItemAfterInfoChange(player, item);
	}
}
