package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive;

/**
 * Car-style ("racing game") TeleOp for the mecanum drivetrain.
 *
 * <ul>
 *   <li><b>Left stick X</b> — steering (left / right). Works while driving
 *       and also turns the robot in place when no trigger is held.</li>
 *   <li><b>Right trigger</b> — drive forward (gas). Pressure = speed.</li>
 *   <li><b>Left trigger</b> — drive backward / brake. Pressure = speed.</li>
 *   <li><b>Both triggers held</b> — full stop. Motors are set to BRAKE, so the
 *       robot halts rather than coasting.</li>
 *   <li><b>Right bumper (hold)</b> — slow mode for precise lining up.</li>
 * </ul>
 *
 * Robot-centric: "forward" is whichever way the robot is facing.
 */
@TeleOp(name = "Trigger Drive TeleOp", group = "Competition")
public class TriggerDriveTeleOp extends OpMode {

    /** Ignore stick / trigger values smaller than this (worn controllers drift). */
    private static final double DEADZONE = 0.05;

    /** A trigger counts as "held" for the both-triggers stop above this value. */
    private static final double TRIGGER_HELD = 0.1;

    private MecanumDrive drive;

    @Override
    public void init() {
        drive = new MecanumDrive(hardwareMap);
        telemetry.addData("Status", "Initialised");
        telemetry.addData("Controls", "LS X = steer, RT = forward, LT = reverse/brake, both = stop");
        telemetry.update();
    }

    @Override
    public void loop() {
        double gas = gamepad1.right_trigger;
        double reverse = gamepad1.left_trigger;
        double steer = gamepad1.left_stick_x;

        if (Math.abs(steer) < DEADZONE) steer = 0;

        boolean bothHeld = gas > TRIGGER_HELD && reverse > TRIGGER_HELD;
        boolean slowMode = gamepad1.right_bumper;

        String state;
        if (bothHeld) {
            // Both triggers: stop everything, steering included.
            drive.stop();
            state = "STOPPED (both triggers)";
        } else {
            double forward = gas - reverse;
            if (Math.abs(forward) < DEADZONE) forward = 0;

            drive.driveRobotCentric(forward, 0, steer, slowMode);

            if (forward > 0) state = "Forward";
            else if (forward < 0) state = "Reverse";
            else if (steer != 0) state = "Turning in place";
            else state = "Idle (braking)";
        }

        telemetry.addData("State", state);
        telemetry.addData("Gas / Reverse", "%.2f / %.2f", gas, reverse);
        telemetry.addData("Steer", "%.2f", steer);
        telemetry.addData("Slow mode", slowMode);
        telemetry.update();
    }

    @Override
    public void stop() {
        drive.stop();
    }
}
