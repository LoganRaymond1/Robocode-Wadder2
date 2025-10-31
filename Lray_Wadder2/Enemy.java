package Lray_Wadder2;

import java.lang.Math;
import java.util.ArrayList;

/**
 * Represents an enemy robot in the game
 * This class tracks enemy information and provides targeting strategies
 * to help with aiming and shooting.
 */
public class Enemy implements Constants {
	// Enemy velocity
	private double velocity;
	// Enemy x coordinate
	private double x;
	// Enemy y coordinate
	private double y;
	// Enemy robot's heading
	private double heading;
	// Name of the enemy robot
	private String name;
	// Distance to the enemy robot
	private double distance;
	// Enemy robot's energy level
	private double energy;
	// Absolute bearing to the enemy robot
	// This is the angle from 0 degrees north to the enemy
	private double absoluteBearing;
	// Name of current robot being targeted
	private String activeTarget = null;
	// Energy of previously scanned robot
	private double prevEnergy = 0;
	// Boolean to indicate if the enemy is shooting head on
	private static boolean headOn = true;

	/**
	 * Updates the enemy robot's information on every scan
	 *
	 * @param bearing      bearing of the enemy robot
	 * @param velocity     velocity of the enemy robot
	 * @param x            X coordinate of the enemy robot
	 * @param y            Y coordinate of the enemy robot
	 * @param heading      enemy robot's heading
	 * @param robotHeading our robot's heading
	 * @param name         name of the enemy robot
	 * @param distance     distance to the enemy robot
	 * @param energy       energy level of the enemy robot
	 */
	public void update(double bearing, double velocity, double x, double y, double heading, double robotHeading,
			String name, double distance, double energy) {
		// "this" keyword is used to refer to the current instance of the class
		this.velocity = velocity;
		// Set velocity to 0 if the enemy is moving very slowly. Needed so that aiming
		// doesn't overshoot
		// Some robots would be in place moving as if they were vibrating which
		// confusing my robot's aim.
		if (velocity < 0.8 && velocity > -0.8) {
			this.velocity = 0;
		}
		this.x = x;
		this.y = y;
		this.heading = heading;

		this.name = name;
		this.distance = distance;
		this.energy = energy;
		// Absolute bearing is the angle from 0 degrees north to the enemy
		absoluteBearing = robotHeading + bearing;
	}

	/**
	 * Calculates the lateral velocity of the enemy robot.
	 * Used for linear targeting to lead shots.
	 *
	 * @return the lateral velocity component of the enemy relative to our robot
	 */
	public double calculateLateralVelocity() {
		return velocity * Math.sin(Math.toRadians(heading - absoluteBearing));
	}

	/**
	 * Linear targeting using the enemy's lateral velocity.
	 * Based off of testing, 4.8 was the most accurate multiplier to lead shots by.
	 *
	 * @param gunHeading the heading of our robot's gun
	 * @return the angle to turn the gun to target the enemy
	 */
	public double targetEnemy(double gunHeading) {
		// Creates a linear targeting strategy that leads our shot based on the enemies
		// lateral velocity.
		TargetStrategy targetingStrategy = new LinearTargetStrategy(gunHeading, absoluteBearing,
				calculateLateralVelocity() * 4.8);
		return targetingStrategy.targetEnemy();
	}

