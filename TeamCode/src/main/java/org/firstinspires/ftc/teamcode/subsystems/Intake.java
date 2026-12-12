package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

/**
 * Intake motor wrapper.
 *
 * <p>Robot config: {@code intake} (DcMotorEx, Expansion Hub Motor Port 3).
 * If it spins the wrong way, flip {@link #REVERSED}.
 */
public class Intake {

    /** Flip if positive power ejects instead of intakes. */
    public static boolean REVERSED = false;

    private final DcMotorEx intake;

    public Intake(HardwareMap hardwareMap) {
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        intake.setDirection(REVERSED ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setPower(0);
    }

    /** Positive = intake in, negative = out. Clamped to -1..1. */
    public void setPower(double power) {
        intake.setPower(Math.max(-1.0, Math.min(1.0, power)));
    }

    public void stop() {
        intake.setPower(0);
    }

    public void outputTelemetry(Telemetry telemetry) {
        double p = intake.getPower();
        telemetry.addData("--- Intake ---", "");
        telemetry.addData("Intake power", "%.2f (%s)", p, p > 0.01 ? "IN" : (p < -0.01 ? "OUT" : "OFF"));
        telemetry.addData("Intake speed (ticks/s)", "%.0f", intake.getVelocity());
        telemetry.addData("Intake current (A)", "%.2f", intake.getCurrent(CurrentUnit.AMPS));
    }
}
