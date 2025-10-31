package Lray_Wadder2;

import robocode.*;
import java.awt.Color;
import java.lang.Math;
import static robocode.util.Utils.*;
import java.awt.geom.*;
import java.util.ArrayList;

/**
 * Main robot class that handles the robot's actions.
 * Includes behaviours for scanning enemies, bullet hits, robot hits, and other
 * game events.
 */
public class LRaymond_Wadder2 extends AdvancedRobot implements Constants {
	// Direction of the robot's movement. 1 is forwards, -1 is backwards.
	private int direction = 1;
	// Name of the previous robot that hit our robot.
	private String prevRobotHit = "";
	// List of all the enemy's current bullets on the field that have not passed us.
	// These bullets are the ones that we need to dodge with the bullet at index 0
	// being the most recent and most likely closest bullet to us.
	private ArrayList<EnemyBullet> bulletList = new ArrayList<EnemyBullet>();
	// Static statistics object to track both our robot's and enemy robot's
	// performance throughout rounds.
	// Stats from this object such as accuracy are used to determine targeting and
	// dodging strategies.
	private static Statistics stats = new Statistics();
	// Create an enemy object to track the enemy robot's information.
	// This object gets updated each scan with the enemy's current information.
	private Enemy currentTarget = new Enemy();

	/**
	 * Run method for the class.
	 * Initializes the robot's colour as well as some radar and gun behaviours.
	 */
	public void run() {
		setColors(Color.black, Color.black, Color.black, Color.pink, Color.pink); // Set colors of body, gun, radar,
																					// bullet, scan
		setAdjustGunForRobotTurn(true); // Keep gun in still position when moving tank body
		setAdjustRadarForRobotTurn(true); // Keep radar in still position when moving tank body
		setAdjustRadarForGunTurn(true); // Separate the movement of the radar and gun
		setTurnRadarRight(Double.POSITIVE_INFINITY); // Infinitely spin radar when searching for target
	}

