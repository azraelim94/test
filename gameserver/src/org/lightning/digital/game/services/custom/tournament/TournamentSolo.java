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
package org.lightning.digital.game.services.custom.tournament;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.world.WorldMapInstance;


/**
 * @author ViAl
 *
 */
public class TournamentSolo {

	private WorldMapInstance lobby;
	private Point entryPoint;
	/**
	 * Все игроки зарегистрированные на турнир, за исключением выбывших
	 */
	private List<Integer> playersRegistered;
	/**
	 * Игроки которые примут участие в след. раунде турнира
	 */
	private List<Integer> nextRoundPlayers;
	private int currentRound;
	
	/**
	 * @param lobby
	 * @param entryPoint
	 */
	public TournamentSolo(WorldMapInstance lobby, Point entryPoint) {
		this.lobby = lobby;
		this.entryPoint = entryPoint;
		this.playersRegistered = new ArrayList<Integer>();
		this.nextRoundPlayers = new ArrayList<Integer>();
	}
	
	public int getId() {
		return lobby.getInstanceId();
	}

	public WorldMapInstance getLobby() {
		return lobby;
	}

	public Point getEntryPoint() {
		return entryPoint;
	}
	
	public void register(Integer pid) {
		if(!this.playersRegistered.contains(pid))
			this.playersRegistered.add(pid);
	}
	
	public void unregister(Integer pid) {
		this.playersRegistered.remove(pid);
		this.nextRoundPlayers.remove(pid);
	}
	
	public boolean isRegistered(Integer playerId) {
		return playersRegistered.contains(playerId);
	}
	
	public void moveToNextRound(Integer pid) {
		this.playersRegistered.remove(pid);
		this.nextRoundPlayers.add(pid);
	}
	
	public boolean startNextRound() {
	//если турнир только начался - добавляем всех зарегистрированных игроков в след. раунд
		if(currentRound == 0) {
			currentRound++;
			for(Player player : getLobby().getPlayersInside())
				TournamentService.getInstance().registerPlayer(player, getLobby());
			return true;
		}
	//если турнир шёл - добавляем всех игроков из раунда в список зарегистрированных
		else if(playersRegistered.isEmpty() && !nextRoundPlayers.isEmpty()) {
			if(lobby.getPlayersInside().size() >= nextRoundSize()) {
				playersRegistered.addAll(nextRoundPlayers);
				nextRoundPlayers.clear();
				currentRound++;
				return true;
			}
		}
		return false;
	}
	
	public int regPlayersSize() {
		return playersRegistered.size();
	}
	
	public int nextRoundSize() {
		return nextRoundPlayers.size();
	}
	
	public int totalPlayersSize() {
		return regPlayersSize() + nextRoundSize();
	}
	
	public String getTournamentPlace() {
		int restPlayers = regPlayersSize();
		if(restPlayers > 16)
			return "1/32";
		else if(restPlayers > 8 && restPlayers <= 16)
			return "1/16";
		else if(restPlayers > 4 && restPlayers < 8)
			return "1/4";
		else if(restPlayers > 2 && restPlayers < 4)
			return "1/2";
		else
			return "FINAL";
	}
	
	
}
