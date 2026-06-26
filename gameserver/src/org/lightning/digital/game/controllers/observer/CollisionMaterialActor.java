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
package org.lightning.digital.game.controllers.observer;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import org.lightning.digital.game.configs.main.GeoDataConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.zone.models.ZoneInstance;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.materials.MaterialActTime;
import org.lightning.digital.game.model.templates.materials.MaterialSkill;
import org.lightning.digital.game.model.templates.materials.MaterialTemplate;
import org.lightning.digital.game.model.templates.zone.ZoneClassName;
import org.lightning.digital.game.services.WeatherService;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.gametime.DayTime;
import org.lightning.digital.game.utils.gametime.GameTime;
import org.lightning.digital.game.utils.gametime.GameTimeManager;

import com.aionemu.commons.geo.collision.CollisionIntention;
import com.aionemu.commons.geo.collision.CollisionResult;
import com.aionemu.commons.geo.collision.CollisionResults;
import com.aionemu.commons.geo.math.Vector3f;
import com.aionemu.commons.geo.scene.Spatial;

/**
 * @author Rolandas
 */
public class CollisionMaterialActor extends AbstractCollisionObserver implements IActor {

	private MaterialTemplate actionTemplate;
	private AtomicReference<MaterialSkill> currentSkill = new AtomicReference<MaterialSkill>();
	private AtomicBoolean isCanceled = new AtomicBoolean();

	public CollisionMaterialActor(Creature creature, Spatial geometry, MaterialTemplate actionTemplate) {
		super(creature, geometry, CollisionIntention.MATERIAL.getId());
		this.actionTemplate = actionTemplate;
	}

	private MaterialSkill getSkillForTarget(Creature creature) {
		if (creature instanceof Player) {
			Player player = (Player) creature;
			if (player.isProtectionActive())
				return null;
		}

		MaterialSkill foundSkill = null;
		for (MaterialSkill skill : actionTemplate.getSkills()) {
			if (skill.getTarget().isTarget(creature)) {
				foundSkill = skill;
				break;
			}
		}
		if (foundSkill == null)
			return null;

		int weatherCode = -1;
		if (creature.getActiveRegion() == null)
			return null;
		List<ZoneInstance> zones = creature.getActiveRegion().getZones(creature);
		for (ZoneInstance regionZone : zones) {
			if (regionZone.getZoneTemplate().getZoneType() == ZoneClassName.WEATHER) {
				Vector3f center = geometry.getWorldBound().getCenter();
				if (!regionZone.getAreaTemplate().isInside3D(center.x, center.y, center.z))
					continue;
				int weatherZoneId = DataManager.ZONE_DATA.getWeatherZoneId(regionZone.getZoneTemplate());
				weatherCode = WeatherService.getInstance().getWeatherCode(creature.getWorldId(), weatherZoneId);
				break;
			}
		}

		boolean dependsOnWeather = geometry.getName().indexOf("WEATHER") != -1;
		// TODO: fix it
		if (dependsOnWeather && weatherCode > 0)
			return null; // not active in any weather (usually, during rain and after rain, not before)

		if (foundSkill.getTime() == null)
			return foundSkill;

		GameTime gameTime = (GameTime) GameTimeManager.getGameTime().clone();
		if (foundSkill.getTime() == MaterialActTime.DAY && weatherCode == 0)
			return foundSkill; // Sunny day, according to client data

		if (gameTime.getDayTime() == DayTime.NIGHT) {
			if (foundSkill.getTime() == MaterialActTime.NIGHT)
				return foundSkill;
		}
		else
			return foundSkill;

		return null;
	}

	@Override
	public void onMoved(CollisionResults collisionResults) {
		if (isCanceled.get())
			return;
		if (collisionResults.size() == 0) {
			return;
		}
		else {
			if (GeoDataConfig.GEO_MATERIALS_SHOWDETAILS && creature instanceof Player) {
				Player player = (Player) creature;
				if (player.isGM()) {
					CollisionResult result = collisionResults.getClosestCollision();
					PacketSendUtility.sendMessage(player, "Entered " + result.getGeometry().getName());
				}
			}
			act();
		}
	}

	@Override
	public void act() {
		final MaterialSkill actSkill = getSkillForTarget(creature);
		if (currentSkill.getAndSet(actSkill) != actSkill) {
			if (actSkill == null)
				return;
			if (creature.getEffectController().hasAbnormalEffect(actSkill.getId())) {
				return;
			}
			Future<?> task = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
				if (!creature.getEffectController().hasAbnormalEffect(actSkill.getId())) {
					if (GeoDataConfig.GEO_MATERIALS_SHOWDETAILS && creature instanceof Player) {
						Player player = (Player) creature;
						if (player.isGM()) {
							PacketSendUtility.sendMessage(player, "Use skill=" + actSkill.getId());
						}
					}
					SkillEngine.getInstance().applyEffectDirectly(actSkill.getId(), creature, creature, 0);
				}
			}, 0, (long) (actSkill.getFrequency() * 1000));
			creature.getController().addTask(TaskId.MATERIAL_ACTION, task);
		}
	}

	@Override
	public void abort() {
		isCanceled.set(true);
		Future<?> existingTask = creature.getController().getTask(TaskId.MATERIAL_ACTION);
		if (existingTask != null) {
			creature.getController().cancelTask(TaskId.MATERIAL_ACTION);
		}
		currentSkill.set(null);
	}

	@Override
	public void died(Creature creature) {
		abort();
	}

	@Override
	public void setEnabled(boolean enable) {
		// TODO Auto-generated method stub	
	};

}
