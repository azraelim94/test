package org.lightning.digital.game.handlers.ai.instances.sauroBase;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.skillengine.SkillEngine;

import com.aionemu.commons.utils.Rnd;

@AIName("derakanak")
public class DerakanakAI2 extends AggressiveNpcAI2 {

	private int stage = 0;
	private boolean isStart = false;

	@Override
	protected void handleCreatureAggro(Creature creature) {
		super.handleCreatureAggro(creature);
		wakeUp();
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		wakeUp();
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void wakeUp() {
		isStart = true;
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 75 && stage < 1) {
			stage1();
			stage = 1;
		}
		if (hpPercentage <= 20 && stage < 2) {
			stage1();
			stage = 2;
		}
	}

	private void stage1() {
		int delay = 45000;
		if (isAlreadyDead() || !isStart)
			return;
		else {
			SkillEngine.getInstance().getSkill(getOwner(), 17888, 56, getOwner()).useNoAnimationSkill();
			scheduleDelayStage1(delay);
		}
	}

	private void stage2() {
		int delay = 15000;
		if (isAlreadyDead() || !isStart)
			return;
		else {
			SkillEngine.getInstance().getSkill(getOwner(), Rnd.get(2) == 0 ? 16918 : 16881, 56, getTarget())
					.useNoAnimationSkill();
			scheduleDelayStage2(delay);
		}
	}

	private void scheduleDelayStage2(int delay) {
		if (!isStart && !isAlreadyDead())
			return;
		else {
			ThreadPoolManager.getInstance().schedule(() -> {
				stage2();

			}, delay);
		}
	}

	private void scheduleDelayStage1(int delay) {
		if (!isStart && !isAlreadyDead())
			return;
		else {
			ThreadPoolManager.getInstance().schedule(() -> {
				stage1();
			}, delay);
		}
	}

	@Override
	protected void handleBackHome() {
		super.handleBackHome();
		isStart = false;
		stage = 0;
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		isStart = false;
		stage = 0;
	}
}