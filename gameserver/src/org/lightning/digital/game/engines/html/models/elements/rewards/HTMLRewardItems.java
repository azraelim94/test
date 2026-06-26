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
package org.lightning.digital.game.engines.html.models.elements.rewards;

import java.util.LinkedList;
import java.util.List;

import org.lightning.digital.game.engines.html.models.elements.HTMLElement;

/**
 * @author ViAl
 *
 */
public class HTMLRewardItems implements HTMLElement {
	
	private StringBuilder text;
	private List<HTMLRewardItem> items;
	private int maxCount = 0;
	
	public HTMLRewardItems() {
		this(0);
	}
	
	public HTMLRewardItems(int maxCount) {
		this.maxCount = maxCount;
		this.text = new StringBuilder();
		this.items = new LinkedList<HTMLRewardItem>();
	}
	
	public void addItem(HTMLRewardItem item) {
		items.add(item);
	}
	
	@Override
	public String getText() {
		this.text.append("\t<reward_items multi_count='"+(maxCount == 0 ? items.size() : maxCount)+"'>\n");
		for(HTMLElement item : items)
			this.text.append(item.getText());
		this.text.append("\t</reward_items>\n");
		
		return text.toString();
	}
}
