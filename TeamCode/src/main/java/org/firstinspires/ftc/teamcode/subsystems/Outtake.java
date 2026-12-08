package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * Outtake: a turret that rotates to an angle, plus a motor that runs the
 * outtake itself.
 *
 * <p>Robot configuration needs two motors:
 * <ul>
 *   <li>{@code outTakeSpin} — turns the turret. Encoder must be plugged in;
 *       angle 0 is wherever the turret is when INIT is pressed.</li>
 *   <li>{@code outTakeMotor} — runs the outtake (power only, no encoder needed).</li>
 * </ul>
 *
 * <p>Every call returns immediately, so it's safe in an iterative OpMode's
 * {@code loop()}. Use {@link #isTurretBusy()} to know when the turret arrives.
 */
public class Outtake {

    // ---- Physical constants — check against the robot ----------------------

    /** Encoder ticks per output-shaft revolution. 537.7 = goBILDA 312 RPM. */
    public static double SPIN_MOTOR_TICKS_PER_REV = 537.7;

    /** Turret teeth / motor gear teeth (100-tooth turret driven by a 15-tooth gear). */
    public static double SPIN_GEAR_RATIO = 100.0 / 15.0;

    /** Power used by the turret's position controller. 0..1. */
    public static double SPIN_POWER = 0.5;

    /**
     * Power for the outtake motor when on. If it spins the wrong way, flip the
     * sign here.
     */
    public static double OUTTAKE_POWER = 1.0;

    // ------------------------------------------------------------------------

    private final DcMotorEx outTakeSpin;
    private final DcMotorEx outTakeMotor;

    public Outtake(HardwareMap hardwareMap) {
        outTakeSpin = hardwareMap.get(DcMotorEx.class, "outTakeSpin");
        outTakeSpin.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        outTakeSpin.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        // Target must be set before switching to RUN_TO_POSITION.
        outTakeSpin.setTargetPosition(0);
        outTakeSpin.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        outTakeSpin.setPower(0);

        outTakeMotor = hardwareMap.get(DcMotorEx.class, "outTakeMotor");
        outTakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // Plain power control. RUN_TO_POSITION with a target of 0 (what this
        // used to be) holds the motor still no matter what power is set.
        outTakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        outTakeMotor.setPower(0);
    }

    /** Encoder ticks per degree of turret rotation (~9.96 with the defaults). */
    public static double spinTicksPerDegree() {
        return SPIN_MOTOR_TICKS_PER_REV * SPIN_GEAR_RATIO / 360.0;
    }

    /** Rotate the turret to {@code degrees} from its INIT position, at {@link #SPIN_POWER}. */
    public void setTurretAngle(double degrees) {
        setTurretAngle(degrees, SPIN_POWER);
    }

    /** Rotate the turret to {@code degrees} from its INIT position. Returns immediately. */
    public void setTurretAngle(double degrees, double power) {
        outTakeSpin.setTargetPosition((int) Math.round(degrees * spinTicksPerDegree()));
        outTakeSpin.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        // RUN_TO_POSITION picks the direction itself; only the magnitude matters.
        outTakeSpin.setPower(Math.abs(power));
    }

    /** Current turret angle in degrees from its INIT position. */
    public double getTurretAngle() {
        return outTakeSpin.getCurrentPosition() / spinTicksPerDegree();
    }

    /** True while the turret is still moving to its last target. */
    public boolean isTurretBusy() {
        return outTakeSpin.isBusy();
    }

    /** Turn the outtake motor on ({@code true}) or off ({@code false}). */
    public void setOuttake(boolean on) {
        outTakeMotor.setPower(on ? OUTTAKE_POWER : 0.0);
    }

    /** Stop both motors. */
    public void stop() {
        outTakeMotor.setPower(0);
        outTakeSpin.setPower(0);
    }

    public void outputTelemetry(Telemetry telemetry) {
        telemetry.addData("Turret (deg)", "%.1f → %.1f",
                getTurretAngle(), outTakeSpin.getTargetPosition() / spinTicksPerDegree());
        telemetry.addData("Outtake power", "%.2f", outTakeMotor.getPower());
    }
}
