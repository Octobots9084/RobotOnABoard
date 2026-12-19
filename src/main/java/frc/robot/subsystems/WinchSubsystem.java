package frc.robot.subsystems;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.CANrangeConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfigurator;
import com.ctre.phoenix6.hardware.CANrange;
import com.ctre.phoenix6.hardware.TalonFX;
import com.fasterxml.jackson.core.util.Separators.Spacing;

import java.util.ArrayList;

import edu.wpi.first.hal.SPIJNI;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class WinchSubsystem extends SubsystemBase {

  public WinchStates currentState;
  public WinchStates wantedState;
  public int timer = 0;

  private CANBus krakenbus = new CANBus("krakenbus");

  private TalonFX testmotor = new TalonFX(1, krakenbus);
  private CANrange testRange = new CANrange(3, krakenbus);
  ArrayList<Double> lastDistances = new ArrayList<Double>();

  /** Creates a new ExampleSubsystem. */
  private WinchSubsystem() {
    CANrangeConfiguration canrangeConfig = new CANrangeConfiguration();
    canrangeConfig.ProximityParams.ProximityThreshold = 1;

    TalonFXConfiguration talonfxconfig = new TalonFXConfiguration();
    talonfxconfig.CurrentLimits.StatorCurrentLimit = 10;
  }

  private static WinchSubsystem instance;

  public static WinchSubsystem getInstance() {
    if (instance == null) {
      instance = new WinchSubsystem();
    }
    return instance;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    log();
    handleStateTransitions();
    applyStates();
  }

  public void applyStates() {
    double distance = testRange.getDistance().getValueAsDouble();
    lastDistances.add(distance);
    if (lastDistances.size() > 20) {
      lastDistances.remove(0);
    }
    boolean tweaking = tweaking(lastDistances);
    SmartDashboard.putBoolean("tweaking", tweaking);
    makeItGoSpin();
    switch (currentState) {
      case EXTENDING:
        if (distance < 0.6 || tweaking) {
          wantedState = WinchStates.IDLE;
        } else {
          testmotor.set(Math.min(0.3, (distance - 0.6) / 2));
        }
        break;
      case PULLING:
        if (distance > 0.4 || tweaking) {
          wantedState = WinchStates.IDLE;
        } else {
          testmotor.set(0 - (0.4 - distance) / 2);
        }
        break;
      case IDLE:
        testmotor.stopMotor();
        if (distance < 0.4) {
          wantedState = WinchStates.PULLING;
        } else if (distance > 0.4) {
          wantedState = WinchStates.EXTENDING;
        }
        break;
    }
  }

  public void handleStateTransitions() {
    switch (wantedState) {
      case EXTENDING:
        currentState = WinchStates.EXTENDING;
        break;
      case PULLING:
        currentState = WinchStates.PULLING;
        break;
      case IDLE:
        currentState = WinchStates.IDLE;
        break;
       case SPIN:
        currentState = WinchStates.SPIN;
        break;  
    }
  }

  private static boolean tweaking (ArrayList<Double> distances) {
    ArrayList<Double> change = new ArrayList<Double>();
    for (int i = 1; i < distances.size(); i++) {
      change.add(distances.get(i) - distances.get(i - 1));
    }
    ArrayList<Double> secondDeriviative = new ArrayList<Double>();
    for (int i = 1; i < change.size(); i++) {
      secondDeriviative.add(change.get(i) - change.get(i - 1));
    }
    double totalChange = 0;
    for (Double d : secondDeriviative) {
      totalChange += Math.abs(d);
    }
    SmartDashboard.putNumber("total change", totalChange);
    return totalChange > 7;
  }

  public void log() {
    SmartDashboard.putNumber("velocity", testmotor.getVelocity().getValueAsDouble());
    SmartDashboard.putNumber("distance", testRange.getDistance().getValueAsDouble());
  }

  @Override
  public void simulationPeriodic() {
    // This method will be called once per scheduler run during simulation
  }

  public void makeItGoSpin() {
    if(currentState == WinchStates.IDLE && testmotor.getRotorVelocity().getValueAsDouble() > 0) {
        wantedState = WinchStates.SPIN;
    } else if (currentState == WinchStates.SPIN) {
      testmotor.set(0.1);
        timer++;
        if (timer > 100) {
          wantedState = WinchStates.IDLE;
        }
      }
  }
}
