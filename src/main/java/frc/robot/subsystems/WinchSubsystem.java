package frc.robot.subsystems;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.CANrangeConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfigurator;
import com.ctre.phoenix6.hardware.CANrange;
import com.ctre.phoenix6.hardware.TalonFX;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class WinchSubsystem extends SubsystemBase {

  public WinchStates currentState;
  public WinchStates wantedState;

  private CANBus krakenbus = new CANBus("krakenbus");

  private TalonFX testmotor = new TalonFX(1, krakenbus);
  private CANrange testRange = new CANrange(3, krakenbus);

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
    switch (currentState) {
      case EXTENDING:
        testmotor.set(-0.1);
        if (testRange.getDistance().getValueAsDouble() < 0.75) {
          wantedState = WinchStates.IDLE;
        }
        break;
      case PULLING:
        testmotor.set(0.1);
        if (testRange.getDistance().getValueAsDouble() > 0.25) {
          wantedState = WinchStates.IDLE;
        }
        break;
      case IDLE:
        testmotor.stopMotor();
        if (testRange.getDistance().getValueAsDouble() < 0.25) {
          wantedState = WinchStates.PULLING;
        } else if (testRange.getDistance().getValueAsDouble() > 0.75) {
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
    }
  }

  public void log() {

  }

  @Override
  public void simulationPeriodic() {
    // This method will be called once per scheduler run during simulation
  }
}
