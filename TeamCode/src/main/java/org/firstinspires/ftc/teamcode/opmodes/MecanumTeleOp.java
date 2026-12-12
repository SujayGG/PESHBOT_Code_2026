package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive;

/**
 * Standard Mecanum Drive TeleOp OpMode (Runs without Pedro Pathing tuning).
 *
 * <h2>Gamepad 1 Controls:</h2>
 * <ul>
 *   <li><b>Left Stick Y</b> – Forward / Reverse drive</li>
 *   <li><b>Right Trigger / Left Trigger</b> – Trigger Throttle / Reverse Brake option</li>
 *   <li><b>Left Stick X</b> – Strafe Left / Right</li>
 *   <li><b>Right Stick X</b> – Turn / Steer Left or Right</li>
 *   <li><b>Left Bumper</b> – Slow Mode (Hold for precision control)</li>
 *   <li><b>Options / Back Button</b> – Reset IMU heading</li>
 * </ul>
 */
@TeleOp(name = "Mecanum TeleOp", group = "Competition")
public class MecanumTeleOp extends LinearOpMode {

    private static final double STICK_DEADZONE = 0.05;

    @Override
    public void runOpMode() {
        // Initialize the MecanumDrive subsystem directly (no Pedro tuning required)
        MecanumDrive drive = new MecanumDrive(hardwareMap);

        telemetry.addLine("=== MECANUM TELEOP READY ===");
        telemetry.addLine("Left Stick: Drive / Strafe");
        telemetry.addLine("Right Stick: Turn");
        telemetry.addLine("RT / LT: Throttle / Reverse Brake");
        telemetry.addLine("Left Bumper: Hold for Slow Mode");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Read stick and trigger inputs
            double stickForward = -gamepad1.left_stick_y; // Invert Y stick
            double triggerForward = gamepad1.right_trigger - gamepad1.left_trigger;

            // Use trigger throttle/brake if pulled; otherwise use stick forward
            double forward = (Math.abs(triggerForward) > STICK_DEADZONE) ? triggerForward : stickForward;
            double strafe = gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            // Padding for worn out controller sticks
            if (Math.abs(forward) < STICK_DEADZONE) forward = 0;
            if (Math.abs(strafe) < STICK_DEADZONE) strafe = 0;
            if (Math.abs(turn) < STICK_DEADZONE) turn = 0;

            boolean slowMode = gamepad1.left_bumper;

            // Reset heading when Back or Options is pressed
            if (gamepad1.options || gamepad1.back) {
                drive.resetHeading();
            }

            // Drive robot-centric
            drive.driveRobotCentric(forward, strafe, turn, slowMode);

            // Telemetry feedback
            drive.outputTelemetry(telemetry);
            telemetry.addData("Forward", "%.2f", forward);
            telemetry.addData("Strafe", "%.2f", strafe);
            telemetry.addData("Turn", "%.2f", turn);
            telemetry.addData("Slow Mode", slowMode ? "ON" : "OFF");
            telemetry.update();
        }

        drive.stop();
    }
}
