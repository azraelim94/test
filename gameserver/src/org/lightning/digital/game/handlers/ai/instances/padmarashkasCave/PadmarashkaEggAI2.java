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
package org.lightning.digital.game.handlers.ai.instances.padmarashkasCave;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.AbstractAI;
import org.lightning.digital.game.engines.ai.models.AIState;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.handlers.ai.NoActionAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.actions.NpcActions;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Ritsu
 */
@AIName("padmarashkaegg")
public class PadmarashkaEggAI2 extends NoActionAI2 {

	boolean isSmallEggProtectorSpawned = false;
	boolean isHugeEggProtectorSpawned = false;
	private Npc protector = null;

	@Override
	protected void handleDied() {
		if (protector != null && !NpcActions.isAlreadyDead(protector)) {
			SkillEngine.getInstance().getSkill(protector, 20176, 55, protector).useNoAnimationSkill(); // apply wrath
																										// buff
		}
		super.handleDied();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (!isSmallEggProtectorSpawned && this.getNpcId() == 282613) {
			switch (Rnd.get(1, 6)) {
			case 1:
				protector = (Npc) spawn(282715, 579.415f, 168.109f, 66.000f, (byte) 0);
				break;
			case 2:
				protector = (Npc) spawn(282715, 581.316f, 157.520f, 66.000f, (byte) 0);
				break;
			case 3:
				protector = (Npc) spawn(282715, 575.073f, 147.338f, 66.000f, (byte) 0);
				break;
			case 4:
				protector = (Npc) spawn(282715, 585.119f, 150.989f, 66.000f, (byte) 0);
				break;
			case 5:
				protector = (Npc) spawn(282716, 581.141f, 148.342f, 66.000f, (byte) 0);
				break;
			case 6:
				protector = (Npc) spawn(282716, 584.240f, 142.233f, 66.000f, (byte) 0);
				break;
			}
			isSmallEggProtectorSpawned = true;
		} else if (!isHugeEggProtectorSpawned && this.getNpcId() == 282614) {
			SpawnEliteCommander(); // Random spawn SpawnEliteCommander to protect Egg
			isHugeEggProtectorSpawned = true;
		}
	}

	private void SpawnEliteCommander() {
		SpawnTemplate template = rndSpawnInRange(282712);
		protector = (Npc) SpawnEngine.spawnObject(template, getPosition().getInstanceId());
	}

	private SpawnTemplate rndSpawnInRange(int npcId) {
		float direction = Rnd.get(0, 199) / 100f;
		float x1 = (float) (Math.cos(Math.PI * direction) * 5);
		float y1 = (float) (Math.sin(Math.PI * direction) * 5);
		return SpawnEngine.addNewSingleTimeSpawn(getPosition().getMapId(), npcId, getPosition().getX() + x1,
				getPosition().getY() + y1, getPosition().getZ(), getPosition().getHeading());
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		switch (this.getNpcId()) {
		case 282613:
			smallEggSpawn();
			break;
		case 282614:
			hugeEggSpawn();
			break;
		}
	}

	private void smallEggSpawn() {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (getOwner() != null && !isAlreadyDead()) {
				AI2Actions.deleteOwner(PadmarashkaEggAI2.this);
				attackPlayer((Npc) spawn(282616, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0));
			}
		}, 60000); // TODO: Need right value
	}

	private void hugeEggSpawn() {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (getOwner() != null && !isAlreadyDead()) {
				AI2Actions.deleteOwner(PadmarashkaEggAI2.this);
				attackPlayer((Npc) spawn(282620, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0));
			}
		}, 120000); // TODO: Need right value
	}

	private void attackPlayer(final Npc npc) {
		ThreadPoolManager.getInstance().schedule(() -> {
			Npc padma = getOwner().getPosition().getWorldMapInstance().getNpc(218756);
			if (padma != null) {
				npc.setTarget(padma.getTarget());
				((AbstractAI) npc.getAi2()).setStateIfNot(AIState.WALKING);
				npc.setState(1);
				npc.getMoveController().moveToTargetObject();
				PacketSendUtility.broadcastPacket(npc,
						new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
			}
		}, 1000);
	}
}
