package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

/**
 * FTC TeleOp OpMode for controlling the Turret ("turretShoot" & "turretTurn")
 * along with robot mecanum driving.
 *
 * <h2>Robot Configuration Setup:</h2>
 * <ul>
 *   <li><b>"turretShoot"</b> (DcMotorEx / DcMotor) on Expansion Hub Motor Port 2: Shooter / Flywheel Motor.</li>
 *   <li><b>"turretTurn"</b> (DcMotorEx / DcMotor) on Expansion Hub Motor Port 1: Turret Rotation Motor.</li>
 *   <li><b>Drivetrain motors</b> ("frontLeft", "frontRight", "backLeft", "backRight") and IMU ("imu").</li>
 * </ul>
 *
 * <h2>Controls Overview:</h2>
 * <ul>
 *   <li><b>Gamepad 1 Right Trigger / Gamepad 2 Right Trigger</b>: Pull to shoot (proportional speed on "turretShoot").</li>
 *   <li><b>Gamepad 1 Right Bumper / A Button or Gamepad 2 A Button</b>: Full speed shooter (100% power on "turretShoot").</li>
 *   <li><b>Gamepad 2 Right Stick X / Left Stick X</b>: Turn turret left/right ("turretTurn").</li>
 *   <li><b>Gamepad 1 DPAD Left / Right</b>: Manual turn turret left/right.</li>
 *   <li><b>Gamepad 1 Left Stick & Right Stick</b>: Robot Mecanum Drive (forward, strafe, steer).</li>
 * </ul>
 */
@TeleOp(name = "Turret TeleOp", group = "Competition")
public class TurretTeleOp extends OpMode {

    private static final double STICK_DEADZONE = 0.05;

    private Turret turret;
    private MecanumDrive drive;
    private ElapsedTime loopTimer;

    private boolean previousA1 = false;
    private boolean shooterToggledOn = false;

    @Override
    public void init() {
        // Initialize Turret subsystem with hardware map
        turret = new Turret(hardwareMap);

        // Safely initialize Mecanum drive subsystem if drivetrain motors exist in hardware configuration
        try {
            drive = new MecanumDrive(hardwareMap);
        } catch (Exception e) {
            drive = null;
            telemetry.addData("Drive Notice", "MecanumDrive not found; running in standalone Turret mode.");
        }

        loopTimer = new ElapsedTime();

        telemetry.addLine("=== TURRET TELEOP INITIALIZED ===");
        telemetry.addLine("turretShoot : Expansion Hub Motor Port 2");
        telemetry.addLine("turretTurn  : Expansion Hub Motor Port 1");
        telemetry.addLine("Shooter: Right Trigger (variable) or A Button / Right Bumper (100%)");
        telemetry.addLine("Turret Turn: GP2 Right Stick X or GP1 DPAD Left/Right");
        telemetry.update();
    }

    @Override
    public void loop() {
        loopTimer.reset();

        // --------------------------------------------------------------------
        // 1. Drivetrain Control (Gamepad 1)
        // --------------------------------------------------------------------
        if (drive != null) {
            double forward = -gamepad1.left_stick_y; // Push forward is negative on Y stick
            double strafe = gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            if (Math.abs(forward) < STICK_DEADZONE) forward = 0;
            if (Math.abs(strafe) < STICK_DEADZONE) strafe = 0;
            if (Math.abs(turn) < STICK_DEADZONE) turn = 0;

            boolean slowMode = gamepad1.left_bumper;
            drive.driveRobotCentric(forward, strafe, turn, slowMode);
        }

        // --------------------------------------------------------------------
        // 2. Turret Turn Control ("turretTurn" on Expansion Hub Port 1)
        // --------------------------------------------------------------------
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

        turret.setTurnPower(turnPower);

        // --------------------------------------------------------------------
        // 3. Turret Shoot Control ("turretShoot" on Expansion Hub Port 2)
        // --------------------------------------------------------------------
        boolean currentA1 = gamepad1.a || gamepad2.a;
        if (currentA1 && !previousA1) {
            shooterToggledOn = !shooterToggledOn;
        }
        previousA1 = currentA1;

        double shooterTriggerPower = Math.max(gamepad1.right_trigger, gamepad2.right_trigger);
        boolean bumperShoot = gamepad1.right_bumper || gamepad2.right_bumper;

        if (shooterTriggerPower > STICK_DEADZONE) {
            turret.setShooterPower(shooterTriggerPower);
        } else if (bumperShoot || shooterToggledOn) {
            turret.setShooterPower(1.0);
        } else {
            turret.setShooterPower(0.0);
        }

        // --------------------------------------------------------------------
        // 4. Telemetry Output
        // --------------------------------------------------------------------
        turret.outputTelemetry(telemetry);
        if (drive != null) {
            drive.outputTelemetry(telemetry);
        }

        telemetry.addData("Shooter Toggle", shooterToggledOn ? "ON (Press A to toggle off)" : "OFF");
        telemetry.addData("Loop Time (ms)", "%.1f", loopTimer.milliseconds());
        telemetry.update();
    }

    @Override
    public void stop() {
        turret.stop();
        if (drive != null) {
            drive.stop();
        }
    }
}
