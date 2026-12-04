package bank.utils;

import java.util.Calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Statement coverage of the withdrawal fee slice for FinalUse(fee).
 */
class WithdrawalFeeSliceTest {

	private final FeesCalculator calculator = new FeesCalculator();

	// student pulling cash on a Saturday, should hit line 13 and pay nothing
	@Test
	void studentWeekend() {
		double actual = calculator.calculateWithdrawalFee(370.00, 1750.00, true, Calendar.SATURDAY);
		assertEquals(0.0, actual, 1e-9);
	}

	// same student but on a Tuesday, goes to line 15 so it's 0.1%
	@Test
	void studentWeekday() {
		double actual = calculator.calculateWithdrawalFee(370.00, 1750.00, true, Calendar.TUESDAY);
		assertEquals(0.37, actual, 1e-9);
	}

	// non-student under $1,000, goes to line 19 for the 0.2% fee
	@Test
	void nonStudentLowBalance() {
		double actual = calculator.calculateWithdrawalFee(370.00, 800.00, false, Calendar.TUESDAY);
		assertEquals(0.74, actual, 1e-9);
	}

	// non-student somewhere between $1,000 and $10,000, line 21 gives 0.1%
	@Test
	void nonStudentMiddleBalance() {
		double actual = calculator.calculateWithdrawalFee(370.00, 2400.00, false, Calendar.TUESDAY);
		assertEquals(0.37, actual, 1e-9);
	}

	// non-student with a big balance over $10,000, line 23 means no fee
	@Test
	void nonStudentHighBalance() {
		double actual = calculator.calculateWithdrawalFee(370.00, 12500.00, false, Calendar.TUESDAY);
		assertEquals(0.0, actual, 1e-9);
	}
}
