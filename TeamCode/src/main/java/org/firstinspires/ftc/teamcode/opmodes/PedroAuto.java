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
        

        //BLUE Far Configuration
        private final Pose start = poseFactory.of(133.0679, 131.8517, 180);
        private final Pose startToShoot = poseFactory.of(82.7336, 132.2827, 270);
        private final Pose shootToIntermediateStart = poseFactory.of(82.7336, 132.2827, 180);
        private final Pose shootToIntermediate = poseFactory.of(120.9284, 105.3088, 270);
        private final Pose intermediateToParkStart = poseFactory.of(120.9284, 105.3088, 270);
        private final Pose intermediateToPark = poseFactory.of(132.6678, 34.5409, 270);

        //BLUE Close Configuration
        private final Pose start = poseFactory.of(140.7956, 75.8782, 180);
        private final Pose startToIntermediate = poseFactory.of(81.4804, 17.4118, 90);
        private final Pose intermediateToShootStart = poseFactory.of(81.4804, 17.4118, 90);
        private final Pose intermediateToShoot = poseFactory.of(82.1132, 8.6565, 90);
        private final Pose shootToIntermediateStart = poseFactory.of(82.1132, 8.6565, 90);
        private final Pose shootToIntermediate = poseFactory.of(83.3868, 33.4922, 90);
        private final Pose intermediateToPark = poseFactory.of(135.541, 35.4472, -177.8533);

        

        //For loop to concatenate all objects
        /*
        List<Pose> autonBF = new ArrayList<>(List.of(
            start, startToShoot, shootToIntermediate, intermediateToParkStart, intermediateToPark
        ));
        for (int i = 0; i < autonB1.size() - 1; i++) {
            route.add(Paths.line(autonBF.get(i), autonBF.get(i + 1)).tangent());
        }
        */

        //Old Method
        //Go to shoot position
        route.add(Paths.line(start, startToShoot).tangent());
        //Shoot here

        //Going to Park
        route.add(Paths.line(startToShoot, shootToIntermediateStart).tangent());
        route.add(Paths.line(shootToIntermediate, intermediateToParkStart).tangent());
        route.add(Paths.line(intermediateToParkStart, intermediateToPark).tangent());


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