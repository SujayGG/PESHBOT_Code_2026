package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

/**
 * TeleOp OpMode for Pedro Pathing / Competition TeleOp ("Pedro Tele").
 *
 * <h2>Hardware Configuration Required:</h2>
 * <ul>
 *   <li><b>Drivetrain Motors:</b> "frontLeft", "frontRight", "backLeft", "backRight" (Mecanum)</li>
 *   <li><b>Turret / Outtake Motors:</b> "turretShoot" (pinwheel/shooter) and "turretTurn" (turret base)</li>
 * </ul>
 */
@TeleOp(name = "Pedro Tele", group = "Competition")
public class PedroTele extends LinearOpMode {

    private static final double STICK_DEADZONE = 0.05;

    // Pedro Pathing & Subsystems
    private Follower follower;
    private com.pedropathing.drivetrain.Drivetrain pedroDrivetrain;
    private MecanumDrive drive;
    private Turret turret;
    private Intake intake;
    /** Odometry localizer (pods + IMU) used for pose/speed telemetry. */
    private com.pedropathing.localization.Localizer localizer;


    @Override
    public void runOpMode() {
        telemetry.addLine("=== INITIALIZING PEDRO TELEOP ===");
        telemetry.update();

        // 1. Initialize Pedro Pathing Follower & Drivetrain
        try {
            pedroDrivetrain = org.firstinspires.ftc.teamcode.pedro.Constants.drivetrain(hardwareMap);
            if (org.firstinspires.ftc.teamcode.pedro.Constants.isFullyTuned()) {
                follower = org.firstinspires.ftc.teamcode.pedro.Constants.create(hardwareMap);
                telemetry.addLine("Pedro Pathing Follower: READY & ACTIVATED");
            } else {
                telemetry.addLine("Pedro Pathing: Drivetrain ready (Untuned Follower, using Drivetrain)");
            }
        } catch (Exception e) {
            follower = null;
            pedroDrivetrain = null;
            telemetry.addData("Pedro Pathing Notice", e.getMessage());
        }

        // Odometry for telemetry (works without the Foresight tuner). Shares the follower's if present.
        try {
            localizer = (follower != null)
                    ? follower.localizer
                    : org.firstinspires.ftc.teamcode.pedro.Constants.localizer(hardwareMap);
            telemetry.addLine("Odometry localizer: READY");
        } catch (Exception e) {
            localizer = null;
            telemetry.addData("Odometry Notice", e.getMessage());
        }

        try {
            drive = new MecanumDrive(hardwareMap);
            telemetry.addLine("MecanumDrive subsystem: READY");
        } catch (Exception e) {
            drive = null;
            telemetry.addData("MecanumDrive Warning", "Hardware missing or unconfigured: " + e.getMessage());
        }

        // 2. Initialize Turret / Outtake subsystem ("turretShoot" + "turretTurn")
        try {
            turret = new Turret(hardwareMap);
            telemetry.addLine("Turret subsystem: READY");
        } catch (Exception e) {
            turret = null;
            telemetry.addData("Turret Subsystem Notice", "Failed: " + e.getMessage());
        }

        try {
            intake = new Intake(hardwareMap);
            telemetry.addLine("Intake subsystem: READY");
        } catch (Exception e) {
            intake = null;
            telemetry.addData("Intake Warning", "'intake' motor not found: " + e.getMessage());
        }

        ElapsedTime loopTimer = new ElapsedTime();

        telemetry.addLine("=== PEDRO TELEOP READY ===");
        telemetry.addLine("GP1 Left Stick: Drive/Strafe | GP1 Right Stick: Turn");
        telemetry.addLine("GP1/GP2 RT / A: Shoot (turretShoot) | GP2 RS-X / DPAD: Turn (turretTurn)");
        telemetry.addLine("LT: Intake in | B: Intake out");
        telemetry.update();

        waitForStart();

        boolean previousA = false;
        boolean shooterToggledOn = false;

        while (opModeIsActive()) {
            loopTimer.reset();

            // ----------------------------------------------------------------
            // 1. Drivetrain Control (4-Wheel Mecanum)
            // ----------------------------------------------------------------
            if (follower != null && pedroDrivetrain != null) {
                double forward = -gamepad1.left_stick_y;
                double strafe = gamepad1.left_stick_x;
                double turn = gamepad1.right_stick_x;
                pedroDrivetrain.drive(new com.pedropathing.drivetrain.DrivePowers(forward, strafe, turn), false);
                follower.update();
            } else if (drive != null) {
                double forward = -gamepad1.left_stick_y; // Invert Y stick
                double strafe = gamepad1.left_stick_x;
                double turn = gamepad1.right_stick_x;

                // Deadzone filtering
                if (Math.abs(forward) < STICK_DEADZONE) forward = 0;
                if (Math.abs(strafe) < STICK_DEADZONE) strafe = 0;
                if (Math.abs(turn) < STICK_DEADZONE) turn = 0;

                boolean slowMode = gamepad1.left_bumper;

                // Reset heading if requested
                if (gamepad1.options || gamepad1.back) {
                    drive.resetHeading();
                }

                drive.driveRobotCentric(forward, strafe, turn, slowMode);
            }

            // ----------------------------------------------------------------
            // 2. Turret Turn Control ("turretTurn")
            // ----------------------------------------------------------------
            double turnPower = 0.0;
            if (Math.abs(gamepad2.right_stick_x) >= STICK_DEADZONE) {
                turnPower = gamepad2.right_stick_x;
            } else if (Math.abs(gamepad2.left_stick_x) >= STICK_DEADZONE) {
                turnPower = gamepad2.left_stick_x;
            } else if (gamepad1.dpad_right) {
                turnPower = 0.5;
            } else if (gamepad1.dpad_left) {
                turnPower = -0.5;
            }

            if (turret != null) {
                turret.setTurnPower(turnPower);
            }

            // ----------------------------------------------------------------
            // 3. Turret Shoot Control ("turretShoot")
            // ----------------------------------------------------------------
            boolean currentA = gamepad1.a || gamepad2.a;
            if (currentA && !previousA) {
                shooterToggledOn = !shooterToggledOn;
            }
            previousA = currentA;

            double triggerPower = Math.max(gamepad1.right_trigger, gamepad2.right_trigger);
            boolean bumperShoot = gamepad1.right_bumper || gamepad2.right_bumper;

            double shootPower = 0.0;
            if (triggerPower > STICK_DEADZONE) {
                shootPower = triggerPower;
            } else if (bumperShoot || shooterToggledOn) {
                shootPower = 1.0;
            }

            double baseLineSpeed = 50.0 / 100.0;
            if (turret != null) {
                turret.setShooterPower(Math.clamp(0.0, 0.5, shootPower) + baseLineSpeed);
            }

            // ----------------------------------------------------------------
            // 3b. Intake: left trigger = in (variable), B (either pad) = reverse
            // ----------------------------------------------------------------
            double intakePower = Math.max(gamepad1.left_trigger, gamepad2.left_trigger);
            if (gamepad1.b || gamepad2.b) intakePower = -1.0;
            if (intake != null) intake.setPower(intakePower);

            // ----------------------------------------------------------------
            // 4. Telemetry Output
            // ----------------------------------------------------------------
            if (localizer != null) {
                if (follower == null) localizer.update(); // follower.update() already did it otherwise
                com.pedropathing.math.Pose pose = localizer.pose();
                com.pedropathing.math.Velocity vel = localizer.velocity();
                telemetry.addData("--- Odometry ---", "");
                telemetry.addData("Pose x/y (in)", "%.1f / %.1f", pose.x(), pose.y());
                telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(pose.heading()));
                telemetry.addData("Robot speed (in/s)", "%.1f (vx %.1f, vy %.1f)",
                        Math.hypot(vel.vx, vel.vy), vel.vx, vel.vy);
                telemetry.addData("Turn rate (deg/s)", "%.1f", Math.toDegrees(vel.omega));
            }
            if (drive != null) {
                drive.outputTelemetry(telemetry);
            }
            if (intake != null) {
                intake.outputTelemetry(telemetry);
            }
            if (turret != null) {
                turret.outputTelemetry(telemetry);
            } else {
                telemetry.addData("Turret", "NOT FOUND - check config names turretShoot / turretTurn");
            }
            telemetry.addData("Drive mode", follower != null ? "Pedro follower" : (drive != null ? "MecanumDrive" : "none"));
            telemetry.addData("Stick fwd/strafe/turn", "%.2f / %.2f / %.2f",
                    -gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
            telemetry.addData("Shooter Toggle", shooterToggledOn ? "ON" : "OFF");
            telemetry.addData("Loop Time (ms)", "%.1f", loopTimer.milliseconds());
            telemetry.update();
        }

        // Clean up on stop
        if (drive != null) {
            drive.stop();
        }
        if (intake != null) intake.stop();
        if (turret != null) turret.stop();
    }
}
