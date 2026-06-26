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
package org.lightning.digital.game.services.custom.legionwars;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.LegionDAO;
import org.lightning.digital.game.database.dao.LegionWarsDAO;
import org.lightning.digital.game.database.dao.LegionWarsHistoryDAO;
import org.lightning.digital.game.database.dao.LegionWarsRequestsDAO;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.RequestResponseHandler;
import org.lightning.digital.game.model.team.legion.Legion;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUESTION_WINDOW;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author ViAl
 *
 */
public class LegionWarsService {
	
	private static final Logger log = LoggerFactory.getLogger(LegionWarsService.class);
	/**
	 * Legion ID - List<LegionWarRequest>
	 */
	private ConcurrentHashMap<Integer, List<LegionWarRequest>> requests;
	
	private LegionWarsService() {
		this.requests = new ConcurrentHashMap<Integer, List<LegionWarRequest>>();
		List<LegionWarRequest> loadedRequests = MySQLDataBaseLoader.get(LegionWarsRequestsDAO.class).loadRequests();
		log.info("Loaded "+loadedRequests.size()+" legion war requests.");
		int warsCount = MySQLDataBaseLoader.get(LegionWarsDAO.class).getWarsCount();
		log.info("Loaded "+warsCount+" active legion wars.");
		
		for(LegionWarRequest request : loadedRequests) {
			if(MySQLDataBaseLoader.get(LegionDAO.class).loadLegion(request.responser) == null) {
				MySQLDataBaseLoader.get(LegionWarsRequestsDAO.class).onLegionDisband(request.responser);
				continue;
			}
			int responserBgId = LegionService.getInstance().getLegionBGeneral(request.responser);
			if(!this.requests.containsKey(responserBgId)) {
				this.requests.put(responserBgId, new ArrayList<LegionWarRequest>());
			}
			List<LegionWarRequest> registeredRequests = this.requests.get(responserBgId);
			registeredRequests.add(request);
		}
		
		loadedRequests.clear();
		loadedRequests = null;
	}
	
	public void declareWar(Player declaratorBG, Legion declarator, Legion responser) {
		int responderBGObjId = LegionService.getInstance().getLegionBGeneral(responser.getLegionId());
		Player responserBG = World.getInstance().findPlayer(responderBGObjId);
		if(responserBG != null) {
			sendDeclareWarRequest(responserBG, declarator, responser);
		}
		else {
			storeWarRequest(declaratorBG, responderBGObjId, declarator, responser);
		}
	}
	
	private void sendDeclareWarRequest(final Player brigadeGeneral, final Legion declarator, final Legion responser) {
		String message = "Легион \""+declarator.getLegionName()+"\"(Всего легионеров:"+declarator.getLegionMembers().size()+", онлайн легионеров:"+declarator.getOnlineMembersCount()+") хочет объявить вам войну. Принять вызов?";
		RequestResponseHandler responseHandler = new RequestResponseHandler(brigadeGeneral) {
			public void acceptRequest(Creature requester, Player responder) {
				deleteWarRequest(brigadeGeneral.getObjectId(), declarator, responser);
				for(Player player : responser.getOnlineLegionMembers()) {
					PacketSendUtility.sendMessage(player, "Ваш легат принял вызов на войну от легиона "+declarator.getLegionName());
				}
				startWar(declarator, responser);
			}
			public void denyRequest(Creature requester, Player responder) {
				deleteWarRequest(brigadeGeneral.getObjectId(), declarator, responser);
				for(Player player : responser.getOnlineLegionMembers()) {
					PacketSendUtility.sendMessage(player, "Ваш легат отклонил вызов на войну от легиона "+declarator.getLegionName());
				}
				for(Player player : declarator.getOnlineLegionMembers()) {
					PacketSendUtility.sendMessage(player, "Легат "+responser.getLegionName()+" отклонил вызов на войну с вашим легионом.");
				}
			}
		};
		boolean requested = brigadeGeneral.getResponseRequester().putRequest(902247, responseHandler);
		if (requested) {
			PacketSendUtility.sendPacket(brigadeGeneral, new SM_QUESTION_WINDOW(902247, 0, 0, message));
			return;
		}
	}
	
	private void storeWarRequest(Player declaratorBG, int responserBgID, Legion declarator, Legion responser) {
		MySQLDataBaseLoader.get(LegionWarsRequestsDAO.class).storeWarDeclareRequest(declarator.getLegionId(), responser.getLegionId());
		PacketSendUtility.sendMessage(declaratorBG, "Легат легиона "+responser.getLegionName()+" сейчас не в сети. Он ответит на ваш вызов когда будет онлайн.");
		if(!this.requests.containsKey(responserBgID)) {
			this.requests.put(responserBgID, new ArrayList<LegionWarRequest>());
		}
		List<LegionWarRequest> registeredRequests = this.requests.get(responserBgID);
		registeredRequests.add(new LegionWarRequest(declarator.getLegionId(), responser.getLegionId()));
	}
	