	/**
	 * Targets the enemy based on a predicted future coordinate.
	 * Works better than linear targeting in some cases where enemies more move in a
	 * circle / are more predictable.
	 * Their predictable and consistent movement allows for a much higher accuracy
	 * when using this targeting method.
	 *
	 * @param gunHeading current heading of the gun
	 * @param firePower  power of the bullet to be fired.
	 * @param robotX     our robot's X coordinate
	 * @param robotY     our robot's Y coordinate
	 * @return the angle to turn the gun to target the enemy
	 */
	public double targetEnemy(double gunHeading, double firePower, double robotX, double robotY) {
		double bulletSpeed = MAX_BULLET_SPEED - 3 * firePower; // Speed of bullet Calculation found at:
																// https://robowiki.net/wiki/Robocode/Game_Physics
		double timeToHit = distance / bulletSpeed; // Time = distance / velocity
		// Predict the enemy's future position based on their current velocity and time
		// it takes for the bullet to hit.
		double predictedX = x + Math.sin(Math.toRadians(heading)) * velocity * timeToHit;
		double predictedY = y + Math.cos(Math.toRadians(heading)) * velocity * timeToHit;
		// Get the bearing to the predicted position of the robot using our robot's
		// current position and the enemies predicted position.
		double targetBearing = Math.toDegrees(Math.atan2(predictedX - robotX, predictedY - robotY));
		// Get the angle to turn the gun using the simpleTargetStrategy class.
		TargetStrategy targetingStrategy = new SimpleTargetStrategy(gunHeading, targetBearing);
		return targetingStrategy.targetEnemy();
	}

	/**
	 * Determines if the enemy has fired a bullet based on their energy drop between
	 * scans.
	 *
	 * @return true if the enemy has fired a bullet, false otherwise
	 */
	public boolean bulletShot() {
		// Bullets have a min power of 0.1 and a max power of 3. A drop between these
		// values indicated a bullet being fired.
		return prevEnergy - energy > MIN_BULLET_POWER && prevEnergy - energy <= MAX_BULLET_POWER; // Check if the energy
																									// drop is between
																									// the min and max
																									// bullet power
	}

	/**
	 * Calculates the power of the bullet fired by the enemy.
	 * The power of a the enemies bullet is determined by the difference between
	 * their energy from the last scan to the current scan
	 *
	 * @return the power of the fired bullet based on energy drop
	 */
	public double bulletPower() {
		return prevEnergy - energy;
	}

	/**
	 * Sets the active target as the robot currently scanned.
	 */
	public void makeActiveTarget() {
		activeTarget = name;
	}

	/**
	 * Gets the name of the current active target.
	 *
	 * @return the name of the active target
	 */
	public String getActiveTarget() {
		return activeTarget;
	}

	/**
	 * Clears the active target.
	 */
	public void clearActiveTarget() {
		activeTarget = null;
	}

	/**
	 * Checks if this enemy is the active target.
	 * Used to determine if the current scan is the robot we want to shoot at.
	 *
	 * @return true if this enemy is the active target, false otherwise
	 */
	public boolean isActiveTarget() {
		return activeTarget != null && activeTarget.equals(name); // Null check to prevent null pointer exceptions
	}

	/**
	 * Sets the active target to the specified name.
	 *
	 * @param targetName the name of the robot to target
	 */
	public void setActiveTarget(String targetName) {
		activeTarget = targetName;
	}

	/**
	 * Updates the previous energy level to the current energy level.
	 */
	public void updatePrevEnergy() {
		prevEnergy = energy;
	}

	/**
	 * Indication if the enemy is using head on targeting.
	 * This is used to determine when to dodge bullets.
	 * If the enemy is targeting head on, dodging is not needed as they are not
	 * leading their shots,
	 * meaning that they will miss if we keep moving.
	 *
	 * @return true if the enemy uses head-on targeting, false otherwise
	 */
	public boolean isHeadOn() {
		return headOn;
	}

	/**
	 * Checks if the enemy is far enough away for an accurate guess of their
	 * targeting strategy.
	 *
	 * @param bulletList list of enemy bullets to analyze
	 * @param robotX     our robot's X coordinate
	 * @param robotY     our robot's Y coordinate
	 */
	public void determineIfHeadOn(ArrayList<EnemyBullet> bulletList, double robotX, double robotY) {
		// Checks bullet list size to ensure an index out of bounds exception doesn't
		// occur.
		// Distance check is used as getting shot from very close gives inaccurate
		// guesses on the enemies targeting strategy.
		if (distance > 100 && bulletList.size() > 0) {
			headOn = bulletList.get(0).getAngle(robotX, robotY);
		}
	}
}