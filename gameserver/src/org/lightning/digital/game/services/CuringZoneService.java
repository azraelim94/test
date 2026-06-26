/*
 * This file is part of aion-lightning <aion-lightning.org>.
 * 
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.curingzone.CuringObject;
import org.lightning.digital.game.model.templates.curingzones.CuringTemplate;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author xTz
 */
public class CuringZoneService {

	Logger log = LoggerFactory.getLogger(CuringZoneService.class);
	private List<CuringObject> curingObjects = new ArrayList<>();

	private CuringZoneService() {
		for (CuringTemplate t : DataManager.CURING_OBJECTS_DATA.getCuringObject()) {
			CuringObject obj = new CuringObject(t, 0);
			obj.spawn();
			curingObjects.add(obj);
		}
		log.info("spawned Curing Zones");
		startTask();
	}

	private void startTask() {
		ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			for (final CuringObject obj : curingObjects) {
				obj.getKnownList().doOnAllPlayers((Player) -> {
					if (MathUtil.isIn3dRange(obj, Player, obj.getRange()) && !Player.getEffectController().hasAbnormalEffect(8751)) {
						SkillEngine.getInstance().getSkill(Player, 8751, 1, Player).useNoAnimationSkill();
					}
				});
			}
		}, 1000, 1000);
	}

	private static class SingletonHolder {

		protected static final CuringZoneService instance = new CuringZoneService();
	}

	public static final CuringZoneService getInstance() {
		return SingletonHolder.instance;
	}

}