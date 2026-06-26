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
package org.lightning.digital.game.engines.ai;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.configs.main.AIConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.AiListener;
import org.lightning.digital.game.engines.ai.models.AiNames;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.GameEngine;

/**
 * @author ATracer
 */
public class AI2Engine implements GameEngine {

	private static final Logger log = LoggerFactory.getLogger(AI2Engine.class);
	private Map<String, Class<? extends AbstractAI>> aiMap = new HashMap<>();

	public int getSize() {
		return aiMap.size();
	}

	@Override
	public void load(CountDownLatch progressLatch) {
		try {
			log.info("AI2 engine load started");
			AiListener handler = new AiListener();
			this.aiMap = handler.getAiHandlers();
			validateScripts();
        } 
        catch (Exception e) {
            throw new GameServerError("Can't initialize ai handlers.", e);
        } 
        finally {
            if (progressLatch != null)
                progressLatch.countDown();
        }
	}

	@Override
	public void shutdown() {
		aiMap.clear();
		log.info("AI2 engine shutdown.");
	}

	public void registerAI(Class<? extends AbstractAI> class1) {
		AIName nameAnnotation = class1.getAnnotation(AIName.class);
		if (nameAnnotation != null) {
			aiMap.put(nameAnnotation.value(), class1);
		}
	}

	public final AiHandler setupAI(String name, Creature owner) {
		AbstractAI aiInstance = null;
		try {
			aiInstance = aiMap.get(name).newInstance();
			aiInstance.setOwner(owner);
			owner.setAi2(aiInstance);
			if (AIConfig.ONCREATE_DEBUG) {
				aiInstance.setLogging(true);
			}
		}
		catch (Exception e) {
			log.error("[AI2] AI factory error: " + name, e);
		}
		return aiInstance;
	}

	/**
	 * @param aiName
	 * @param owner
	 */
	public void setupAI(AiNames aiName, Npc owner) {
		setupAI(aiName.getName(), owner);
	}
	
	private void validateScripts() {
		Collection<String> npcAINames = DataManager.NPC_DATA.getNpcData().values().stream().map(npc -> npc.getAi()).collect(Collectors.toSet());
		npcAINames.stream().forEach(n -> {
			try {
				aiMap.get(n).newInstance();
			}
			catch (Exception e) {
				log.error("[AI2Engine]: AI factory error: " + n, e);
			}
		});
		npcAINames.removeAll(aiMap.keySet());
		if(npcAINames.size() > 0){
			log.warn("Bad AI names: " + npcAINames.stream().collect(Collectors.joining(", ")));
		}
	}

	public static final AI2Engine getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {

		protected static final AI2Engine instance = new AI2Engine();
	}
}
