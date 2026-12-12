package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive;

/**
 * Blue alliance: drive from the blue starting position to the far side of the
 * field, where we shoot pollen.
 *
 * <p>Dead-reckoning (encoders + IMU), no Pedro. Robot is a ~14" x 14" mecanum.
 *
 * <p><b>The distances below are PLACEHOLDERS.</b> I don't have the BIOBUZZ field
 * dimensions or your exact start/shoot spots. Measure on the real field
 * (tape measure, centre of robot start to centre of robot at the shoot spot),
 * then edit the numbers. Because the robot is 14" wide, remember the distance
 * is how far the robot's CENTRE moves, not the gap between walls.
 */
@Autonomous(name = "Blue Cross To Shoot", group = "Competition")
public class BlueCrossToShootAuto extends LinearOpMode {

    /** Drive/strafe power for this auto only (0-1). Lower than the shared
     *  DriveConstants.AUTO_DRIVE_POWER (0.5) so it stays controlled and
     *  accurate while you tune. Raise it once the distances are right. */
    private static final double DRIVE_POWER = 0.35;

    // ---- Measure these on the real field ------------------------------------
    // Start: middle of tile F3, back touching the wall (robot centre ~7" from
    // the wall), facing away from it. Shoot: centre of D6, which is 60" from
    // the wall -> 53" of total forward travel. Tiles are 24", so 3 -> 6 is 72"
    // sideways.

    /** Step 1: forward off the wall to clear the FLOWER before strafing. */
    private static final double FORWARD_1_IN = 6;
    /**
     * Step 2: strafe right (+) / left (-) inches from tile 3 to tile 6.
     * CHECK THE SIGN: if the robot heads toward tile 2/1 instead, make it -72.
     */
    private static final double CROSS_FIELD_IN = 72;
    /** Step 3: rest of the way to row D (53" total minus the 6" in step 1). */
    private static final double FORWARD_2_IN = 47;
    /**
     * Step 4: turn to face the field centre. From D6 the centre is ~12" further
     * from the wall and ~60" sideways back toward tile 1, i.e. atan(60/12) = 79°
     * off straight ahead. Positive heading = turn left, so this flips sign
     * automatically with the strafe direction (strafe right -> turn left).
     * 0 = same way the robot faced at INIT.
     */
    private static final double SHOOT_HEADING_DEG = Math.signum(CROSS_FIELD_IN) * 79;
    // -------------------------------------------------------------------------

    private MecanumDrive drive;

    @Override
    public void runOpMode() {
        drive = new MecanumDrive(hardwareMap);

        telemetry.addData("Status", "Initialized — facing the way you want heading 0");
        telemetry.update();

        waitForStart();
        if (isStopRequested()) return;

        driveInches(FORWARD_1_IN, 4.0);
        strafeInches(CROSS_FIELD_IN, 6.0);
        driveInches(FORWARD_2_IN, 3.0);
        turnToHeading(SHOOT_HEADING_DEG, 2.0);

        // TODO: fire pollen here once the shooter subsystem exists.

        telemetry.addData("Status", "At shoot position");
        telemetry.update();
    }

    private void driveInches(double inches, double timeoutSeconds) {
        drive.startDriveInches(inches, DRIVE_POWER);
        waitForDrive(timeoutSeconds);
    }

    private void strafeInches(double inches, double timeoutSeconds) {
        drive.startStrafeInches(inches, DRIVE_POWER);
        waitForDrive(timeoutSeconds);
    }

    private void waitForDrive(double timeoutSeconds) {
        ElapsedTime timer = new ElapsedTime();
        while (opModeIsActive() && drive.isBusyDriving() && timer.seconds() < timeoutSeconds) {
            drive.outputTelemetry(telemetry);
            telemetry.update();
        }
        drive.stopAndResetForTeleOp();
    }

    private void turnToHeading(double targetHeadingDegrees, double timeoutSeconds) {
        ElapsedTime timer = new ElapsedTime();
        while (opModeIsActive()
                && !drive.isAtHeading(targetHeadingDegrees)
                && timer.seconds() < timeoutSeconds) {
            drive.applyTurnCorrection(targetHeadingDegrees);
            drive.outputTelemetry(telemetry);
            telemetry.update();
        }
        drive.stop();
    }
}
