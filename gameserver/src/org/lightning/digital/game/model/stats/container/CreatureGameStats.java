/*
 * This file is part of aion-unique <aion-unique.smfnew.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.stats.container;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import javolution.util.FastMap;
import javolution.util.FastMap.Entry;

import org.lightning.digital.game.model.SkillElement;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ManaStone;
import org.lightning.digital.game.model.stats.calc.AdditionStat;
import org.lightning.digital.game.model.stats.calc.ReverseStat;
import org.lightning.digital.game.model.stats.calc.Stat2;
import org.lightning.digital.game.model.stats.calc.StatCapUtil;
import org.lightning.digital.game.model.stats.calc.StatOwner;
import org.lightning.digital.game.model.stats.calc.functions.IStatFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatFunctionProxy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author xavier
 */
public abstract class CreatureGameStats<T extends Creature> {

	protected static final Logger log = LoggerFactory.getLogger(CreatureGameStats.class);

	private static final int ATTACK_MAX_COUNTER = Integer.MAX_VALUE;
	private long lastGeoUpdate = 0;

	private FastMap<StatEnum, TreeSet<IStatFunction>> stats;
	private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

	private int attackCounter = 0;
	protected T owner = null;

	private int cachedHP, cachedMP;

	protected CreatureGameStats(T owner) {
		this.owner = owner;
		this.stats = new FastMap<StatEnum, TreeSet<IStatFunction>>();
	}

	/**
	 * @return the atcount
	 */
	public int getAttackCounter() {
		return attackCounter;
	}

	/**
	 * @param atcount
	 *          the atcount to set
	 */
	protected void setAttackCounter(int attackCounter) {
		if (attackCounter <= 0) {
			this.attackCounter = 1;
		}
		else {
			this.attackCounter = attackCounter;
		}
	}

	public void increaseAttackCounter() {
		if (attackCounter == ATTACK_MAX_COUNTER) {
			this.attackCounter = 1;
		}
		else {
			this.attackCounter++;
		}
	}

	public final void addEffectOnly(StatOwner statOwner, List<? extends IStatFunction> functions) {
		lock.writeLock().lock();
		try {
			for (IStatFunction function : functions) {
				if (!stats.containsKey(function.getName()))
					stats.put(function.getName(), new TreeSet<IStatFunction>());
				IStatFunction func = function;
				if (function instanceof StatFunction) {
					func = new StatFunctionProxy(statOwner, function);
				}
				// If already contains old stat, it won't add anyway, so next check will be false positive
				// Useless Warning!!!
				/*
				TreeSet<IStatFunction> mods = getStatsByStatEnum(function.getName());
				if (mods.contains(func)) {
					log.warn("Effect " + statOwner + " already active" + func);
				}
				*/
				addFunction(function.getName(), func);
			}
		}
		finally {
			lock.writeLock().unlock();
		}
	}

	public final void addEffect(StatOwner statOwner, List<? extends IStatFunction> functions) {
		addEffectOnly(statOwner, functions);
		onStatsChange();
	}

	public final void endEffect(StatOwner statOwner) {
		lock.writeLock().lock();
		try {
			for (Entry<StatEnum, TreeSet<IStatFunction>> e = stats.head(), end = stats.tail(); (e = e.getNext()) != end;) {
				TreeSet<IStatFunction> value = e.getValue();
				for (Iterator<IStatFunction> iter = value.iterator(); iter.hasNext();) {
					IStatFunction ownedMod = iter.next();
					if (ownedMod.getOwner() != null && ownedMod.getOwner().equals(statOwner)) {
						iter.remove();
					}
				}
			}
		}
		finally {
			lock.writeLock().unlock();
		}
		onStatsChange();
	}

	public int getPositiveStat(StatEnum statEnum, int base) {
		Stat2 stat = getStat(statEnum, base);
		int value = stat.getCurrent();
		return value > 0 ? value : 0;
	}

	public int getPositiveReverseStat(StatEnum statEnum, int base) {
		Stat2 stat = getReverseStat(statEnum, base);
		int value = stat.getCurrent();
		return value > 0 ? value : 0;
	}

