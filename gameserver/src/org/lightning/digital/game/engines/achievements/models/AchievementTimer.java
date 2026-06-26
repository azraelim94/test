package org.lightning.digital.game.engines.achievements.models;

import java.util.Timer;
import java.util.TimerTask;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 *
 * @author Source
 */
public class AchievementTimer {

	private Timer timer;

	private int Time = 0;

	@SuppressWarnings("unused")
	private final int achievementId;

	private boolean isTicking = false;

	private final Player player;

	/**
	 * @param achievementId
	 * @param seconds
	 * @param player
	 */
	public AchievementTimer(int achievementId, int seconds, Player player) {
		this.achievementId = achievementId;
		this.Time = seconds * 1000;
		this.player = player;
	}

	public void Start() {
		PacketSendUtility.sendMessage(player, "Timer started");
		timer = new Timer();
		isTicking = true;
		// TODO Send Packet that timer start
		TimerTask task = new TimerTask() {

			public void run() {
				PacketSendUtility.sendMessage(player, "Timer is over");
				onEnd();
			}

		};

		timer.schedule(task, Time);
	}

	public void Stop() {
		timer.cancel();
		onEnd();
	}

	public void onEnd() {
		// TODO Send Packet that timer end
		isTicking = false;
	}

	public boolean isTicking() {
		return this.isTicking;
	}

	public int getTimeSeconds() {
		return this.Time / 1000;
	}

}
