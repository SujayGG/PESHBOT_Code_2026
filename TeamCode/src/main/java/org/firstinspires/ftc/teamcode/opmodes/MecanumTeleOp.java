package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.follower.Follower;
import com.pedropathing.paths.Path;


@TeleOp(name = "Mecanum TeleOp", group = "Competition")
public class MecanumTeleOp extends LinearOpMode {
    private Follower follower;
    

    @Override
    public void runOpMode() {
        // 2. Initialize inside runOpMode() using lowercase 'hardwareMap'
        follower = Constants.create(hardwareMap);

        // Or, if your MecanumDrive subsystem already sets up all 4 wheels:
        // drive = new MecanumDrive(hardwareMap);

        waitForStart();

        while (opModeIsActive()) {
            double forward = -gamepad1.left_stick_y; //Pushing it forward 
            double lateral = gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            //Padding for worn out controller sticks
            if (Math.abs(forward) < 0.05) forward = 0;
            if (Math.abs(strafe) < 0.05) lateral = 0;
            if (Math.abs(turn) < 0.05) turn = 0;

            ManualDrive.driveOrHold(
            follower,
            forward,
            lateral,
            turn
            );
            follower.update();

            //Get current location
            Pose robotPose = follower.pose();
            telemetry.addData("Robot X", robotPose.x());
            telemetry.addData("Robot Y", robotPose.y());
            telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading())); 
        }
    }
}
