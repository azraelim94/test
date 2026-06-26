/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-emu is free software: you can redistribute it and/or modify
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
package org.lightning.digital.game.model.team2.common.legacy;

import java.util.Collection;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.actions.PlayerMode;
import org.lightning.digital.game.model.drop.DropItem;
import org.lightning.digital.game.model.gameobjects.player.InRoll;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.ItemQuality;
import org.lightning.digital.game.services.drop.DropDistributionService;

import javolution.util.FastList;

/**
 * @author ATracer, xTz
 */
public class LootGroupRules {

	private final LootRuleType lootRule;
	private int misc;
	private final int common_item_above;
	private final int superior_item_above;
	private final int heroic_item_above;
	private final int fabled_item_above;
	private final int ethernal_item_above;
	private final int mythic_item_above;
	private int nrMisc;
	private int nrRoundRobin;
	private final FastList<DropItem> itemsToBeDistributed = new FastList<>();

	public LootGroupRules() {
		lootRule = LootRuleType.ROUNDROBIN;
		common_item_above = 0;
		superior_item_above = 2;
		heroic_item_above = 2;
		fabled_item_above = 2;
		ethernal_item_above = 2;
		mythic_item_above = 2;
	}

	public LootGroupRules(LootRuleType lootRule, int misc, int commonItemAbove,
						  int superiorItemAbove, int heroicItemAbove, int fabledItemAbove, int ethernalItemAbove, int mythicItemAbove) {
		super();
		this.lootRule = lootRule;
		this.misc = misc;
		common_item_above = commonItemAbove;
		superior_item_above = superiorItemAbove;
		heroic_item_above = heroicItemAbove;
		fabled_item_above = fabledItemAbove;
		ethernal_item_above = ethernalItemAbove;
		mythic_item_above = mythicItemAbove;
	}

	/**
	 * @param quality
	 * @return
	 */
	public boolean getQualityRule(ItemQuality quality) {
		switch (quality) {
			case COMMON: // White
				return common_item_above != 0;
			case RARE: // Green
				return superior_item_above != 0;
			case LEGEND: // Blue
				return heroic_item_above != 0;
			case UNIQUE: // Yellow
				return fabled_item_above != 0;
			case MYTHIC: // Orange
				return ethernal_item_above != 0;
			case EPIC: // Purple
				return mythic_item_above != 0;
		}
		return false;
	}

	/**
	 * @param quality
	 * @return
	 */
	public boolean isMisc(ItemQuality quality) {
		return quality.equals(ItemQuality.JUNK) && misc == 1;
	}

	/**
	 * @return the lootRule
	 */
	public LootRuleType getLootRule() {
		return lootRule;
	}

	/**
	 * @return the autodistributionId
	 */
	public int getAutodistributionId() {
		boolean isBid = mythic_item_above == 3;
		boolean isRoll = mythic_item_above == 2;
		return isBid ? 3 : isRoll ? 2 : 0;
	}

	/**
	 * @return the common_item_above
	 */
	public int getCommonItemAbove() {
		return common_item_above;
	}

	/**
	 * @return the superior_item_above
	 */
	public int getSuperiorItemAbove() {
		return superior_item_above;
	}

	/**
	 * @return the heroic_item_above
	 */
	public int getHeroicItemAbove() {
		return heroic_item_above;
	}

	/**
	 * @return the fabled_item_above
	 */
	public int getFabledItemAbove() {
		return fabled_item_above;
	}

	/**
	 * @return the ethernal_item_above
	 */
	public int getEthernalItemAbove() {
		return ethernal_item_above;
	}

	/**
	 * @return the mythic_item_above
	 */
	public int getMythicItemAbove() {
		return mythic_item_above;
	}

	/**
	 * @return the nrMisc
	 */
	public int getNrMisc() {
		return nrMisc;
	}

	/**
	 * @param nrMisc .
	 */
	public void setNrMisc(int nrMisc) {
		this.nrMisc = nrMisc;
	}

	public void setPlayersInRoll(final Collection<Player> players, int time, final int index, final int npcId) {
		ThreadPoolManager.getInstance().schedule(() -> {
			for (Player player : players) {
				if (player.isInPlayerMode(PlayerMode.IN_ROLL)) {
					InRoll inRoll = player.getInRoll();
					switch (inRoll.getRollType()) {
						case 2:
							if (inRoll.getIndex() == index && inRoll.getNpcId() == npcId)
								DropDistributionService.getInstance().handleRoll(player, 0, inRoll.getItemId(), inRoll.getNpcId(),
																				 inRoll.getIndex());
							break;
						case 3:
							if (inRoll.getIndex() == index && inRoll.getNpcId() == npcId)
								DropDistributionService.getInstance().handleBid(player, 0, inRoll.getItemId(), inRoll.getNpcId(),
																				inRoll.getIndex());
							break;
					}
				}
			}
		}, time);
	}

	/**
	 * @return the nrRoundRobin
	 */
	public int getNrRoundRobin() {
		return nrRoundRobin;
	}

	/**
	 * @param nrRoundRobin .
	 */
	public void setNrRoundRobin(int nrRoundRobin) {
		this.nrRoundRobin = nrRoundRobin;
	}

	public int getMisc() {
		return misc;
	}

	public void addItemToBeDistributed(DropItem dropItem) {
		itemsToBeDistributed.add(dropItem);
	}

	public boolean containDropItem(DropItem dropItem) {
		return itemsToBeDistributed.contains(dropItem);
	}

	public void removeItemToBeDistributed(DropItem dropItem) {
		itemsToBeDistributed.remove(dropItem);
	}

	public FastList<DropItem> getItemsToBeDistributed() {
		return itemsToBeDistributed;
	}

}