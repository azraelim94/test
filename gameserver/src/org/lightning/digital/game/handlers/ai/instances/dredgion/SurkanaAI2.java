package org.lightning.digital.game.handlers.ai.instances.dredgion;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.handlers.ai.NoActionAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Skill;

/**
 * recieve only 1 dmg with each attack(handled by super)
 * 
 * Aggro the whole room on attack
 * 
 * @author Luzien
 */
@AIName("surkana")
public class SurkanaAI2 extends NoActionAI2 {

	private Future<?> timer;

	@Override
	protected void handleSpawned() {
		skillTask();
		super.handleSpawned();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		// room aggro
		checkForSupport(creature);
	}

	/**
	 * @param creature
	 */
	private void checkForSupport(Creature creature) {
		for (VisibleObject object : getKnownList().getKnownObjects().values()) {
			if (object instanceof Npc && isInRange(object, 25) && !((Npc) object).getLifeStats().isAlreadyDead())
				((Npc) object).getAi2().onCreatureEvent(AIEventType.CREATURE_AGGRO, creature);
		}
	}
	
	private void skillTask() {
		timer = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (!getOwner().getEffectController().hasAbnormalEffect(18251))
				SkillEngine.getInstance().getSkill(getOwner(), 18251, 65, getOwner()).useNoAnimationSkill(); // Surkan buff
		}, 5000, 5000);
	}

	private void cancelTask() {
		if (timer != null && !timer.isCancelled()) {
			timer.cancel(true);
		}
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		cancelTask();
		getOwner().getController().onDelete();
	}
	
	@Override
	public int modifyDamage(Skill skill, Creature creature, int damage) {
		return 1;
	}
	
	@Override
	public int modifyDamage(Creature creature, int damage) {
		return 1;
	}
}