	/**
	 * Handles the event when a robot is scanned. Updates information about the
	 * enemy,
	 * manages movement, and handles targeting / firing.
	 *
	 * @param e the ScannedRobotEvent containing information about the scanned robot
	 */
	public void onScannedRobot(ScannedRobotEvent e) {
		double x = getX(); // Current x position
		double y = getY(); // Current y position
		double absoluteBearing = getHeading() + e.getBearing(); // Absolute bearing to the enemy. Angle from 0 degrees
																// to the enemy
		double distance = e.getDistance(); // Distance from our robot to the enemy.
		// Calculate the current x and y coordinates of the enemy based of their angle
		// and distance from our robot.
		// X and Y components of the triangle connecting our robots positions.
		double enemyCurX = x + Math.sin(Math.toRadians(absoluteBearing)) * distance;
		double enemyCurY = y + Math.cos(Math.toRadians(absoluteBearing)) * distance;

		// Update the enemy robot's information on every scan
		// Object is created in the class level, so it can just be updated here.
		// Updates bearing, velocity, x, y, heading, our heading, name, distance, and
		// energy.
		currentTarget.update(
				e.getBearing(),
				e.getVelocity(),
				enemyCurX,
				enemyCurY,
				e.getHeading(),
				getHeading(),
				e.getName(),
				distance,
				e.getEnergy());

		// Movement
		// Declared here instead of in the interface as getBattleFieldHeight() and
		// getBattleFieldWidth() methods are inherited from AdvancedRobot class
		final double HEIGHT = getBattleFieldHeight(); // Battle field height.
		final double WIDTH = getBattleFieldWidth(); // Battle field width
		double destination; // Predicted angle to move towards when our predicted position is outside the
							// field.
		double turn; // Angle to turn robot body
		double moveDirection; // Direction to move robot body during wall smoothing.
		double heading = getHeading(); // Current heading of our robot.

		// Targeting
		double firePower; // Our gun's firepower
		double gunTurn; // Angle to move our gun

		// Creates a rectangle that represents the field.
		// The rectangle is used to check if our coordinates are within the field.
		Rectangle2D field = new Rectangle2D.Double(FIELD_MIN_X, FIELD_MIN_Y, WIDTH - 2 * FIELD_MIN_X,
				HEIGHT - 2 * FIELD_MIN_Y);

		// Update the accuracy of both our robot and the enemies robot.
		stats.updateAccuracy();

		// Set our original future destination to be perpendicular to the enemy.
		// By staying perpendicular, our dodging is more effective and we stay closer to
		// the enemy when fighting.
		destination = absoluteBearing - PERPENDICULAR * direction;

		// By using a predicted future postisiton of our robot that is 150 pixels in
		// front / behind us, we
		// keep increasing the destination angle until that predicted position is within
		// the field.
		// By the time we move forward enough to reach that point, our robot will still
		// be within the field,
		// essentially smoothing our movement and preventing us from hitting walls.
		while (!field.contains(x + Math.sin(Math.toRadians(destination)) * TOLERANCE,
				y + Math.cos(Math.toRadians(destination)) * TOLERANCE)) {
			// Increase the angle by 0.1 degrees in the direction we are moving until we are
			// within valid boundaries
			destination += direction * 0.1;
		}

		// Once the predicted location is within the boundaries, normalize the angle to
		// between -180 and 180 degrees.
		// This keeps our robot from doing full spins when turning.
		turn = normalRelativeAngleDegrees(destination - heading);
		moveDirection = 1; // Assume a positive direction
		// Past a 90 degree turn, we are moving backwards, so normalize the angle and
		// change move direction.
		if (Math.abs(turn) > PERPENDICULAR) {
			turn = normalRelativeAngleDegrees(turn + 180);
			moveDirection = -moveDirection;
		}
		setTurnRight(turn); // Turn robot
		// 80 is a number that moves us enough while not making us move too far and hit
		// other objects on the field.
		setAhead(80 * moveDirection); // Move robot in the direction we are facing.

		stats.radarCount++; // Increase the scan count without finding our target.
		// After 7 unsuccessful scans of finding our target, reset the target and search
		// for a new one.
		// This is to prevent us from spinning infinetly and not finding a target.
		if (stats.radarCount > 7) {
			currentTarget.clearActiveTarget(); // Clears the current target back to null
		}
		if (!currentTarget.isActiveTarget() && currentTarget.getActiveTarget() != null) {
			return; // If we scan a robot that isn't our target, exit method to save time and keep
					// scanning
		}

		if (currentTarget.getActiveTarget() == null) {
			stats.resetRadarCount(); // If there is no current target, reset our search scans
			currentTarget.makeActiveTarget(); // Assign the current scan to the target.
		}

		// Reset seach counter if we have scanned our target.
		// This is so that we don't reset the target even if we scan our active target.
		if (currentTarget.isActiveTarget()) {
			stats.resetRadarCount();
		}

		setTurnRadarLeft(getRadarTurnRemaining()); // Radar lock on the enemy

		for (int i = 0; i < bulletList.size(); i++) {
			if (bulletList.get(i).bulletPassed(x, y, getTime())) {
				// Remove every bullet in the bulletList if it has already passed us.
				// This keeps all the bullets that are a possible threat to us in the list,
				// with the oldest and closest bullet to us at index 0.
				bulletList.remove(i);
			}
		}

		// Check if the enemy has taken a shot
		if (currentTarget.bulletShot()) {
			stats.enemyShots++; // Increment the amount of bullets the enemy has shot
			double eBulletSpeed = MAX_BULLET_SPEED - 3 * (currentTarget.bulletPower()); // Calculate the bullet speed of
																						// the enemy
			// Create a new bullet based on robot positions and the enemy's bullet speed.
			EnemyBullet bullet = new EnemyBullet(enemyCurX, enemyCurY, x, y, eBulletSpeed, getTime());
			bulletList.add(bullet); // Add the bullet to the list of bullets currently on the field / ones that
									// haven't passed us yet.
			// Check if we haven't dodged withing the last 10 turns and if the enemy is not
			// targeting head on.
			// Reversing direction and dodging bullets when the enemy is shooting head on
			// tends to not work well,
			// so that condition is also checked.
			// A cooldown of 10 ticks is used to prevent us from dodging too often back into
			// other bullets.
			// If the enemy shoots two bullets and we dodge one right away, dodging the
			// second right after
			// would move our robot backwards and into the first bullet.
			if (getTime() - stats.prevDodge > 10 && !currentTarget.isHeadOn()) {
				direction = -direction; // Change movement direction.
				stats.prevDodge = getTime(); // Reset the time since the last dodge.
			}
		}

		currentTarget.updatePrevEnergy(); // Update the enemies energy for the next scan.

		// Calculate our fire power based on the distance to the enemy.
		// Shoots at a higher power when closer where we are more likely to be more
		// accurate
		if (distance < 250) {
			firePower = 3;
		} else if (distance < 350) {
			firePower = 2;
		} else if (distance < 450) {
			firePower = 1.5;
		} else {
			firePower = 1;
		}

		// Choose targeting strategy based on our accuracy.
		// Default to the simple targeting strategy as it works much better than
		// linear targeting when the enemy is moving very predictably.
		// After some bullets are shot and our accuracy is low, switch to linear
		// targeting
		// in hopes to improve our accuracy and beat the other robot.
		if (stats.lowAccuracy()) {
			gunTurn = currentTarget.targetEnemy(getGunHeading()); // Linear
		} else {
			gunTurn = currentTarget.targetEnemy(getGunHeading(), firePower, x, y); // Simple targeting strategy

		}

		// Set the angle to turn the gun after calculating it above
		setTurnGunRight(gunTurn);

		// Fire if we have enough energy not to disable ourselves, and if our gun's heat
		// is 0 as to not waste a turn / tick.
		// Gun heat increases after every shot and we can only shoot when it is 0
		if (getGunHeat() < .01) {
			if (getEnergy() > firePower) {
				setFire(firePower); // Fire a bullet.
				stats.bulletsShot++; // Increment the amount of bullets we have shot.
			}
		}
	}

