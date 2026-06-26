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
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.limiteditems.LimitedItem;
import org.lightning.digital.game.model.limiteditems.LimitedTradeNpc;
import org.lightning.digital.game.model.templates.goods.GoodsList;
import org.lightning.digital.game.model.templates.tradelist.TradeListTemplate;
import org.lightning.digital.game.model.templates.tradelist.TradeNpcType;
import org.lightning.digital.game.model.templates.tradelist.TradeListTemplate.TradeTab;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.services.LimitedItemTradeService;

/**
 * @author alexa026, ATracer, Sarynth, xTz
 */
public class SM_TRADELIST extends AionServerPacket {

	private Integer playerObj;
	private int npcObj;
	private int npcId;
	private TradeNpcType tradeNpcType;
	private List<TradeTab> tradeTablist;
	private int buyPriceModifier;

	public SM_TRADELIST(Player player, Npc npc, TradeListTemplate tlist, int buyPriceModifier) {
		playerObj = player.getObjectId();
		int legionLevel = player.getLegion() == null ? 0 : player.getLegion().getLegionLevel();
		if (tlist != null && tlist.getNpcId() == npc.getNpcId()) {
			this.npcId = npc.getNpcId();
			this.tradeTablist = new ArrayList<>();
			for (TradeTab tab : tlist.getTradeTablist()) {
				GoodsList goodsList = DataManager.GOODSLIST_DATA.getGoodsListById(tab.getId());
				if (goodsList == null || goodsList.getLegionLevel() > legionLevel)
					continue;
				this.tradeTablist.add(tab);
			}
			if (tradeTablist.size() == 0)
				this.tradeTablist = null;
			this.npcObj = npc.getObjectId();
			this.tradeNpcType = tlist.getTradeNpcType();
			this.buyPriceModifier = buyPriceModifier;
		}
	}

	@Override
	protected void writeImpl(AionConnection con) {
		if (tradeTablist != null) {
			writeD(npcObj);
			writeC(tradeNpcType.index()); // reward, abyss or normal
			writeD(buyPriceModifier); // Vendor Buy Price Modifier
			writeD(100);//new aion 4.5
			writeC(1);// new 4.3 looks like some flags. Seen value 257 for npc 279052, in binary 100000001
			writeC(1);
            writeH(tradeTablist.size());
			for (TradeTab tradeTabl : tradeTablist) {
				writeD(tradeTabl.getId());
			}

			int i = 0;
			LimitedTradeNpc limitedTradeNpc = null;
			if (LimitedItemTradeService.getInstance().isLimitedTradeNpc(npcId)) {
				limitedTradeNpc = LimitedItemTradeService.getInstance().getLimitedTradeNpc(npcId);
				i = limitedTradeNpc.getLimitedItems().size();
			}
			writeH(i);
			if (limitedTradeNpc != null) {
				for (LimitedItem limitedItem : limitedTradeNpc.getLimitedItems()) {
					writeD(limitedItem.getItemId());
					writeH(limitedItem.getBuyCount().get(playerObj) == null ? 0 : limitedItem.getBuyCount().get(playerObj));
					writeH(limitedItem.getSellLimit());
				}
			}
		}
	}
}
