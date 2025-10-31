package Lray_Wadder2;

/**
 * The Statistics class tracks and calculates various performance statsistics
 * for both our robot and the enemy robot.
 * The accuracies of both robots are calculated and used in other classes to
 * determine firing modes
 */
public class Statistics {

	// Number of bullets shot by our robot
	int bulletsShot = 0;
	// Number of bullets hit by our robot
	double bulletsHit = 0;
	// Number of bullets shot by the enemy robot
	int enemyShots = 0;
	// Number of bullets hit by the enemy robot
	double enemyHits = 0;
	// Accuracy of the enemy robot
	double enemyAccuracy = 0;
	// Accuracy of our robot
	double accuracy = 0;
	// Counter for radar scans
	int radarCount = 0;
	// Time since the last dodge
	long prevDodge = 0;

	/**
	 * Updates the accuracy statistics for both our robot and the enemy robot.
	 * If no bullets have been shot, accuracy is set to 0 as to avoid divide by 0
	 * errors.
	 */
	public void updateAccuracy() {
		if (bulletsShot == 0) {
			accuracy = 0;
			enemyAccuracy = 0;
		} else {
			accuracy = bulletsHit / bulletsShot; // Accuracy is hits divided by shots.
			enemyAccuracy = enemyHits / enemyShots;
		}
	}

	/**
	 * Checks if our robot's accuracy is low.
	 * Used to change targeting strategy depending on how well the current targeting
	 * strategy is performing.
	 * The bullets shot gives us a buffer to make sure we aren't preemptively
	 * changing strategies.
	 *
	 * @return true if accuracy is below 45% and more than 15 bullets have been
	 *         shot, false otherwise
	 */
	public boolean lowAccuracy() {
		return accuracy < 0.45 && bulletsShot > 15; // On a low accuracy, change targeting strategy.
	}

	/**
	 * Resets the enemy's accuracy statistics if their accuracy is above 20%.
	 * This ensures that high accuracy in a single round is not luck based.
	 */
	public void resetEnemyAccuracy() {
		// If enemy wins a round with a high accuracy, reset it to make sure it wasn't a
		// fluke.
		if (enemyAccuracy > 0.2) {
			enemyShots = 0;
			enemyHits = 0;
		}
	}

	/**
	 * Resets the radar scan counter to zero.
	 */
	public void resetRadarCount() {
		radarCount = 0;
	}

	/**
	 * Resets statistics that only need to be used for one round.
	 * Currently being reset is the time between dodges which doesn't carry through.
	 */
	public void resetEndOfRoundStats() {
		prevDodge = 0;
	}
}
