/*
 * This file is part of aion-lightning <aion-lightning.org>.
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
package org.lightning.digital.game.utils;

import org.lightning.digital.game.world.WorldPosition;

/**
 * @author antness
 * @author ViAl
 */
public class ChatUtil {

	public static String position(String label, WorldPosition pos) {
		return position(label, pos.getMapId(), pos.getX(), pos.getY(), pos.getZ());
	}

	public static String position(String label, long worldId, float x, float y, float z) {
		// TODO: need rework for abyss map
		return String.format("[pos:%s;%d %f %f %f 0]", label, worldId, x, y, z);
	}

	public static String item(long itemId) {
		return String.format("[item: %d]", itemId);
	}

	public static String recipe(long recipeId) {
		return String.format("[recipe: %d]", recipeId);
	}

	public static String quest(int questId) {
		return String.format("[quest: %d]", questId);
	}
	
	public static String pos(String text, int worldId, float x, float y) {
		return String.format("[pos:%s;%d %f %f 0.0 0]", text, worldId, x, y);
	}
	
	public static int getItemId(String link) {
		link = link.replace("[item:", "");
		link = link.substring(0,9);
		Integer itemId = Integer.parseInt(link);
		return itemId;
	}
	
	public static String getRealAdminName(String name) {
		int index = name.lastIndexOf(" ");
		if (index == -1)
			return name;
		return name.substring(index + 1);	
	}
	
}
