package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive;

/**
 * One-stick, trigger-throttle TeleOp (car-style).
 *
 * <ul>
 *   <li><b>Left stick X</b> – steers (turns the robot left/right while driving).</li>
 *   <li><b>Right trigger</b> – forward; harder pull = faster.</li>
 *   <li><b>Left trigger</b> – backward / brake; harder pull = faster reverse.</li>
 *   <li><b>Both triggers held</b> – full stop.</li>
 * </ul>
 *
 * Uses robot-centric driving; wheel names/directions come from
 * {@link org.firstinspires.ftc.teamcode.util.DriveConstants}.
 */
@TeleOp(name = "Trigger Drive TeleOp", group = "Competition")
public class TriggerDriveTeleOp extends OpMode {

    /** A trigger counts as "held" past this pull. */
    private static final double TRIGGER_PRESSED = 0.1;
    private static final double STICK_DEADZONE = 0.05;

    private MecanumDrive drive;

    @Override
    public void init() {
        drive = new MecanumDrive(hardwareMap);
        telemetry.addLine("RT = forward, LT = back/brake, both = stop, left stick = steer");
        telemetry.update();
    }

    @Override
    public void loop() {
        double rt = gamepad1.right_trigger;
        double lt = gamepad1.left_trigger;

        double steer = gamepad1.left_stick_x;
        if (Math.abs(steer) < STICK_DEADZONE) steer = 0;

        boolean bothHeld = rt > TRIGGER_PRESSED && lt > TRIGGER_PRESSED;

        double throttle;
        if (bothHeld) {
            throttle = 0;
            steer = 0;
            drive.stop();
        } else {
            throttle = rt - lt; // +forward, -backward
            drive.driveRobotCentric(throttle, 0, steer, false);
        }

        telemetry.addData("Throttle", "%.2f", throttle);
        telemetry.addData("Steer", "%.2f", steer);
        telemetry.addData("State", bothHeld ? "STOPPED" : (throttle > 0 ? "FORWARD" : throttle < 0 ? "BACKWARD" : "idle"));
        telemetry.update();
    }

    @Override
    public void stop() {
        drive.stop();
    }
}
