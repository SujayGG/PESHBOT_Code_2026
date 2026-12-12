package org.firstinspires.ftc.teamcode.opmodes;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.follower.Follower;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import java.util.ArrayList;
import java.util.List;

import java.util.ArrayList;
import java.util.List;

/*Outtake motor*/


@Autonomous(name = "Pedro Auto", group = "Competition")
public class PedroAuto extends OpMode {

    private Follower follower;
    private List<Path> route;
    private int current = 0;
    private boolean finished = false;
    private DcMotorEx outTakeSpin;
    private DcMotorEx outTakeMotor;

    // Define your robot's starting position using the API
    private final Pose start = PoseFactory.degrees().of(56.8132, 15.7256, 90);

    @Override
    public void init() {


        /*Initialize spin and outtake motor*/
        outTakeSpin = hardwareMap.get(DcMotorEx.class, "outTakeSpin");
        outTakeSpin.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        outTakeSpin.setTargetPosition(0);
        outTakeSpin.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        outTakeSpin.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        outTakeMotor = hardwareMap.get(DcMotorEx.class, "outTakeMotor");
        outTakeMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        // Shooter is a flywheel: run on raw power. (RUN_TO_POSITION with target 0 would never spin it.)
        outTakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        outTakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);


        follower = Constants.create(hardwareMap);

        // Build the route directly inside init()
        route = new ArrayList<>();
        PoseFactory poseFactory = PoseFactory.degrees();
        //Check Downloads to edit the path
        final Pose start = poseFactory.of(56, 8, 90);
        final Pose path1 = poseFactory.of(71.5907, 7.7789, 0);
        final Pose point2Start = poseFactory.of(71.5907, 7.7789, 0);
        final Pose point2 = poseFactory.of(71.1314, 135.5795, 90);
        final Pose point3Start = poseFactory.of(71.1314, 135.5795, 90);
        final Pose point3 = poseFactory.of(85.0401, 135.1848, 180);
        final Pose point4Start = poseFactory.of(85.0401, 135.1848, 180);
        final Pose point4 = poseFactory.of(136.8491, 39.5246, 180);

        //Pose List
        // Initialize and populate poseList
        List<Pose> poseList = new ArrayList<>(List.of(
            start,
            path1,
            point2Start,
            point2,
            point3Start,
            point3,
            point4Start,
            point4
        ));

        //For loop to concatenate all objects
        for (int i = 0; i < poseList.size() - 1; i++) {
            route.add(Paths.line(poseList.get(i), poseList.get(i + 1)).tangent());
        }

        //Old Method
        /* 
        route.add(Paths.line(start, path1).tangent());
        route.add(Paths.line(path1, point2Start).tangent());
        route.add(Paths.line(point2Start, point2).tangent());
        route.add(Paths.line(point2, point3Start).tangent());
        route.add(Paths.line(point3Start, point3).tangent());
        route.add(Paths.line(point3, point4Start).tangent());
        route.add(Paths.line(point4Start, point4).tangent());
        */


        // Set the robot's starting pose on the follower
        follower.setPose(start);

        telemetry.addData("Route", "%d paths loaded", route.size());
        telemetry.addData("Start", start);
        telemetry.addLine("Place the robot exactly on its start mark.");
        telemetry.update();
    }

    @Override
    public void start() {
        if (route.isEmpty()) {
            finished = true;
            return;
        }
        follower.follow(route.get(0));
    }

    @Override
    public void loop() {
        follower.update();  // reads odometry, drives the motors

        if (!finished && !follower.isBusy()) {
            onArrived(current);
            current++;
            if (current < route.size()) {
                follower.follow(route.get(current));
            } else {
                finished = true;
            }
        }

        telemetry.addData("Path", finished ? "done" : (current + 1) + " / " + route.size());
        telemetry.addData("Progress", "%.0f%%", follower.completion() * 100);
        com.pedropathing.math.Pose pose = follower.pose();
        com.pedropathing.math.Velocity vel = follower.velocity();
        telemetry.addData("Pose x/y (in)", "%.1f / %.1f", pose.x(), pose.y());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(pose.heading()));
        telemetry.addData("Robot speed (in/s)", "%.1f (vx %.1f, vy %.1f)",
                Math.hypot(vel.vx, vel.vy), vel.vx, vel.vy);
        telemetry.addData("Distance to end (in)", "%.1f", follower.distanceToEndpoint());
        telemetry.addData("Spin (outTakeSpin)", "pos %d -> target %d | %.0f ticks/s",
                outTakeSpin.getCurrentPosition(), outTakeSpin.getTargetPosition(), outTakeSpin.getVelocity());
        telemetry.addData("Shooter (outTakeMotor)", "pwr %.2f | pos %d | %.0f ticks/s",
                outTakeMotor.getPower(), outTakeMotor.getCurrentPosition(), outTakeMotor.getVelocity());
        telemetry.update();
    }

    @Override
    public void stop() {
        follower.stop();
    }

    public void spinOutTake(double angle, double power){
        final double ticksSpinOutTake = 537.7;
        final double spinGearRatio = (100.0 / 15.0); // Ratio from driven gear to drive gear (100t / 15t)
        final double spinTicksPerDegree = (ticksSpinOutTake * spinGearRatio);

        int ticksRequired = (int)Math.round(angle * spinTicksPerDegree);
        outTakeSpin.setTargetPosition(ticksRequired);
        outTakeSpin.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        outTakeSpin.setPower(power);
    }

    public void outTake(boolean state){
        if(state == false){
            outTakeMotor.setPower(0);
        }
        else{
            outTakeMotor.setPower(1); //Choose between 1 or -1 based
        }
    }


    /**
     * Called once when path {@code index} (0-based) finishes. Put mechanism
     * actions here — but keep them non-blocking: start the action and return.
     */
    private void onArrived(int index) {
        switch (index) {
            case 0:
                // e.g. if path 0 finishes
                break;
            case 1:
                // e.g. if path 1 finishes
                break;
            default:
                break;
        }
    }
}