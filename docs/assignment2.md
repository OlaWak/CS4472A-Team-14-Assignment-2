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
| studentWeekend | 370 | 1,750 | Yes | Saturday | Student weekend: 0% | 0.00 | Student weekend: feePercentage = 0.0 |
| studentWeekday | 370 | 1,750 | Yes | Tuesday | Student weekday: 0.1% | 0.37 | Student weekday: feePercentage = 0.001 |
| nonStudentLowBalance | 370 | 800 | No | Tuesday | Balance below $1,000: 0.2% | 0.74 | Low balance: feePercentage = 0.002 |
| nonStudentMiddleBalance | 370 | 2,400 | No | Tuesday | Balance $1,000 to below $10,000: 0.1% | 0.37 | Middle balance: feePercentage = 0.001 |
| nonStudentHighBalance | 370 | 12,500 | No | Tuesday | Balance above $10,000: 0% | 0.00 | High balance: feePercentage = 0.0 |

**Test results**

The local Maven test run completed with 8 tests, 0 failures, 0 errors, and 0
skipped. All five withdrawal cases passed. Checkstyle also passed with 0
violations.

| Test case | Local result |
|---|---|
| studentWeekend | Passed |
| studentWeekday | Passed |
| nonStudentLowBalance | Passed |
| nonStudentMiddleBalance | Passed |
| nonStudentHighBalance | Passed |

**Coverage**

Running only WithdrawalFeeSliceTest, the JaCoCo report for
calculateWithdrawalFee shows 100% instruction coverage, 11 of 11 lines covered,
and 9 of 10 branches covered (90%). The missed branch is the Sunday half of the
weekend condition: studentWeekend uses Saturday, so `dayOfWeek == Calendar.SUNDAY` is never
evaluated. Statement coverage of the slice is therefore complete.

**Fault localization**

The test cases came from program slicing on FinalUse(fee) followed by statement
coverage of the slice. Each test traces to the withdrawal fee rule shown in the
Spec rule column of the test-case table.

| Failing test | Suspected fault (file, method, line) | One-line justification |
|---|---|---|
| None (none of the five withdrawal tests is expected to fail) | None in FeesCalculator.java, calculateWithdrawalFee | Each of the five feePercentage assignments in the slice (lines 13, 15, 19, 21, 23) matches its rule in the Assignment 2 withdrawal specification, and the boundaries agree (a balance of exactly $1,000 gets 0.1%), so every statement in the slice gives the expected fee. |

**Failure log**

There were no local withdrawal test failures, so no failure ID, discovery time,
or diagnosis time was recorded.
