/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.managers;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.security.FloodFilter;
import org.lightning.digital.game.model.security.FloodResult;

/**
 * @author WeRn
 */
public final class FloodManager {
	
	private long ZERO = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1);
	private Map<String, LogEntry> entries = new HashMap<>();
	private ReentrantLock lock = new ReentrantLock();
	private int tickLength;
	private int tickAmount;
	private FloodFilter[] filters;

	public FloodManager(final int msecPerTick, final FloodFilter... filters) {
		this.tickLength = msecPerTick;
		this.filters = filters;
		int max = 1;
		for (FloodFilter filter : filters)
			max = Math.max(filter.getTickLimit() + 1, max);
		tickAmount = max;
		ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			lock.lock();
			try {
				Iterator<LogEntry> iter = entries.values().iterator();
				while (iter.hasNext()) {
					LogEntry le = iter.next();
					if (le.isActive())
						continue;
					iter.remove();
				}
			} finally {
				lock.unlock();
			}
		}, 60000, 60000);
	}

	public FloodResult isFlooding(final String key, final boolean increment) {
		if (key == null || key.isEmpty())
			return FloodResult.REJECTED;

		lock.lock();
		try {
			LogEntry entry = entries.get(key);
			if (entry == null) {
				entry = new LogEntry();
				entries.put(key, entry);
			}
			return entry.isFlooding(increment);
		} finally {
			lock.unlock();
		}
	}

	public long getZero() {
		return ZERO;
	}

	public int getTickLength() {
		return tickLength;
	}

	public int getTickAmount() {
		return tickAmount;
	}

	public FloodFilter[] getFilters() {
		return filters;
	}
	
	public class LogEntry {
		
		private final short[] ticks = new short[tickAmount];
		private int lastTick = getCurrentTick();

		public int getCurrentTick() {
			return (int) ((System.currentTimeMillis() - ZERO) / tickLength);
		}

		public boolean isActive() {
			return getCurrentTick() - lastTick < tickAmount * 10;
		}

		public FloodResult isFlooding(final boolean increment) {
			final int currentTick = getCurrentTick();

			if (currentTick - lastTick >= ticks.length) {
				lastTick = currentTick;
				Arrays.fill(ticks, (short) 0);
			} else if (lastTick > currentTick) {
				LoggerManager.warn("The current tick (" + currentTick + ") is smaller than the last (" + lastTick + ")!", new IllegalStateException(), LoggerType.FLOOD_MANAGER);
				lastTick = currentTick;
			} else
				while (currentTick != lastTick) {
					lastTick++;
					ticks[lastTick % ticks.length] = 0;
				}

			if (increment)
				ticks[lastTick % ticks.length]++;

			for (FloodFilter filter : filters) {
				int previousSum = 0;
				int currentSum = 0;

				for (int i = 0; i <= filter.getTickLimit(); i++) {
					int value = ticks[(lastTick - i) % ticks.length];

					if (i != 0)
						previousSum += value;

					if (i != filter.getTickLimit())
						currentSum += value;
				}

				if (previousSum > filter.getRejectLimit() || currentSum > filter.getRejectLimit())
					return FloodResult.REJECTED;

				if (previousSum > filter.getWarnLimit() || currentSum > filter.getWarnLimit())
					return FloodResult.WARNED;
			}

			return FloodResult.ACCEPTED;
		}
	}

}
