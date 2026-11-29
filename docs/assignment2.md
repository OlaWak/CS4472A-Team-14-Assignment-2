# Assignment 2

## Withdrawal Fee Test Cases

### 1. Process and assumptions

**Technique:** program slicing and statement coverage

We started at the final use of fee, which is the return statement in the
calculateWithdrawalFee method of FeesCalculator. We worked backwards to find
the statements and decisions that can affect the value returned. The resulting
slice is shown below, using the statements from FeesCalculator.java:

```java
public double calculateWithdrawalFee(double amount, double accountBalance, boolean student, int dayOfWeek) {
    double feePercentage;
    if (student) {
        if ((dayOfWeek == Calendar.SATURDAY) || (dayOfWeek == Calendar.SUNDAY)) {
            feePercentage = 0.0;
        } else {
            feePercentage = 0.001;
        }
    } else {
        if (accountBalance < 1000.00) {
            feePercentage = 0.002;
        } else if (accountBalance < 10000.00) {
            feePercentage = 0.001;
        } else {
            feePercentage = 0.0;
        }
    }
    double fee = amount * feePercentage;
    return fee;
}
```

Each of the five fee percentage assignments can reach the fee calculation and
affect the value returned. The decisions that choose between those assignments
are also part of the slice. The inputs supply the amount and the values used in
those decisions. All executable statements in this method are in the slice.
There is no call to round in this version of the method.

**Assumptions**

- We used the Assignment 2 withdrawal specification for the expected fees:
  students pay no fee on weekends and 0.1% on weekdays. Non-students pay 0.2%
  when the balance is below $1,000, 0.1% when the balance is at least $1,000
  but below $10,000, and no fee when the balance is above $10,000.
- The specification does not say what happens when a non-student's balance is
  exactly $10,000. The middle range excludes that value, while the no-fee rule
  says more than $10,000. We did not assume an expected fee for that value or
  use it in these tests.
- Saturday and Sunday are weekend days. We used valid Calendar days and positive
  withdrawal amounts no greater than the account balance. We assumed no other
  fees apply. A tolerance of 0.000000001 accounts for floating-point differences.
- We chose one case for each fee percentage assignment. A separate case for
  Sunday is not needed for statement coverage, so we do not claim that both
  parts of the weekend condition were covered independently.

### 2. Test cases

We chose five test cases, one for each fee percentage assignment in the slice.
Each test calls calculateWithdrawalFee directly and also goes through the
student check, fee calculation, and return statement. The expected fees come
from the Assignment 2 withdrawal rules. The last column shows the assignment
each test covers.

| Test case | Amount ($) | Balance ($) | Student | Day | Spec rule | Expected fee ($) | Slice element |
|---|---:|---:|:---:|---|---|---:|---|
| W1: w1StudentWeekend | 370 | 1,750 | Yes | Saturday | Student weekend: 0% | 0.00 | Student weekend: feePercentage = 0.0 |
| W2: w2StudentWeekday | 370 | 1,750 | Yes | Tuesday | Student weekday: 0.1% | 0.37 | Student weekday: feePercentage = 0.001 |
| W3: w3NonStudentLowBalance | 370 | 800 | No | Tuesday | Balance below $1,000: 0.2% | 0.74 | Low balance: feePercentage = 0.002 |
| W4: w4NonStudentMiddleBalance | 370 | 2,400 | No | Tuesday | Balance $1,000 to below $10,000: 0.1% | 0.37 | Middle balance: feePercentage = 0.001 |
| W5: w5NonStudentHighBalance | 370 | 12,500 | No | Tuesday | Balance above $10,000: 0% | 0.00 | High balance: feePercentage = 0.0 |

**Test results**

The local Maven test run completed with 8 tests, 0 failures, 0 errors, and 0
skipped. All five withdrawal cases passed. Checkstyle also passed with 0
violations.

| Test case | Local result |
|---|---|
| W1: w1StudentWeekend | Passed |
| W2: w2StudentWeekday | Passed |
| W3: w3NonStudentLowBalance | Passed |
| W4: w4NonStudentMiddleBalance | Passed |
| W5: w5NonStudentHighBalance | Passed |

**Fixes**

None of the withdrawal tests failed locally, and no production code was changed.

| Fault | Fix (file, method) | Tests now passing |
|---|---|---|
| None identified | None | Not applicable; no fix was made. |

**Failure log**

There were no local withdrawal test failures, so no failure ID, discovery time,
or diagnosis time was recorded. If a withdrawal test fails in CI, its details
and actual testing and diagnosis times can be added for Assignment 3.
