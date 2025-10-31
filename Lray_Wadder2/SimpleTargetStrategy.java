package Lray_Wadder2;

import static robocode.util.Utils.*;

/**
 * The SimpleTargetStrategy class implements a basic targeting strategy
 * for aiming at enemy robots using a predicted future position.
 * 
 */
public class SimpleTargetStrategy extends TargetStrategy {
	/**
	 * Constructs a new SimpleTargetStrategy with the specified gun heading and
	 * bearing.
	 *
	 * @param gunHeading the current heading of the gun
	 * @param bearing    the calculated bearing to the target found in the enemy
	 *                   class
	 */
	SimpleTargetStrategy(double gunHeading, double bearing) {
		super(gunHeading, bearing); // Call the constructor of the TargetStrategy superclass
	}

	/**
	 * Calculates the angle to turn the gun to target the enemy.
	 *
	 * @return the relative angle in degrees to turn the gun
	 */
	public double targetEnemy() {
		return normalRelativeAngleDegrees(bearing - gunHeading); // Return the calculated angle
	}
}
