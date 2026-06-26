package org.lightning.digital.game.engines.achievements.models;

/**
 *
 * @author Source
 */
public class AchievementVars {

	private final Integer[] achievementVars = new Integer[6];

	public AchievementVars() {
	}

	public AchievementVars(int var) {
		setVar(var);
	}

	/**
	 * @param id
	 * @return Achievement var by id.
	 */
	public int getVarById(int id) {
		return achievementVars[id];
	}

	/**
	 * @param id
	 * @param var
	 */
	public void setVarById(int id, int var) {
		achievementVars[id] = var;
	}

	/**
	 * @return int value of all values, stored in the array. Representation: Sum(value_on_index_i * 64^i)
	 */
	public int getAchievementVars() {
		int var = 0;
		for (int i = 5; i >= 0; i--) {
			var <<= 0x06;
			var |= achievementVars[i];
		}
		return var;
	}

	/**
	 * Fill the array with values, based on
	 *
	 * @param var value, represented like above
	 */
	public final void setVar(int var) {
		for (int i = 0; i <= 5; i++) {
			achievementVars[i] = var & 0x3F;
			var >>= 0x06;
		}
	}

}
