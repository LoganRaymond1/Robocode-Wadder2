package Lray_Wadder2;

/**
 * The TargetStrategy class serves as an abstract base class for implementing
 * the two different targeting strategies that the Wadder2 has.
 */
public abstract class TargetStrategy {
	// The current heading of the gun
	protected double gunHeading;
	// The bearing to the target
	// This value is calculated for the simple targeting
	protected double bearing;

	/**
	 * Constructs a new TargetStrategy with the specified gun heading and bearing.
	 *
	 * @param gunHeading the current heading of the gun in degrees
	 * @param bearing    the bearing to the target in degrees
	 */
	TargetStrategy(double gunHeading, double bearing) {
		// "this" keyword is used to refer to the current instance of the class
		this.gunHeading = gunHeading;
		this.bearing = bearing;
	}

	/**
	 * Abstract method to calculate the angle to turn the gun to target the enemy.
	 *
	 * @return the relative angle to turn the gun
	 */
	abstract double targetEnemy();
}
