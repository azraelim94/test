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
package org.lightning.digital.game.engines.html.handler;

import java.util.LinkedList;
import java.util.List;

import org.lightning.digital.game.engines.html.models.elements.HTMLElement;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author ViAl
 *
 */
public class DummyHTMLHandler extends GeneralHTMLHandler {

	protected StringBuilder text;
	protected List<HTMLElement> elements;

	public DummyHTMLHandler() {
		this.text = new StringBuilder();
		this.elements = new LinkedList<HTMLElement>();
	}
	
	@Override
	public String getText() {
		return text.toString();
	}
	
	@Override
	public void initData(Object... data) {
		// TODO Auto-generated method stub
	}

	@Override
	public void initElements() {
		// TODO Auto-generated method stub
	}

	@Override
	public void handle(Player actor, int htmlObjId, List<Integer> itemIds, String answers) {
		//TODO Auto-generated method stub
	}

	@Override
	public void compileElements() {
		this.text.append("<poll>");
		for(HTMLElement e : elements)
			text.append(e.getText());
		this.text.append("<poll>");
	}
	
	public void addElement(HTMLElement e) {
		this.elements.add(e);
	}

}
