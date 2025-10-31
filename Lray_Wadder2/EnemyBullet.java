package Lray_Wadder2;

import static robocode.util.Utils.*;

/**
 * Represents a bullet that the enemy has shot
 * This class tracks and predicts the path of enemy bullets to help with
 * bullet dodging and defensive maneuvers.
 */
public class EnemyBullet implements Constants {
	// The X coordinate where the bullet was fired from
	private double startX;
	// The Y coordinate where the bullet was fired from
	private double startY;
	// The X coordinate of our robot when the bullet was detected
	private double robotX;
	// The Y coordinate of our robot when the bullet was detected
	private double robotY;
	// The speed of the bullet
	private double bulletSpeed;
	// The time when the bullet was fired
	private long shotTime;

	/**
	 * Constructs a new EnemyBullet with the specified parameters.
	 *
	 * @param startX      the X coordinate where the bullet was fired from
	 * @param startY      the Y coordinate where the bullet was fired from
	 * @param robotX      the X coordinate of our robot
	 * @param robotY      the Y coordinate of our robot
	 * @param bulletSpeed the speed of the bullet
	 * @param shotTime    the time when the bullet was fired
	 */
	EnemyBullet(double startX, double startY, double robotX, double robotY, double bulletSpeed, long shotTime) {
		// "this" keyword is used to refer to the current instance of the class
		this.startX = startX;
		this.startY = startY;
		this.robotX = robotX;
		this.robotY = robotY;
		this.bulletSpeed = bulletSpeed;
		this.shotTime = shotTime;
	}

	/**
	 * Determines if the bullet has passed our robot's position.
	 * By comparing the original distance from the shot to our robot's position,
	 * we can mark the bullet as passed once it has traveled further than that
	 * distance.
	 * This is used to remove bullets that have passed our robot, so that we can
	 * focus on
	 * dodging bullets that have the potential to hit us.
	 *
	 * @param x           the X coordinate of the point
	 * @param y           the Y coordinate of the point
	 * @param currentTime the current game time
	 * @return true if the bullet has passed the point, false otherwise
	 */
	public boolean bulletPassed(double x, double y, long currentTime) {
		double startDistance = Math.hypot(x - startX, y - startY); // Get the starting distance from the bullets origin
																	// to our robot.
		// Calculate how far it has traveled since its shot time.
		// 10 is subtracted from the distance to account for any precision errors when
		// getting the bullets path.
		// Without it, bullets were being marked as passed before they truly passed our
		// robot.
		double travelDistance = Math.abs(bulletSpeed * (currentTime - shotTime)) - 10;
		// Return if the bullet has traveled further than the distance from the bullet
		// to our robot's position.
		if (travelDistance > startDistance) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Uses the angle between the bullet's origin and our robot to determine
	 * if the enemy is taking head on or leading shots after being hit by a bullet
	 * By knowing how the enemy shoots, our robot can adapt and dodge accordingly.
	 * Dodging enemy bullets is useful when the enemy leads their shots.
	 * In the case of head on shots, doding is unnecessary as the shots will not hit
	 * us
	 * if we keep moving.
	 *
	 * @param hitX the X coordinate of where the bullet hit our robot.
	 * @param hitY the Y coordinate of where the bullet hit our robot.
	 * @return true if it was a head-on shot, false if it was a leading shot
	 */
	public boolean getAngle(double hitX, double hitY) {
		double startAngle = Math.toDegrees(Math.atan2(robotX - startX, robotY - startY)); // Angle between the 2 robots
																							// when the bullet was
																							// fired.
		double hitAngle = Math.toDegrees(Math.atan2(hitX - startX, hitY - startY)); // Angle between the 2 robots when
																					// the bullet hit us.
		// By finding the difference between where the bullet was fired and where it
		// hit,
		// we can determine if the enemy was shooting directly at our tank, or if they
		// were leading the shot.
		// Getting hit in a position different from when the bullet was shot means that
		// they were aiming exactly at our robot.
		double difference = normalRelativeAngleDegrees(hitAngle - startAngle);
		// 10 degree tolerance to determine a led or head on shot.
		// Some head on shots may be calculated to be slightly off, so this is used to
		// account for that.
		if (Math.abs(difference) > HEAD_ON_SHOT_TOLERANCE) {
			return false;
		} else {
			return true;
		}
	}
}
