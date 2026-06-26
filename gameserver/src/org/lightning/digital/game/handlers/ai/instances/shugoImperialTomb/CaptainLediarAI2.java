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
package org.lightning.digital.game.handlers.ai.instances.shugoImperialTomb;


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.managers.EmoteManager;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.templates.walker.WalkerTemplate;
import org.lightning.digital.game.world.World;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Ritsu
 */
@AIName("captain_lediar")
public class CaptainLediarAI2 extends AggressiveNpcAI2
{
	private WalkerTemplate template;
	private boolean canThink = true;
	private final List<Integer> spawnedNpc = new ArrayList<Integer>();
	private AtomicBoolean isSpawnedHelpers = new AtomicBoolean(false);
	private final static int[] npc_ids = { 831251, 831250, 831305 };

	@Override
	protected void handleAttack(Creature creature) 
	{
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage)
	{
		if (hpPercentage == 75)
		{
			if (isSpawnedHelpers.compareAndSet(false, true)) 
			{
				spawnHelpers();
			}
		}
	}

	private void spawnHelpers()
	{
		if (!isAlreadyDead()) 
		{
			int count = 4;
			int npcId = 219509;
			for (int i = 0; i < count; i++) 
			{
				rndSpawnInRange(npcId, 2);
			}
		}
	}

	private void rndSpawnInRange(int npcId, float distance)
	{
		float direction = Rnd.get(0, 199) / 100f;
		float x = (float) (Math.cos(Math.PI * direction) * distance);
		float y = (float) (Math.sin(Math.PI * direction) * distance);
		spawn(npcId, getPosition().getX() + x, getPosition().getY() + y, getPosition().getZ(), (byte) 0);
	}

	@Override
	protected void handleDied()
	{
		super.handleDied();
		removeHelpersSpawn();
	}

	private void removeHelpersSpawn() 
	{
		for (Integer object : spawnedNpc) 
		{
			VisibleObject npc = World.getInstance().findVisibleObject(object);
			if (npc != null && npc.isSpawned()) {
				npc.getController().onDelete();
			}
		}
	}

	@Override
	public int modifyOwnerDamage(int damage) 
	{
		return damage = 1;
	}

	@Override
	public boolean canThink()
	{
		return canThink;
	}

	@Override
	protected void handleSpawned() 
	{
		canThink = false;
		super.handleSpawned();
	}

	@Override
	protected void handleMoveArrived()
	{
		super.handleMoveArrived();
		String walkerId = getOwner().getSpawn().getWalkerId();
		if (walkerId != null)
		{
			template = DataManager.WALKER_DATA.getWalkerTemplate(walkerId);
		}
		int point = getOwner().getMoveController().getCurrentPoint();
		if (template.getRouteSteps().size() - 1 ==  point)
		{
			getSpawnTemplate().setWalkerId(null);
			WalkManager.stopWalking(this);
			canThink = true;
			addHate();
		}
	}

	private void addHate()
	{
		EmoteManager.emoteStopAttacking(getOwner());
		for (int npc_id : npc_ids)
		{
			Npc tower = getOwner().getPosition().getWorldMapInstance().getNpc(npc_id);
			if (tower != null && !tower.getLifeStats().isAlreadyDead())
			{
				switch (npc_id)
				{
					case 831251:
						getOwner().getAggroList().addHate(tower, 100);
					case 831250:
						getOwner().getAggroList().addHate(tower, 100);
					case 831305:
						getOwner().getAggroList().addHate(tower, 100);
						break;
				}
			}
		}
	}
}