	public Stat2 getStat(StatEnum statEnum, int base) {
		Stat2 stat = new AdditionStat(statEnum, base, (Creature) owner);
		return getStat(statEnum, stat);
	}

	public Stat2 getStat(StatEnum statEnum, int base, float bonusRate) {
		Stat2 stat = new AdditionStat(statEnum, base, (Creature) owner, bonusRate);
		return getStat(statEnum, stat);
	}

	public Stat2 getReverseStat(StatEnum statEnum, int base) {
		Stat2 stat = new ReverseStat(statEnum, base, (Creature) owner);
		return getStat(statEnum, stat);
	}

	public Stat2 getReverseStat(StatEnum statEnum, int base, float bonusRate) {
		Stat2 stat = new ReverseStat(statEnum, base, (Creature) owner, bonusRate);
		return getStat(statEnum, stat);
	}

	public Stat2 getStat(StatEnum statEnum, Stat2 stat) {
		lock.readLock().lock();
		try {
			TreeSet<IStatFunction> functions = getStatsByStatEnum(statEnum);
			if (functions == null) {
				return stat;
			}
			for (IStatFunction func : functions) {
				if (func.validate(stat)) {
					func.apply(stat);
				}
			}
			StatCapUtil.calculateBaseValue(stat, owner);
			return stat;
		}
		finally {
			lock.readLock().unlock();
		}
	}

	public Stat2 getItemStatBoost(StatEnum statEnum, Stat2 stat) {
		lock.readLock().lock();
		try {
			TreeSet<IStatFunction> functions = getStatsByStatEnum(statEnum);
			if (functions == null || functions.isEmpty())
				return stat;
			for (IStatFunction func : functions) {
				if (func.validate(stat) && (func.getOwner() instanceof Item || func.getOwner() instanceof ManaStone))
					func.apply(stat);
			}
		}
		finally {
			lock.readLock().unlock();
		}
		return stat;
	}

	public abstract Stat2 getMaxHp();

	public abstract Stat2 getMaxMp();

	public abstract Stat2 getAttackSpeed();

	public abstract Stat2 getMovementSpeed();

	public abstract Stat2 getAttackRange();

	public abstract Stat2 getPDef();

	public abstract Stat2 getMDef();

	public abstract Stat2 getMResist();

	public abstract Stat2 getPower();

	public abstract Stat2 getHealth();

	public abstract Stat2 getAccuracy();

	public abstract Stat2 getAgility();

	public abstract Stat2 getKnowledge();

	public abstract Stat2 getWill();

	public abstract Stat2 getEvasion();

	public abstract Stat2 getParry();

	public abstract Stat2 getBlock();

	public abstract Stat2 getMainHandPAttack();

	public abstract Stat2 getMainHandPCritical();

	public abstract Stat2 getMainHandPAccuracy();

	public abstract Stat2 getMainHandMAttack();

	public abstract Stat2 getMBoost();

	public abstract Stat2 getMBResist();

	public abstract Stat2 getMAccuracy();

	public abstract Stat2 getMCritical();

	public abstract Stat2 getHpRegenRate();

	public abstract Stat2 getMpRegenRate();

	public abstract Stat2 getPCR();

	public abstract Stat2 getMCR();

	public abstract Stat2 getAllSpeed();

	public int getMagicalDefenseFor(SkillElement element) {
		switch (element) {
			case EARTH:
				return getStat(StatEnum.EARTH_RESISTANCE, 0).getCurrent();
			case FIRE:
				return getStat(StatEnum.FIRE_RESISTANCE, 0).getCurrent();
			case WATER:
				return getStat(StatEnum.WATER_RESISTANCE, 0).getCurrent();
			case WIND:
				return getStat(StatEnum.WIND_RESISTANCE, 0).getCurrent();
			case LIGHT:
				return getStat(StatEnum.ELEMENTAL_RESISTANCE_LIGHT, 0).getCurrent();
			case DARK:
				return getStat(StatEnum.ELEMENTAL_RESISTANCE_DARK, 0).getCurrent();
			default:
				return 0;
		}
	}