	private void deleteWarRequest(int responserBgId, Legion declarator, Legion responser) {
		MySQLDataBaseLoader.get(LegionWarsRequestsDAO.class).deleteWarDeclareRequest(declarator.getLegionId(), responser.getLegionId());
		if(this.requests.containsKey(responserBgId)) {
			List<LegionWarRequest> registeredRequests = this.requests.get(responserBgId);
			Iterator<LegionWarRequest> it = registeredRequests.iterator();
			while(it.hasNext()) {
				LegionWarRequest request = it.next();
				if(request.declarator == declarator.getLegionId()) 
					it.remove();
			}
		}
	}
	
	private void startWar(Legion legion1, Legion legion2) {
		announceWorld("Легион \""+legion1.getLegionName()+"\" объявляет войну легиону \""+legion2.getLegionName()+"\"!");
		legion1.addWar(legion2.getLegionId());
		legion2.addWar(legion1.getLegionId());
		for(Player player : legion1.getOnlineLegionMembers()) {
			player.clearKnownlist();
			player.updateKnownlist();
		}
		for(Player player : legion2.getOnlineLegionMembers()) {
			player.clearKnownlist();
			player.updateKnownlist();
		}
		MySQLDataBaseLoader.get(LegionWarsDAO.class).insertLegionWar(legion1.getLegionId(), legion2.getLegionId());
		MySQLDataBaseLoader.get(LegionWarsHistoryDAO.class).storeHistory(legion1.getLegionId(), legion2.getLegionId(), "STARTED_WAR");
	}
	
	public void finishWar(Legion legion1, Legion legion2) {
		announceWorld("Легион \""+legion1.getLegionName()+"\" капитулировал перед легионом \""+legion2.getLegionName()+"\"!");
		legion1.cancelWar(legion2.getLegionId());
		legion2.cancelWar(legion1.getLegionId());
		for(Player player : legion1.getOnlineLegionMembers()) {
			player.clearKnownlist();
			player.updateKnownlist();
		}
		for(Player player : legion2.getOnlineLegionMembers()) {
			player.clearKnownlist();
			player.updateKnownlist();
		}
		MySQLDataBaseLoader.get(LegionWarsDAO.class).deleteLegionWar(legion1.getLegionId(), legion2.getLegionId());
		MySQLDataBaseLoader.get(LegionWarsHistoryDAO.class).storeHistory(legion1.getLegionId(), legion2.getLegionId(), "FINISHED_WAR");
	}
	
	private void announceWorld(String message) {
		if(message.isEmpty()) {
			return;
		}
		Iterator<Player> iter = World.getInstance().getPlayersIterator();
		while (iter.hasNext()) {
			Player p = iter.next();
			PacketSendUtility.sendBrightYellowMessageOnCenter(p, message);
		}
	}
	
	public void onLegionDisband(Legion legion) {
		MySQLDataBaseLoader.get(LegionWarsDAO.class).onLegionDisband(legion.getLegionId());
		MySQLDataBaseLoader.get(LegionWarsRequestsDAO.class).onLegionDisband(legion.getLegionId());
	}
	
	public void onLogin(Player player) {
		try {
			if(this.requests.containsKey(player.getObjectId())) {
				List<LegionWarRequest> registeredRequests = this.requests.get(player.getObjectId());
				for(LegionWarRequest request : registeredRequests) {
					Legion declarator = LegionService.getInstance().getLegion(request.declarator);
					Legion responser = LegionService.getInstance().getLegion(request.responser);
					sendDeclareWarRequest(player, declarator, responser);
				}
			}
		}
		catch(Exception e) {
			log.error("LegionWarsService: Error while entering world!", e);
		}
	}
	
	public boolean isEnemy(Player player1, Player player2) {
		if(!player1.isLegionMember())
			return false;
		if(!player2.isLegionMember())
			return false;
		Legion legion1 = player1.getLegion();
		Legion legion2 = player2.getLegion();
		if(legion1.isInWar(legion2.getLegionId())) {
			if(player1.getInstanceId() == 1 && player2.getInstanceId() == 1)
				return true;
		}
		return false;
	}
	
  public static LegionWarsService getInstance() {
    return SingletonHolder.instance;
  }

  private static final class SingletonHolder {
	    protected static final LegionWarsService instance = new LegionWarsService();
	}
}
