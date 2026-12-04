package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.drivetrain.Drivetrain;
import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Localizer;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.Encoder;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.revhub.localizers.RevHubIMU;
import com.pedropathing.revhub.localizers.ThreeWheelIMUConfig;
import com.pedropathing.revhub.localizers.ThreeWheelIMULocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.util.DriveConstants;

/**
 * Pedro Pathing 3 configuration for this robot.
 *
 * <p>Fill this in by running the autotuners, in order, from the tuning web page
 * at <b>http://192.168.43.1:10158</b> (Control Hub Wi-Fi). Each tuner ends by
 * printing a finished Java block — paste it over the matching field below.
 *
 * <ol>
 *   <li><b>Mecanum Tuner</b> → {@link #drivetrainConfig}</li>
 *   <li>Your localizer's tuner (see {@link #ODOMETRY}) →
 *       {@link #localizerConfig} (Pinpoint) or {@link #threeWheelIMUConfig}</li>
 *   <li><b>Foresight Tuner</b> → {@link #foresightConfig}</li>
 *   <li><b>Tests</b> → confirm it all works before writing autonomous</li>
 * </ol>
 *
 * <p>Full walkthrough: docs/guides/03-pedro-setup-and-autotune.md
 */
public class Constants {

    // ------------------------------------------------------------------------
    // STEP 1 — Drivetrain. Replace with Mecanum Tuner output.
    //
    // Starts from util/DriveConstants so the Pedro code and the plain-SDK
    // MecanumTeleOp agree about motor names and directions. The tuner verifies
    // the directions properly; if it disagrees, fix DriveConstants too, or the
    // two drive codes will fight each other.
    // ------------------------------------------------------------------------
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("frontLeft");
        c.frontRightName.set("frontRight");
        c.backLeftName.set("backLeft");
        c.backRightName.set("backRight");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    // ------------------------------------------------------------------------
    // STEP 2 — Localizer. Pick ONE with ODOMETRY, then run its tuner.
    //
    //   PINPOINT         goBILDA Pinpoint board        → Pinpoint Tuner
    //   THREE_WHEEL_IMU  3 odometry pods + Hub IMU     → Three Wheel + IMU Tuner
    //
    // Other localizers (OTOS, two-wheel, three-wheel without IMU, OctoQuad)
    // follow the same pattern: add a value here, a config below, and a case in
    // localizer().
    // ------------------------------------------------------------------------
    public enum Odometry { PINPOINT, THREE_WHEEL_IMU }

    /** Which localizer the Follower, Foresight Tuner and Tests use. */
    public static Odometry ODOMETRY = Odometry.THREE_WHEEL_IMU;

