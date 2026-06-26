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
package org.lightning.digital.game.engines.html;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.engines.HTMLListener;
import org.lightning.digital.game.engines.html.handler.DummyHTMLHandler;
import org.lightning.digital.game.engines.html.handler.HTMLHandler;
import org.lightning.digital.game.engines.html.handler.HTMLName;
import org.lightning.digital.game.engines.html.service.HTMLService;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.idfactory.HTMLIDFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.GameEngine;

/**
 * @author ViAl
 *
 */
public class HTMLEngine implements GameEngine {

	private static final Logger log = LoggerFactory.getLogger(HTMLEngine.class);
	private static final HTMLHandler DUMMY_HTML_HANDLER = new DummyHTMLHandler();
	
	/**
	 * Handlers base classes.
	 */
	private Map<String, Class<? extends HTMLHandler>> handlers = new HashMap<String, Class<? extends HTMLHandler>>();
	/**
	 * Cached handlers.
	 */
	private Map<String, HTMLHandler> handlersCache = new HashMap<String, HTMLHandler>();
	/**
	 * Handlers that is not handled yet. Mapped by handler object id - handler
	 */
	private Map<Integer, HTMLHandler> awaitingHandlers = new HashMap<Integer, HTMLHandler>();
	/**
	 * Handlers that is not handled yet. Mapped by player object id - list of handlers
	 */
	private Map<Integer, List<HTMLHandler>> handlersByPlayerId = new HashMap<Integer, List<HTMLHandler>>();
	
	  @Override
	  public void load(CountDownLatch progressLatch) {
		  try {
			  HTMLListener handler = new HTMLListener();
		      this.handlers = handler.getHTMLsHandlers();
		      LoggerManager.info("HTML engine load started", LoggerType.HTML_SYSTEM);
	        } 
	        catch (Exception e) {
	            throw new GameServerError("Can't initialize html handlers.", e);
	        } 
	        finally {
	            if (progressLatch != null)
	                progressLatch.countDown();
	        }
	  }
	  
	  @Override
	  public int getSize() {
		return handlers.size();
	  }	

	public HTMLHandler getNotCachedHTMLHandler(String handlerName, Object... handlerData) {
		HTMLHandler htmlHandler = null;
		Class<? extends HTMLHandler> instanceClass = handlers.get(handlerName);
		if (instanceClass != null) {
			try {
				htmlHandler = instanceClass.newInstance();
				htmlHandler.initData(handlerData);
				htmlHandler.initElements();
				htmlHandler.compileElements();
			} catch (Exception ex) {
				log.warn("Can't instantiate HTML handler " + handlerName, ex);
			}
		}
		if (htmlHandler == null) {
			htmlHandler = DUMMY_HTML_HANDLER;
		}
		return htmlHandler;
	}

	public HTMLHandler getCachedHTMLHandler(String handlerName, Object... handlerData) {
		HTMLHandler htmlHandler = handlersCache.get(handlerName);
		if(htmlHandler != null) {
			return htmlHandler;
		}
		else {
			Class<? extends HTMLHandler> instanceClass = handlers.get(handlerName);
			if (instanceClass != null) {
				try {
					htmlHandler = instanceClass.newInstance();
					htmlHandler.initData(handlerData);
					htmlHandler.initElements();
					htmlHandler.compileElements();
					handlersCache.put(handlerName, htmlHandler);
				}
				catch (Exception ex) {
					log.warn("Can't instantiate HTML handler " + handlerName, ex);
				}
			}
			if (htmlHandler == null) {
				htmlHandler = DUMMY_HTML_HANDLER;
			}
		}
		return htmlHandler;
	}

	final void addHTMLHandlerClass(Class<? extends HTMLHandler> handler) {
		HTMLName htmlAnnotation = handler.getAnnotation(HTMLName.class);
		if (htmlAnnotation != null) {
			handlers.put(htmlAnnotation.value(), handler);
			return;
		}
	}
	
	public void sendHandler(Player player, HTMLHandler handler) {
		int handlerObjId = HTMLIDFactory.getInstance().nextId();
		sendHandler(player, handler, handlerObjId);
	}
	
	public void sendHandler(Player player, HTMLHandler handler, int handlerObjId) {
		HTMLService.sendData(player, handlerObjId, handler.getText());
		awaitingHandlers.put(handlerObjId, handler);
		if(!handlersByPlayerId.containsKey(player.getObjectId()))
			handlersByPlayerId.put(player.getObjectId(), new ArrayList<HTMLHandler>(1));
		List<HTMLHandler> playerHandlers = handlersByPlayerId.get(player.getObjectId());
		playerHandlers.add(handler);
	}
	
	public void handle(Player actor, int htmlObjId, List<Integer> itemIds, String answers) {
		HTMLHandler handler = awaitingHandlers.get(htmlObjId);
		if(handler != null) {
			try {
				handler.handle(actor, htmlObjId, itemIds, answers);
			}
			catch(Exception e) {
				log.error("Error while handling HTML script!", e);
			}
			HTMLIDFactory.getInstance().releaseId(htmlObjId);
			awaitingHandlers.remove(htmlObjId);
			List<HTMLHandler> playerHandlers = handlersByPlayerId.get(actor.getObjectId());
			if(playerHandlers != null) {
				playerHandlers.remove(handler);
				if(playerHandlers.isEmpty())
					handlersByPlayerId.remove(actor.getObjectId());
			}
		}
		else {
			log.warn("Player "+actor.getName()+" trying to answer on non existing HTML handler.");
		}
	}
	
	public boolean hasHandler(int playerId, String handlerName) {
		List<HTMLHandler> pHandlers = handlersByPlayerId.get(playerId);
		if(pHandlers == null)
			return false;
		for(HTMLHandler handler : pHandlers) {
			if(handler.getName().equals(handlerName))
				return true;
		}
		return false;
	}
	
	public void onLogout(Player player) {
		List<HTMLHandler> pHandlers = handlersByPlayerId.get(player.getObjectId());
		if(pHandlers != null) {
			pHandlers.clear();
		}
	}
	
	public static final HTMLEngine getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {
		protected static final HTMLEngine instance = new HTMLEngine();
	}

	@Override
	public void shutdown() {
		log.info("HTML Engine shutdown started");
		shutdown();
		log.info("HTML engine shutdown finished");
	}

}
