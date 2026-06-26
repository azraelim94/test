/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai.instances.idgelResearchCenter;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.ActionItemNpcAI2;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.instancereward.InstanceReward;

import com.aionemu.commons.utils.Rnd;

/**
 *
 * @author Ritsu
 */
@AIName("suspiciouspot")
public class SuspiciousPotAI2 extends ActionItemNpcAI2 
{

	private boolean isSpawned;

	@Override
	protected void handleDialogStart(Player player)
	{
		InstanceReward<?> instance = getPosition().getWorldMapInstance().getInstanceHandler().getInstanceReward();
		if (instance != null && !instance.isStartProgress()) {
			return;
		}
		super.handleDialogStart(player);
	}

	@Override
	protected void handleUseItemFinish(Player player) 
	{
		if (!isSpawned) 
		{
			isSpawned = true;
			AI2Actions.handleUseItemFinish(this, player);
			getOwner().getController().die();
			Npc npc = getOwner();
			float direction = Rnd.get(0, 199) / 100f;
			int distance = Rnd.get(1, 2);
			float x1 = (float) (Math.cos(Math.PI * direction) * distance);
			float y1 = (float) (Math.sin(Math.PI * direction) * distance);
			for (int i = 0; i < 5; i++)
			{
				spawn(230118,  npc.getX() + x1,  npc.getY() + y1,  npc.getZ(),  (byte) 0);
			}

		}
	}
}