	/**
	 * Handles the event when the robot hits a wall. Reverses direction.
	 *
	 * @param e the HitWallEvent containing the wall hit's information
	 */
	public void onHitWall(HitWallEvent e) {
		direction = -direction; // Change movement direction
	}

	/**
	 * Handles the event when the robot is hit by a bullet. Updates statistics
	 * and changes target if hit by the same robot twice in a row.
	 *
	 * @param e the HitByBulletEvent containing information about the bullet hit
	 */
	public void onHitByBullet(HitByBulletEvent e) {
		stats.enemyHits++;
		// If the same enemy hits us twice in a row, make them our new target.
		// This is to prevent our robot from switching targets too often when many
		// enemies are hitting us
		// Needed for battles with multiple enemies.
		if (prevRobotHit == e.getName()) {
			currentTarget.setActiveTarget(e.getName());
		}
		prevRobotHit = e.getName(); // Set previous hit to the robot that hit us.
		// When hit by a bullet, determine if they shot head on or if they were leading
		// shots.
		// This is used to determine if we are going to dodge or not the next time the
		// enemy shoots.
		currentTarget.determineIfHeadOn(bulletList, getX(), getY());
	}

	/**
	 * Handles the event when the robot collides with another robot. Sets the hit
	 * robot to our current target.
	 * A closer robot is preferred as a target compared to a robot that is further
	 * away as they are a bigger threat.
	 *
	 * @param e the HitRobotEvent containing information about the collision
	 */
	public void onHitRobot(HitRobotEvent e) {
		currentTarget.setActiveTarget(e.getName()); // On collision with another robot, set them as the target.
	}

	/**
	 * Handles the event when the robot's bullet hits another robot. Updates
	 * statistics and resets the target if the enemy has died.
	 *
	 * @param e the BulletHitEvent containing information about the bullet hit
	 */
	public void onBulletHit(BulletHitEvent e) {
		stats.bulletsHit++; // Increment the amount of bullets we have hit.
		if (e.getEnergy() == 0) { // If the bullet kills the enemy, reset target so we don't waste time looking
									// for them
			currentTarget.setActiveTarget(null); // Null means an empty target.
		}
	}

	/**
	 * Handles the event when the robot wins a round. Performs a celebration.
	 *
	 * @param e the WinEvent triggered when the robot wins
	 */
	public void onWin(WinEvent e) {
		for (int i = 0; i < 50; i++) { // Celebration
			setTurnRight(20);
			setAhead(20);
			setTurnLeft(40);
		}
	}

	/**
	 * Handles the event when the robot is destroyed. Resets enemy accuracy
	 * statistics.
	 *
	 * @param event the DeathEvent triggered when the robot is destroyed
	 */
	public void onDeath(DeathEvent event) {
		// If we lose a round, reset the enemy's accuracy if they are shooting above 20%
		// This is to make sure that if they win a round with a high accuracy, it wasn't
		// a fluke.
		// I noticed that I would lose matches to enemies if they get a lucky first
		// round and I never reset their accuracy.
		// For example, if they were shooting head on and managed to hit a lot of shots,
		// i would start dodging when i don't need to,
		// making me lose subsequent rounds.
		stats.resetEnemyAccuracy();
	}

	/**
	 * Handles the event when a round ends. Resets end of round statistics.
	 *
	 * @param e the RoundEndedEvent triggered at the end of a round
	 */
	public void onRoundEnded(RoundEndedEvent e) {
		stats.resetEndOfRoundStats(); // Reset stats that don't carry through rounds.
	}
}