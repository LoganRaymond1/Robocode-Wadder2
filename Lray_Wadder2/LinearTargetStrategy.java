package Lray_Wadder2;

import static robocode.util.Utils.*;

/**
 * A targeting strategy implementation that uses linear targeting.
 * This strategy leads shots in front of the enemy based on their lateral
 * velocity.
 */
public class LinearTargetStrategy extends TargetStrategy {
	// The amount to lead the shot dependant on the enemy's velocity.
	private double leadMultiplier;

	/**
	 * Constructs a new LinearTargetStrategy.
	 * 
	 * @param gunHeading     the current heading of the gun in degrees
	 * @param bearing        the bearing to the target in degrees
	 * @param leadMultiplier the amount to lead the shot by
	 */
	LinearTargetStrategy(double gunHeading, double bearing, double leadMultiplier) {
		// Call the constructor of the TargetStrategy superclass
		super(gunHeading, bearing);
		this.leadMultiplier = leadMultiplier;
	}

	/**
	 * Calculates the angle to turn the gun to target the enemy.
	 * Adds the lead multiplier to the bearing and normalizes the angle between -180
	 * and 180 degrees
	 * Linear targeting from https://robowiki.net/wiki/Linear_Targeting has been
	 * adapted to use
	 * degrees and to be slightly more accurate.
	 * 
	 * @return the relative angle in degrees to turn the gun
	 */
	public double targetEnemy() {
		// (Bearing - gunHeading) is the exact angle to the enemy with no lead.
		return normalRelativeAngleDegrees(bearing - gunHeading + leadMultiplier);
	}
}
