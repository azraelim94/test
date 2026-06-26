package org.lightning.digital.game.handlers.ai.instances.unstableSplinterpath;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.world.WorldPosition;

import com.aionemu.commons.utils.Rnd;

@AIName("unstablekaluvaspawn")
public class UnstableKaluvaSpawnAI2 extends NpcAI2 {

	private Future<?> task;

	@Override
	protected void handleDied() {
		super.handleDied();
		if (task != null && !task.isDone())
			task.cancel(true);
		checkKaluva();
	}

	@Override
	protected void handleCreatureSee(Creature creature) {
		checkDistance(this, creature);
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		checkDistance(this, creature);
	}

	private void checkDistance(NpcAI2 ai, Creature creature) {
		Npc kaluva = getPosition().getWorldMapInstance().getNpc(219553);
		if (creature instanceof Npc) {
			if (MathUtil.isIn3dRange(getOwner(), kaluva, 7) && task == null) {
				kaluva.getEffectController().removeEffect(19152);
				scheduleHatch();
			}
		}
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		SkillEngine.getInstance().getSkill(getOwner(), 19222, 55, getOwner()).useNoAnimationSkill();
	}

	private void checkKaluva() {
		Npc kaluva = getPosition().getWorldMapInstance().getNpc(219553);
		if (kaluva != null && !kaluva.getLifeStats().isAlreadyDead()) {
			kaluva.getEffectController().removeEffect(19152);
		}
		AI2Actions.deleteOwner(this);
	}

	private void scheduleHatch() {
		task = ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				hatchAdds();
				checkKaluva();
			}
		}, 28000); // schedule hatch when debuff ends(20s)
	}

	private void hatchAdds() { // 4 different spawn-formations; See Powerwiki for more information
		WorldPosition p = getPosition();
		switch (Rnd.get(1, 4)) {
		case 1:
			spawn(219572, p.getX(), p.getY(), p.getZ(), p.getHeading());
			spawn(219572, p.getX(), p.getY(), p.getZ(), p.getHeading());
			break;
		case 2:
			for (int i = 0; i < 12; i++) {
				spawn(219573, p.getX(), p.getY(), p.getZ(), p.getHeading());
			}
			break;
		case 3:
			spawn(219584, p.getX(), p.getY(), p.getZ(), p.getHeading());
			break;
		case 4:
			spawn(219572, p.getX(), p.getY(), p.getZ(), p.getHeading());
			spawn(219573, p.getX(), p.getY(), p.getZ(), p.getHeading());
			spawn(219573, p.getX(), p.getY(), p.getZ(), p.getHeading());
			spawn(219573, p.getX(), p.getY(), p.getZ(), p.getHeading());
			break;
		}
	}

}
