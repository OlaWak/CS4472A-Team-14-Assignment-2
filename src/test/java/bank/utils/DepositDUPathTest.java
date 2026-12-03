package bank.utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;


/**
 * White Box Tests for Deposits
 * Each test is correspond to a DU-Path (DP1-DP8)
 * Expected rate comes from the Assignment 2 deposit specification.
 */

public class DepositDUPathTest{

    private static final double DELTA = 0.00001;

    private FeesCalculator calculator;

    @BeforeEach 
    void setup() {
        calculator = new FeesCalculator();
    }

    @Test
    void d1studentHighAmounttHighBalance(){
        // student, amount > 100 balance >1000
        // D1: amount: 150, balance: 2000, rate: 0.01
        // Expected interest fee = 150 * 0.01 = 1.50
        double fee = calculator.calculateDepositInterest(150, 2000, true);
        assertEquals(150*0.01, fee, DELTA);

    }

    @Test
    void d2tudentHighAmountLowBalance(){
        // student, amount > 100 balance <=1000
        // D2: amount: 150, balance: 900, rate: 0.005
        // Expected interest fee = 150 * 0.005 = 0.75
        double fee = calculator.calculateDepositInterest(150, 900, true);
        assertEquals(150*0.005, fee, DELTA);
    }

    @Test
    void d3studentLowAmountHighBalance(){
        // student, amount <= 100, balance > 5000
        // D3: amount: 50 , balance: 6000 , rate: 0.005
        // Expected interest fee = 50 * 0.005 = 0.25
        double fee = calculator.calculateDepositInterest(50, 6000, true);
        assertEquals(50*0.005, fee, DELTA);
    }

    @Test
    void d4studentLowAmountLowBalance(){
        // student, amount <= 100,  balance <= 5000
        // D4: amount: 50, balance: 4500 , rate: 0.0
        // Expected interest fee = 50 * 0.0 = 0.0
        double fee = calculator.calculateDepositInterest(50, 4500, true);
        assertEquals(50*0, fee, DELTA);
    }

    @Test
    void d5NonStudentHighAmountHighBalance(){
        // non student, amount >500, balance > 5000
        // D5: amount: 600, balance: 6000, rate: 0.01
        // Expected interest fee = 600 * 0.01 = 6.00
        double fee = calculator.calculateDepositInterest(600, 6000,false);
        assertEquals(600*0.01, fee, DELTA);
    }

    @Test 
    void d6NonStudentHighAmountLowBalance(){
        // non student, amount > 500, balance <= 5000
        // D6: amount: 600, balance: 2000, rate = 0.005
        // Expected interest fee = 600 * 0.005 = 3.00
        double fee = calculator.calculateDepositInterest(600, 2000, false);
        assertEquals(600*0.005, fee, DELTA);
    }

    @Test 
    void d7NonStudentLowAmountHighBalance(){
        // non student, amount <= 500, balance > 10000
        // D7: amount: 200, balance: 12000, rate = 0.005
        // Expected interest fee = 200 * 0.005 = 1.0
        double fee = calculator.calculateDepositInterest(200, 12000, false);
        assertEquals(200*0.005, fee, DELTA);
    }

    @Test 
    void d8NonStudentLowAmountLowBalance(){
        // non student, amount <= 500, balance <= 10000
        // D8: amount: 200, balance: 8000, rate = 0.0
        // Expected interest fee = 200 * 0.0 = 0.0
        double fee = calculator.calculateDepositInterest(200, 8000, false);
        assertEquals(200*0.0, fee, DELTA);
    }


}