    // PINPOINT — values below are PLACEHOLDERS, not measurements. Replace with
    // Pinpoint Tuner output.
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");  // must match the robot configuration
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(0.0);
        c.yPodOffset.set(0.0);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    // THREE_WHEEL_IMU — null until tuned. Paste the Three Wheel + IMU Tuner
    // output over `null`, then:
    //   1. rename the pasted `localizerConfig` to `threeWheelIMUConfig`
    //      (the tuner always prints that name; ours is separate so a Pinpoint
    //      config can live alongside it), and
    //   2. import what it uses: Encoder, RevHubIMU (com.pedropathing.revhub.
    //      localizers) and RevHubOrientationOnRobot (com.qualcomm.hardware.rev)
    //      — Alt+Enter on each red name.
    public static ThreeWheelIMUConfig threeWheelIMUConfig = new ThreeWheelIMUConfig(c -> {
        c.leftEncoderName.set("backLeft");
        c.rightEncoderName.set("backRight");
        c.strafeEncoderName.set("frontRight");
        c.imuName.set("imu");
        c.imu.set(new RevHubIMU(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
        )));
        c.leftPodY.set(0.7525681550863769);
        c.rightPodY.set(-1.065799225041247);
        c.strafePodX.set(2.3432569331541473E-4);
        c.forwardTicksToInches.set(0.0018256853956331923);
        c.strafeTicksToInches.set(5.664955852681442);
        c.turnTicksToRadians.set(0.0014723117533340837);
        c.leftEncoderDirection.set(Encoder.FORWARD);
        c.rightEncoderDirection.set(Encoder.FORWARD);
        c.strafeEncoderDirection.set(Encoder.FORWARD);
    });
    // STEP 3 — Path follower. Replace `null` with Foresight Tuner output.
    //
    // Deliberately null until tuned. Every field is a physical measurement of
    // this robot — top speed, how far it coasts, how hard it can brake — so
    // there is no safe default. Copying another team's numbers (including the
    // ones in Pedro's own example) gives a robot that overshoots into walls.
    //
    // The tuner prints a block starting:
    //     public static ForesightConfig foresightConfig = new ForesightConfig(
    // Paste the whole thing over the line below and add the imports it needs
    // (Controller, Matrix, Vector2D — Android Studio's Alt+Enter will offer them).
    // ------------------------------------------------------------------------

    //NOT TUNED!!! Tune before using - these are baseline values
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3);
                Controller secondaryTranslationalForward = Controller.proportional(0.1);
                Controller primaryTranslationalLateral = Controller.proportional(0.3);
                Controller secondaryTranslationalLateral = Controller.proportional(0.1);
                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));
                c.coast.set(Controller.proportionalFeedforward(0.010978350889324107));
                c.brake.set(Controller.proportionalFeedforward(0.008731598255925491));
                c.headingFeedback.set(Controller.proportional(5.258721785960744));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05642143125655298, 0.0063829525363003695));
                c.linearBrakeCoefficients.set(Matrix.diag(0.10605894992901523, 0.08719146175596092));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0014663966976606565, 0.0013837064502458813));
                c.maxAchievableForwardVelocity.set(72.72923108818539);
                c.maxAchievableStrafeVelocity.set(52.34323936525474);
                c.naturalForwardDeceleration.set(85.01144677379789);
                c.naturalStrafeDeceleration.set(104.49787535782846);
    });

    // ------------------------------------------------------------------------
    // Factories. The tuners and every Pedro OpMode build hardware through
    // these, so changing localizer type is a one-line edit here.
    // ------------------------------------------------------------------------

    public static Localizer localizer(HardwareMap h) {
        switch (ODOMETRY) {
            case THREE_WHEEL_IMU:
                if (threeWheelIMUConfig == null) {
                    throw new IllegalStateException(
                            "The Three Wheel + IMU localizer isn't tuned yet: run that tuner at "
                            + "http://192.168.43.1:10158, paste its output into pedro/Constants.java "
                            + "(threeWheelIMUConfig), and redeploy. Using a Pinpoint instead? Set "
                            + "ODOMETRY = Odometry.PINPOINT.");
                }
                return new ThreeWheelIMULocalizer(h, threeWheelIMUConfig);
            case PINPOINT:
            default:
                return new PinpointLocalizer(h, localizerConfig);
        }
    }

    public static Drivetrain drivetrain(HardwareMap h) {
        return new Mecanum(h, drivetrainConfig);
    }

    /** @return true once the Foresight Tuner output has been pasted in. */
    public static boolean isFullyTuned() {
        return foresightConfig != null;
    }

    /**
     * Builds the Follower every Pedro OpMode uses. Argument order is
     * (Localizer, Drivetrain, Algorithm) — verified against the v3.0.1 source.
     *
     * @throws IllegalStateException before the Foresight Tuner has been run,
     *         so an untuned robot fails loudly on INIT instead of driving off.
     */
    public static Follower create(HardwareMap h) {
        if (!isFullyTuned()) {
            throw new IllegalStateException(
                    "Pedro isn't tuned yet: run the Foresight Tuner at "
                    + "http://192.168.43.1:10158 and paste its output into "
                    + "pedro/Constants.java (foresightConfig).");
        }
        return new Follower(localizer(h), drivetrain(h), new Foresight(foresightConfig));
    }

    private static DcMotorSimple.Direction direction(boolean reversed) {
        return reversed ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD;
    }
}
