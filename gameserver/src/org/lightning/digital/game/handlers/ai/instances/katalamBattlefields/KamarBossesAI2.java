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
package org.lightning.digital.game.handlers.ai.instances.katalamBattlefields;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.services.NpcShoutsService;


/**
 * @author Cheatkiller
 *
 */
@AIName("kamarbosses")
public class KamarBossesAI2 extends AggressiveNpcAI2 {
	
  private Npc flag;

  @Override
  protected void handleAttack(Creature creature) {
  	super.handleAttack(creature);
  	switch (getOwner().getNpcId()) {
  		case 232853:
  			NpcShoutsService.getInstance().sendMsg(getOwner(), 1401845);
  			break;
  		case 232857:
  			NpcShoutsService.getInstance().sendMsg(getOwner(), 1401848);
  			break;
  		case 232858:
  			NpcShoutsService.getInstance().sendMsg(getOwner(), 1401850);
  			break;
  			
  	}
  }
	

	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		switch (getOwner().getNpcId()) {
			case 232854:
			case 232853:
			case 232852:
				flag = (Npc)spawn(801956, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0);
				break;
			case 232857:
				flag = (Npc)spawn(801957, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0);
				break;
			case 232858:
				flag = (Npc)spawn(801958, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0);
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
		switch (getOwner().getNpcId()) {
  		case 232853:
  			NpcShoutsService.getInstance().sendMsg(getOwner(), 1401846);
  			break;
  		case 232857:
  			NpcShoutsService.getInstance().sendMsg(getOwner(), 1401849);
  			break;
  		case 232858:
  			NpcShoutsService.getInstance().sendMsg(getOwner(), 1401851);
  			break;
  			
  	}
		if (flag != null)
			flag.getController().onDelete();
	}

}
