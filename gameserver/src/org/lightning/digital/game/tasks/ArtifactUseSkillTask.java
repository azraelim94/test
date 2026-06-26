/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.tasks;

import static org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE.STR_ARTIFACT_FIRE;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AbstractAI;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.siege.SiegeNpc;
import org.lightning.digital.game.model.siege.ArtifactLocation;
import org.lightning.digital.game.model.siege.ArtifactStatus;
import org.lightning.digital.game.network.aion.serverpackets.SM_ABYSS_ARTIFACT_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.skillengine.properties.TargetSpeciesAttribute;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
public class ArtifactUseSkillTask implements Runnable {

	private ArtifactLocation artifact;
	private Player player;
	private SkillTemplate skill;
	private int runCount = 1;
	private SM_ABYSS_ARTIFACT_INFO pkt;
	private SM_SYSTEM_MESSAGE message;
	private AbstractAI ai;

	/**
	 * @param artifact
	 * @param targetRace
	 */
	public ArtifactUseSkillTask(ArtifactLocation artifact, Player activator, SkillTemplate skill, AbstractAI ai) {
		this.artifact = artifact;
		this.player = activator;
		this.skill = skill;
		this.pkt = new SM_ABYSS_ARTIFACT_INFO(artifact.getLocationId());
		this.message = STR_ARTIFACT_FIRE(activator.getRace().getRaceDescriptionId(), player.getName(),
				new DescriptionId(skill.getNameId()));
	}

	@Override
	public void run() {
		if (artifact.getTemplate().getRepeatCount() < runCount)
			return;

		final boolean start = (runCount == 1);
		final boolean end = (runCount == artifact.getTemplate().getRepeatCount());

		runCount++;
		player.getPosition().getWorldMapInstance().doOnAllPlayers((Player) -> {
			if (start)
				PacketSendUtility.sendPacket(Player, message);
			artifact.setStatus(ArtifactStatus.ACTIVATED);
			PacketSendUtility.sendPacket(Player, pkt);
			if (end) {
				artifact.setStatus(ArtifactStatus.IDLE);
				PacketSendUtility.sendPacket(Player, pkt);
			}
		});
		boolean pc = skill.getProperties().getTargetSpecies() == TargetSpeciesAttribute.PC;
		for (Creature creature : artifact.getCreatures().values()) {
			if (creature.getActingCreature() instanceof Player || (creature instanceof SiegeNpc && !pc)) {
				switch (skill.getProperties().getTargetRelation()) {
					case FRIEND:
						if (player.isEnemy(creature))
							continue;
						break;
					case ENEMY:
						if (!player.isEnemy(creature))
							continue;
						break;
				}
				AI2Actions.applyEffect(ai, skill, creature);
			}
		}
	}
}
