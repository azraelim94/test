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

import java.util.List;

import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author ViAl
 *
 */
public interface HTMLHandler {
	
	/**
	 * Inits handler data, called after handler instance created, before initElements().
	 * @param data
	 */
	public void initData(Object... data);
	
	/**
	 * Inits handler elements, called after handler instance created, before compileMessage().
	 */
	public void initElements();
	
	/**
	 * Compiles handler elements into html message, called one time after loading class
	 */
	public void compileElements();
	
	/**
	 * @return compiled text for sending to client
	 */
	public String getText();
	
	/**
	 * Called when player answers on html
	 * @param actor
	 * @param htmlObjId
	 * @param itemIds
	 * @param params
	 */
	public void handle(Player actor, int htmlObjId, List<Integer> itemIds, String params);
	
	public String getName();
	
}
