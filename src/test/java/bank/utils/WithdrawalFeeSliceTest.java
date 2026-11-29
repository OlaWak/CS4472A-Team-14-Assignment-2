package bank.utils;

import java.util.Calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Statement coverage of the withdrawal fee slice for FinalUse(fee).
 */
class WithdrawalFeeSliceTest {

	private final FeesCalculator calculator = new FeesCalculator();

	// W1: student weekend; feePercentage = 0.0 (line 13).
	@Test
	void w1StudentWeekend() {
		double actual = calculator.calculateWithdrawalFee(370.00, 1750.00, true, Calendar.SATURDAY);
		assertEquals(0.0, actual, 1e-9);
	}

	// W2: student weekday; feePercentage = 0.001.
	@Test
	void w2StudentWeekday() {
		double actual = calculator.calculateWithdrawalFee(370.00, 1750.00, true, Calendar.TUESDAY);
		assertEquals(0.37, actual, 1e-9);
	}

	// W3: non-student, balance below 1000; feePercentage = 0.002.
	@Test
	void w3NonStudentLowBalance() {
		double actual = calculator.calculateWithdrawalFee(370.00, 800.00, false, Calendar.TUESDAY);
		assertEquals(0.74, actual, 1e-9);
	}

	// W4: non-student, balance between 1000 and 10000; feePercentage = 0.001.
	@Test
	void w4NonStudentMiddleBalance() {
		double actual = calculator.calculateWithdrawalFee(370.00, 2400.00, false, Calendar.TUESDAY);
		assertEquals(0.37, actual, 1e-9);
	}

	// W5: non-student, balance above 10000; feePercentage = 0.0.
	@Test
	void w5NonStudentHighBalance() {
		double actual = calculator.calculateWithdrawalFee(370.00, 12500.00, false, Calendar.TUESDAY);
		assertEquals(0.0, actual, 1e-9);
	}
}