	public float getMovementSpeedFloat() {
		return getMovementSpeed().getCurrent() / 1000f;
	}

	/**
	 * Send packet about stats info
	 */
	public void updateStatInfo() {
	}

	/**
	 * Send packet about speed info
	 */
	public void updateSpeedInfo() {
	}

	public TreeSet<IStatFunction> getStatsByStatEnum(StatEnum stat) {
		TreeSet<IStatFunction> allStats = stats.get(stat);
		if (allStats == null)
			return null;
		TreeSet<IStatFunction> tmp = new TreeSet<IStatFunction>();
		List<IStatFunction> setFuncs = null;
		for (IStatFunction func : allStats) {
			if (func.getPriority() >= Integer.MAX_VALUE - 10) {
				if (setFuncs == null)
					setFuncs = new ArrayList<IStatFunction>();
				setFuncs.add(func);
			}
			else if (setFuncs != null) {
				// all StatSetFunctions added
				break;
			}
		}
		if (setFuncs == null)
			tmp.addAll(allStats);
		else
			tmp.addAll(setFuncs);
		return tmp;
	}

	private void addFunction(StatEnum stat, IStatFunction function) {
		TreeSet<IStatFunction> allStats = stats.get(stat);
		allStats.add(function);
	}

	/**
	 * @return
	 */
	public boolean checkGeoNeedUpdate() {
		long currentTime = System.currentTimeMillis();
		if (currentTime - lastGeoUpdate > 600) {
			lastGeoUpdate = currentTime;
			return true;
		}
		return false;
	}

	/**
	 * Perform additional calculations after effects added/removed<br>
	 * This method will be called outside of stats lock.
	 */
	protected void onStatsChange() {
		checkHPStats();
		checkMPStats();
	}

	private void checkHPStats() {
		synchronized (this) {
			int oldHP = cachedHP;
			cachedHP = 0;
			int newHP = this.getMaxHp().getCurrent();
			cachedHP = newHP;
			if (oldHP == 0) {
				oldHP = this.getMaxHp().getBase();
			}
			if (oldHP != newHP) {
				float percent = 1f * newHP / oldHP;
				owner.getLifeStats().setCurrentHp(Math.round(owner.getLifeStats().getCurrentHp() * percent));
			}
		}
	}
	

	private void checkMPStats() {
		synchronized (this) {
			int oldMP = cachedMP;
			cachedMP = 0;
			int newMP = this.getMaxMp().getCurrent();
			cachedMP = newMP;
			if (oldMP == 0) {
				oldMP = this.getMaxMp().getBase();
			}
			if (oldMP != newMP) {
				float percent = 1f * newMP / oldMP;
				owner.getLifeStats().setCurrentMp(Math.round(owner.getLifeStats().getCurrentMp() * percent));
			}
		}
	}
	
	public int getChargeSkillCastTime(int skillTime) {
		int chargeSkillTime = skillTime;
		if (owner instanceof Player) {
			Player p = (Player) owner;
			if (p.isMagicalClass()) {
				int bonusCatingSpeed = getStat(StatEnum.BOOST_CASTING_TIME, 1000).getBonus();
				int boostCastingSpeed = getStat(StatEnum.BOOST_CASTING_TIME_SKILL, 1000).getBonus();
				int castingSpeed = bonusCatingSpeed + boostCastingSpeed;
				if (castingSpeed > 750) {
					castingSpeed = 750;
				}
				chargeSkillTime = skillTime * (1000 - castingSpeed / 2) / 1000;
			}
			else {
				int baseSpeed = p.getGameStats().getAttackSpeed().getBase();
				int bonusSpeed = p.getGameStats().getAttackSpeed().getBonus() * -1;
				int castingSpeed = (int) ((float)bonusSpeed / baseSpeed * 1000);
				if (castingSpeed > 500) {
					castingSpeed = 500;
				}
				chargeSkillTime = skillTime * (1000 - castingSpeed / 2) / 1000;
			}
		}
		return chargeSkillTime;
	}
}
