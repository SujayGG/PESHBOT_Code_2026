package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

/**
 * Subsystem hardware wrapper for the Turret mechanisms.
 *
 * <h2>Robot Hardware Configuration Required:</h2>
 * <ul>
 *   <li><b>{@code turretShoot}</b> (DcMotorEx, Expansion Hub Motor Port 2): Motor that turns on to shoot.</li>
 *   <li><b>{@code turretTurn}</b> (DcMotorEx, Expansion Hub Motor Port 1): Motor that rotates the turret assembly.</li>
 * </ul>
 */
public class Turret {

    /** Default power when full shooting is enabled. 0.0 to 1.0. */
    public static double DEFAULT_SHOOTER_POWER = 1.0;

    /** Power multiplier scaling factor for turret turning for smooth manual control. */
    public static double TURN_POWER_SCALE = 0.6;

    /**
     * Encoder ticks per shooter-motor revolution, used only to convert ticks/sec to RPM.
     * 28 = bare goBILDA 5000-series / REV HD Hex 6000 RPM motor. CHANGE to match your motor.
     */
    public static double SHOOTER_TICKS_PER_REV = 28.0;

    private final DcMotorEx turretShoot;
    private final DcMotorEx turretTurn;

    public Turret(HardwareMap hardwareMap) {
        // Hardware Map configuration name: "turretShoot" (Expansion Hub Port 2)
        turretShoot = hardwareMap.get(DcMotorEx.class, "turretShoot");
        turretShoot.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        turretShoot.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretShoot.setPower(0);

        // Hardware Map configuration name: "turretTurn" (Expansion Hub Port 1)
        turretTurn = hardwareMap.get(DcMotorEx.class, "turretTurn");
        turretTurn.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turretTurn.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretTurn.setPower(0);
    }

    /**
     * Set the shooter motor power directly (0.0 to 1.0).
     *
     * @param power Power to set for the shooting motor.
     */
    public void setShooterPower(double power) {
        turretShoot.setPower(Math.max(-1.0, Math.min(1.0, power)));
    }

    /**
     * Turn the shooting motor on at default full power (true) or off (false).
     *
     * @param on true to start shooting, false to stop.
     */
    public void setShooterOn(boolean on) {
        setShooterPower(on ? DEFAULT_SHOOTER_POWER : 0.0);
    }

    /** Stops the shooter motor immediately. */
    public void stopShooter() {
        turretShoot.setPower(0);
    }

    /**
     * Set the power for turning the turret (-1.0 to 1.0).
     * Positive power turns clockwise / right, negative power turns counter-clockwise / left.
     *
     * @param power Power for turret rotation.
     */
    public void setTurnPower(double power) {
        turretTurn.setPower(Math.max(-1.0, Math.min(1.0, power * TURN_POWER_SCALE)));
    }

    /** Stops the turret rotation motor immediately. */
    public void stopTurn() {
        turretTurn.setPower(0);
    }

    /** Stops both shooter and turret rotation motors. */
    public void stop() {
        stopShooter();
        stopTurn();
    }

    /** Returns the current power setting of the shooter motor. */
    public double getShooterPower() {
        return turretShoot.getPower();
    }

    /** Returns the current power setting of the turret turning motor. */
    public double getTurnPower() {
        return turretTurn.getPower();
    }

    /**
     * Outputs turret telemetry information to the Driver Station screen.
     *
     * @param telemetry Driver Station telemetry instance.
     */
    /** Turret rotation encoder position in ticks (0 = position at robot init; not reset). */
    public int getTurnPosition() {
        return turretTurn.getCurrentPosition();
    }

    /** Shooter encoder position in ticks. */
    public int getShooterPosition() {
        return turretShoot.getCurrentPosition();
    }

    /** Shooter speed in encoder ticks per second. */
    public double getShooterTicksPerSec() {
        return turretShoot.getVelocity();
    }

    /** Shooter speed in RPM, based on {@link #SHOOTER_TICKS_PER_REV}. */
    public double getShooterRpm() {
        return turretShoot.getVelocity() * 60.0 / SHOOTER_TICKS_PER_REV;
    }

    public void outputTelemetry(Telemetry telemetry) {
        double shootVel = turretShoot.getVelocity();
        telemetry.addData("--- Turret ---", "");
        telemetry.addData("Shooter power", "%.2f (%s)",
                turretShoot.getPower(), turretShoot.getPower() > 0.01 ? "SHOOTING" : "OFF");
        telemetry.addData("Shooter speed", "%.0f ticks/s | %.0f RPM", shootVel, getShooterRpm());
        telemetry.addData("Shooter encoder (ticks)", turretShoot.getCurrentPosition());
        telemetry.addData("Shooter current (A)", "%.2f", turretShoot.getCurrent(CurrentUnit.AMPS));
        telemetry.addData("Turn power", "%.2f", turretTurn.getPower());
        telemetry.addData("Turn encoder (ticks)", turretTurn.getCurrentPosition());
        telemetry.addData("Turn speed (ticks/s)", "%.0f", turretTurn.getVelocity());
        telemetry.addData("Turn current (A)", "%.2f", turretTurn.getCurrent(CurrentUnit.AMPS));
    }
}
