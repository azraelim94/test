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
package org.lightning.digital.game.handlers.ai.instances.darkPoeta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Ritsu
 */

@AIName("balaurbarricade")
public class BalaurBarricadeAI2 extends AggressiveNpcAI2
{

	protected List<Integer> percents = new ArrayList<Integer>();
	
	@Override
	public int modifyDamage(Creature creature, int damage)
	{
		return 1;
	}
	
	@Override
	protected void handleAttack(Creature creature)
	{
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private synchronized void checkPercentage(int hpPercentage)
	{
		for (Integer percent : percents)
		{
			if (hpPercentage <= percent)
			{
			   percents.remove(percent);
				switch(percent)
				{
					case 60:
					case 10:
						sp();
						break;
				}
				
				break;
			}
		}
	}

	private void sp()
	{
		Npc npc = getOwner();
		float direction = Rnd.get(0, 199) / 100f;
		int distance = Rnd.get(1, 4);
		float x1 = (float) (Math.cos(Math.PI * direction) * distance);
		float y1 = (float) (Math.sin(Math.PI * direction) * distance);
			if(npc.getNpcId() == 700517 || npc.getNpcId() == 700556)
			{
				spawn(215262,  npc.getX() + x1,  npc.getY() + y1,  npc.getZ(),  (byte) 0);
				spawn(215262,  npc.getX() + y1,  npc.getY() + x1,  npc.getZ(),  (byte) 0);
			}
			else if(npc.getNpcId() == 700558)
			{
				spawn(215262,  npc.getX() + x1,  npc.getY() + y1,  npc.getZ(),  (byte) 0);
				spawn(214883,  npc.getX() + y1,  npc.getY() + x1,  npc.getZ(),  (byte) 0);
			}
	}

	private void addPercent()
	{
		percents.clear();
		Collections.addAll(percents, new Integer[]{60, 10});
	}
	
	@Override
	protected void handleSpawned()
	{
		addPercent();
		super.handleDespawned();
	}
	
	@Override
	protected void handleBackHome()
	{
		addPercent();
		super.handleBackHome();
	}

	@Override
	protected void handleDespawned()
	{
		percents.clear();
		super.handleDespawned();
	}

	@Override
	protected void handleDied() 
	{
		percents.clear();
		super.handleDied();
	}
}