// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package first.robot;

import org.wpilib.drive.DifferentialDrive;
import org.wpilib.drivers.motor.PWMSparkMax;
import org.wpilib.driverstation.Gamepad;
import org.wpilib.framework.TimedRobot;
import org.wpilib.hardware.bus.CANPort;
import org.wpilib.system.Timer;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.hardware.Pigeon2;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.MotorAlignmentValue;

import org.wpilib.hardware.bus.*;

/**
 * The methods in this class are called automatically corresponding to each mode, as described in
 * the TimedRobot documentation. If you change the name of this class or the package after creating
 * this project, you must also update the manifest file in the resource directory.
 */
public class Robot extends TimedRobot {
  // Move to constants
  private static final int PIGEON2_kIMU_CAN_ID = 13;

  private final CANBus canDrive = new CANBus(CANPort.CAN_S1);
  private TalonFX leftDrive;
  private TalonFX rightDrive;
  private TalonFX leftFollower;
  private TalonFX rightFollower;

  // private final PWMSparkMax leftDrive = new PWMSparkMax(0);
  // private final PWMSparkMax rightDrive = new PWMSparkMax(1);
  private DifferentialDrive robotDrive;
  private final Gamepad controller = new Gamepad(0);
  private final Timer timer = new Timer();

  private Pigeon2 m_imu;

  /** Called once at the beginning of the robot program. */
  public Robot() {

  }

  /** This function is run once each time the robot enters autonomous mode. */
  @Override
  public void autonomousInit() {
    timer.restart();
  }

  /** This function is called periodically during autonomous. */
  @Override
  public void autonomousPeriodic() {
    // Drive for 2 seconds
    // if (timer.get() < 2.0) {
    //   // Drive forwards half velocity, make sure to turn input squaring off
    //   robotDrive.arcadeDrive(0.5, 0.0, false);
    // } else {
    //   robotDrive.arcadeDrive(0.0, 0.0, false); // stop robot
    // }
  }

  /** This function is called once each time the robot enters teleoperated mode. */
  @Override
  public void teleopInit() {
    leftDrive = new TalonFX(3, canDrive);
    rightDrive = new TalonFX(4, canDrive);
    leftFollower = new TalonFX(2, canDrive);
    rightFollower = new TalonFX(1, canDrive);

  // private final PWMSparkMax leftDrive = new PWMSparkMax(0);
  // private final PWMSparkMax rightDrive = new PWMSparkMax(1);
    robotDrive =
      new DifferentialDrive(leftDrive::setThrottle, rightDrive::setThrottle);

    // We need to invert one side of the drivetrain so that positive voltages
    // result in both sides moving forward. Depending on how your robot's
    // gearbox is constructed, you might have to invert the left side instead.
    // rightDrive.setInverted(true);
        // /* Configure Krakens */
    var leftConfiguration = new TalonFXConfiguration();
    var rightConfiguration = new TalonFXConfiguration();

    /* User can optionally change the configs or leave it alone to perform a factory default */
    leftConfiguration.MotorOutput.Inverted = InvertedValue.CounterClockwise_Positive;
    rightConfiguration.MotorOutput.Inverted = InvertedValue.Clockwise_Positive;

    leftDrive.getConfigurator().apply(leftConfiguration);
    rightDrive.getConfigurator().apply(rightConfiguration);
    leftFollower.getConfigurator().apply(leftConfiguration);
    rightFollower.getConfigurator().apply(rightConfiguration);

    /* Set up followers to follow leaders */
    leftFollower.setControl(new Follower(leftDrive.getDeviceID(), MotorAlignmentValue.Aligned));
    rightFollower.setControl(new Follower(rightDrive.getDeviceID(), MotorAlignmentValue.Aligned));
  
    leftDrive.setSafetyEnabled(true);
    rightDrive.setSafetyEnabled(true);

  }

  /** This function is called periodically during teleoperated mode. */
  @Override
  public void teleopPeriodic() {
    robotDrive.arcadeDrive(-controller.getLeftY(), -controller.getRightX());
  }

  /** This function is called once each time the robot enters utility mode. */
  @Override
  public void utilityInit() {
    m_imu = new Pigeon2(PIGEON2_kIMU_CAN_ID, canDrive);
// Test edit from phone
  }

  /** This function is called periodically during utility mode. */
  @Override
  public void utilityPeriodic() {}
}
