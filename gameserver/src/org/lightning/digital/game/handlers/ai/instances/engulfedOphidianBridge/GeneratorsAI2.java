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
package org.lightning.digital.game.handlers.ai.instances.engulfedOphidianBridge;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.ActionItemNpcAI2;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.services.NpcShoutsService;


/**
 * @author Cheatkiller
 *
 */
@AIName("engulfedophidiangens")
public class GeneratorsAI2 extends ActionItemNpcAI2 {
	
  private Npc flag;
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		switch (getOwner().getSpawn().getStaticId()) {
			case 160:
				flag = (Npc)spawn(802038, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //NORTH
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1402001);
				break;
			case 164:
				flag = (Npc)spawn(802035, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //GUARD
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1402000);
				break;
			case 158:
				flag = (Npc)spawn(802041, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //SOUTHERN
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1402002);
				break;
			case 162:
				flag = (Npc)spawn(802044, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //Defence
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1402003);
				break;
			case 175:
				flag = (Npc)spawn(802036, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //NORTH
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401962);
				break;
			case 172:
				flag = (Npc)spawn(802033, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //GUARD
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401961);
				break;
			case 169:
				flag = (Npc)spawn(802039, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //SOUTHERN
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401963);
				break;
			case 171:
				flag = (Npc)spawn(802042, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //Defence
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401964);
				break;
			case 174:
				flag = (Npc)spawn(802037, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //NORTH
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401992);
				break;
			case 173:
				flag = (Npc)spawn(802034, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //GUARD
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401991);
				break;
			case 166:
				flag = (Npc)spawn(802040, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //SOUTHERN
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401993);
				break;
			case 170:
				flag = (Npc)spawn(802043, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0); //Defence
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401994);
				break;
				
		}
	}
	
	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		if (flag != null)
			flag.getController().onDelete();
	}
	
	@Override
	protected void handleDied() {
		super.handleDied();
		if (flag != null)
			flag.getController().onDelete();
	}

}
