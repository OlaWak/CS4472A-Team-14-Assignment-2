package bank.utils;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// Use of Parameterized helps in this case, since multiple runs of same test are required
class FeesCalculatorTest {

	FeesCalculator calculator = new FeesCalculator();

	@BeforeEach
	void setUp() throws Exception {
	}

	@AfterEach
	void tearDown() throws Exception {
	}

	@Test
	void withdrawalTest() {
		assertEquals(0.2, calculator.calculateWithdrawalFee(200, 1000, false, 0));		//pass
		//assertEquals(0.01, calculator.calculateWithdrawalFee(200, 1000, false, 0));	//fail
	}

	@ParameterizedTest(name = "Non-Student Transfers {index}: amount={0}, from={1}, to={2}")
	@CsvSource({
		"50.00, 500.00, 500.00, 0.1",
		"50.00, 500.00, 1500.00, 0.05",
		"50.00, 1500.00, 500.00, 0.5",
		"50.00, 1500.00, 1500.00, 0.25",
		"100.00, 500.00, 500.00, 0.1",
		"100.00, 500.00, 1500.00, 0.05",
		"100.00, 1500.00, 500.00, 0.5",
		"100.00, 1500.00, 1500.00, 0.25"
	})

	void transferBasisPathNonStudentTest(double amount, double fromBalance, double toBalance, double expectedFee) {
		assertEquals(expectedFee, calculator.calculateTransferFee(amount, fromBalance, toBalance, false), 0.000001);

	}
  
	@ParameterizedTest(name = "student transfer path {index}: amount={0}, from={1}, to={2}")
	@CsvSource({
		"99.99, 999.99, 999.99, 0.09999",
		"99.99, 999.99, 1000.00, 0.049995",
		"99.99, 1000.00, 999.99, 0.49995",
		"99.99, 1000.00, 1000.00, 0.249975",
		"100.00, 999.99, 999.99, 0.05",
		"100.00, 999.99, 1000.00, 0.025",
		"100.00, 1000.00, 999.99, 0.25",
		"100.00, 1000.00, 1000.00, 0.125"
	})
	void studentTransferBasisPathTest(double amount, double fromBalance,
			double toBalance, double expectedFee) {
		assertEquals(expectedFee,
				calculator.calculateTransferFee(amount, fromBalance, toBalance, true),
				0.000001);
	}

}
