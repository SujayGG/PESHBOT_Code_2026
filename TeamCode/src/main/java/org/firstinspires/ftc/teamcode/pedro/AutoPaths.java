package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import java.util.Arrays;
import java.util.List;

/**
 * The autonomous route — the ONE file to replace with output from
 * ftc.peshcompsci.org. {@code opmodes/PedroAuto.java} runs whatever is here and
 * never needs editing for a new route.
 *
 * <p>Contract the OpMode relies on:
 * <ul>
 *   <li>{@link #START} — where the robot physically sits at INIT.</li>
 *   <li>{@link #build()} — the paths, in order. Each one starts where the
 *       previous one ended.</li>
 * </ul>
 *
 * <p><b>Pedro 3 syntax only.</b> Code written for Pedro 1/2 — {@code new
 * BezierLine(...)}, {@code follower.pathBuilder()}, {@code PathChain},
 * {@code setLinearHeadingInterpolation(...)} — does not exist in Pedro 3 and
 * will not compile. The Pedro 3 equivalents:
 *
 * <pre>
 *   Paths.line(a, b).linear(a, b)            straight, heading turns a → b
 *   Paths.curve(a, ctrl, b).linear(a, b)      Bézier, ctrl bends it (not visited)
 *   Paths.through(a, mid, b).linear(a, b)     smooth, passes through mid
 *   .tangent()  .constant(heading)  .facingPoint(pose)   other heading modes
 * </pre>
 *
 * <p>Units: inches, field is 144 × 144. Headings in degrees via {@link #FIELD}.
 */
public final class AutoPaths {

    private AutoPaths() {}

    /** Write headings in degrees; Pedro converts to radians internally. */
    public static final PoseFactory FIELD = PoseFactory.degrees();

    // ===================== REPLACE FROM HERE ... ============================

    // Route from ftc.peshcompsci.org (Ahmad, 2026-12-03). Each path starts
    // where the previous one ended.
    //
    // CHECK BEFORE RUNNING: every point below has its center 7-9" from a wall
    // (field is 144 x 144). With .tangent() the robot can arrive sideways, so
    // if half the robot's length OR width is more than that, it will scrape
    // or hit the wall — pull those points in toward the middle of the field.

    public static final Pose START = FIELD.of(56, 8, 90);

    public static final Pose POINT1 = FIELD.of(71.5907, 7.7789, 0);
    public static final Pose POINT2 = FIELD.of(71.1314, 135.5795, 90);
    public static final Pose POINT3 = FIELD.of(85.0401, 135.1848, 180);
    public static final Pose POINT4 = FIELD.of(136.8491, 39.5246, 180);

    public static List<Path> build() {
        // .tangent(): the robot faces the direction it is driving, so the
        // headings in the poses above are not used.
        return Arrays.asList(
                Paths.line(START, POINT1).tangent(),   // path 0
                Paths.line(POINT1, POINT2).tangent(),   // path 1
                Paths.line(POINT2, POINT3).tangent(),   // path 2
                Paths.line(POINT3, POINT4).tangent()    // path 3
        );
    }

    // ===================== ... TO HERE ======================================
}
