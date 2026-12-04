# Assignment 2: White-Box Testing
=======
## Withdrawal Fee Test Cases
### Author: Ola Waked
### Process and assumptions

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

### Test cases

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
and 9 of 10 branches covered (90%). The missed branch is the true outcome of
`dayOfWeek == Calendar.SUNDAY`. studentWeekday evaluates it as false, but no
test uses Sunday, so it is never true. The Saturday comparison is covered both
ways. Statement coverage of the slice is still complete, because a Sunday case
would run the same `feePercentage = 0.0` statement that studentWeekend already
covers.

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

## Deposit: DU-Path Testing

### Process and Assumptions

We used DU-path testing for the variable `interestPercentage` in `bank.utils.FeesCalculator.calculateDepositInterest`. We identified eight definitions, labeled d1–d8 in source order, and traced each definition to the target computational use U. (definition -> U)

We generated one test case per DU-path to execute every statement on that path. We selected valid positive inputs satisfying the conditions needed to reach each definition. Expected results came from the Assignment 2 deposit specification. Each JUnit test directly calls the target method, and assertions use a tolerance of `0.00001` for floating-point comparison.

We analyzed the actual code without rounding. 

### DU-Path table
The amount and balance conditions in the table describe how execution reaches each definition.
The target use, **U**, is at line 70:

`double interest = amount * interestPercentage;`

Each path is definition-clear because `interestPercentage` is not reassigned between the definition and U. 
Student status, deposit amount, and account balance determine which assignment reaches U. Assignments with the same numeric value are separate definitions because they occur at different statements.

| Path ID| Definition | Source line | Student | Amount | Balance| Value assigned by code | DU-path |
|---|---|---:|---|---|---|---:|---|
| DP1 | d1 | 42 | true | > 100 | > 1,000 | 0.01 | d1 → U |
| DP2 | d2 | 44 | true | > 100 | ≤ 1,000 | 0.005 | d2 → U |
| DP3 | d3 | 48 | true | ≤ 100 | > 5,000 | 0.005 | d3 → U |
| DP4 | d4 | 50 | true | ≤ 100 | ≤ 5,000 | 0.002 | d4 → U |
| DP5 | d5 | 56 | false | > 500 | > 5,000 | 0.01 | d5 → U |
| DP6 | d6 | 58 | false | > 500 | ≤ 5,000 | 0.005 | d6 → U |
| DP7 | d7 | 62 | false | ≤ 500 | > 10,000 | 0.005 | d7 → U |
| DP8 | d8 | 64 | false | ≤ 500 | ≤ 10,000 | 0.0 | d8 → U |


### Deposit test cases and results

Each test directly calls `calculateDepositInterest`. Expected interest is calculated as: deposit amount * interest rate specified in deposit specification

| Test ID | DU-path | Student | Deposit amount | Balance | Expected rate | Expected return | Actual return | Result |
|---|---|---|---:|---:|---:|---:|---:|---|
| DEP-1 | d1 → U | true | 150 | 2,000 | 0.01 | 1.50 | 1.50 | Pass |
| DEP-2 | d2 → U | true | 150 | 900 | 0.005 | 0.75 | 0.75 | Pass |
| DEP-3 | d3 → U | true | 50 | 6,000 | 0.005 | 0.25 | 0.25 | Pass |
| DEP-4 | d4 → U | true | 50 | 4,500 | 0.0 | 0.00 | 0.10 | Fail |
| DEP-5 | d5 → U | false | 600 | 6,000 | 0.01 | 6.00 | 6.00 | Pass |
| DEP-6 | d6 → U | false | 600 | 2,000 | 0.005 | 3.00 | 3.00 | Pass |
| DEP-7 | d7 → U | false | 200 | 12,000 | 0.005 | 1.00 | 1.00 | Pass |
| DEP-8 | d8 → U | false | 200 | 8,000 | 0.0 | 0.00 | 0.00 | Pass |

The local deposit test run executed eight tests: seven passed, one failed, and none were skipped or produced execution errors. 

### Fault Localization

| Failing test | Suspected fault | Justification |
|---|---|---|
| DEP-4: `dp4studentLowAmountLowBalance` | `bank/utils/FeesCalculator.java`, `calculateDepositInterest`, line 50: `interestPercentage = 0.002;` | The specification requires interest rate of 0.0 for a student depositing amount <= 100 with a balance <= 5000, but this assignment produces interest fee of `50 × 0.002 = 0.10` instead of `0.00`. |

### JaCOCO Coverage

| Type | Coverage |
|---|---:|
| Line | 7.0% |
| Branch | 13.2% |
| Method | 14.5% |

## Transfer: Basis Path Testing
## Transfer: Basis Path Testing - Student

### Author: Sonia Sharma

### Process and assumptions

The control-flow graph and basis-path analysis cover
`bank.utils.FeesCalculator.calculateTransferFee(amount, fromAccountBalance,
toAccountBalance, student)`. The amount is in dollars. The two account
balances are in dollars. Student status is a boolean.

The implementation has a binary outer student decision. It then selects a
binary amount branch and nested binary from/to-balance branches. Therefore,
the transfer method has 16 basis paths: eight for student clients and eight
for non-student clients. Student paths are assigned to Person 3, and
non-student paths are assigned to Person 4. Both people use the same control-
flow graph and split the leaf decisions only to avoid duplicating work.

The `<` and `>=` predicates test the lower and upper sides of boundaries.
This report uses `99.99` and `100.00` for the amount boundary and `999.99`
and `1000.00` for both balance boundaries. The `otherwise` outcomes include
exactly the complementary predicate values.

### Control-flow graph

The abstract nodes are:

- `1`: method entry and read of inputs
- `2`: `if (student)`
- `3`: student branch / `4`: non-student branch
- `5`: student `if (amount < 100)` / `12`: non-student `if (amount < 100)`
- `6`: student low-amount `if (fromAccountBalance < 1000)`
- `7`: student low-amount low-from `if (toAccountBalance < 1000)`
- `8`: student low-amount high-from `if (toAccountBalance < 1000)`
- `9`: student high-amount `if (fromAccountBalance < 1000)`
- `10`: student high-amount low-from `if (toAccountBalance < 1000)`
- `11`: student high-amount high-from `if (toAccountBalance < 1000)`
- `13`: non-student low-amount `if (fromAccountBalance < 1000)`
- `14`: non-student low-amount low-from `if (toAccountBalance < 1000)`
- `15`: non-student low-amount high-from `if (toAccountBalance < 1000)`
- `16`: non-student high-amount `if (fromAccountBalance < 1000)`
- `17`: non-student high-amount low-from `if (toAccountBalance < 1000)`
- `18`: non-student high-amount high-from `if (toAccountBalance < 1000)`
- `A` through `P`: one assignment to `feePercentage` for each leaf outcome
- `R`: `double fee = amount * feePercentage`
- `X`: `return fee`

The nested graph structure is:

```text
1 -> 2
2 --student=true--> 3
2 --student=false--> 4

3 -> 5
5 --amount<100--> 6
5 --amount>=100--> 9
6 --from<1000--> 7
6 --from>=1000--> 8
7 --to<1000--> A
7 --to>=1000--> B
8 --to<1000--> C
8 --to>=1000--> D
9 --from<1000--> 10
9 --from>=1000--> 11
10 --to<1000--> E
10 --to>=1000--> F
11 --to<1000--> G
11 --to>=1000--> H

4 -> 12
12 --amount<100--> 13
12 --amount>=100--> 16
13 --from<1000--> 14
13 --from>=1000--> 15
14 --to<1000--> I
14 --to>=1000--> J
15 --to<1000--> K
15 --to>=1000--> L
16 --from<1000--> 17
16 --from>=1000--> 18
17 --to<1000--> M
17 --to>=1000--> N
18 --to<1000--> O
18 --to>=1000--> P

A-P -> R -> X
```

The complete control-flow graph is also shown below:

```mermaid
flowchart TD
    N1[1: Method entry] --> N2{2: student?}

    N2 -->|true| N3[3: Student branch]
    N3 --> N5{5: amount < 100?}

    N5 -->|true| N6{6: from < 1000?}
    N6 -->|true| N7{7: to < 1000?}
    N7 -->|true| SA[Student: 0.1%]
    N7 -->|false| SB[Student: 0.05%]
    N6 -->|false| N8{8: to < 1000?}
    N8 -->|true| SC[Student: 0.5%]
    N8 -->|false| SD[Student: 0.25%]

    N5 -->|false| N9{9: from < 1000?}
    N9 -->|true| N10{10: to < 1000?}
    N10 -->|true| SE[Student: 0.05%]
    N10 -->|false| SF[Student: 0.025%]
    N9 -->|false| N11{11: to < 1000?}
    N11 -->|true| SG[Student: 0.25%]
    N11 -->|false| SH[Student: 0.125%]

    N2 -->|false| N4[4: Non-student branch]
    N4 --> N12{12: amount < 100?}

    N12 -->|true| N13{13: from < 1000?}
    N13 -->|true| N14{14: to < 1000?}
    N14 -->|true| NI[Non-student: 0.2%]
    N14 -->|false| NJ[Non-student: 0.1%]
    N13 -->|false| N15{15: to < 1000?}
    N15 -->|true| NK[Non-student: 1%]
    N15 -->|false| NL[Non-student: 0.5%]

    N12 -->|false| N16{16: from < 1000?}
    N16 -->|true| N17{17: to < 1000?}
    N17 -->|true| NM[Non-student: 0.1%]
    N17 -->|false| NN[Non-student: 0.05%]
    N16 -->|false| N18{18: to < 1000?}
    N18 -->|true| NO[Non-student: 0.5%]
    N18 -->|false| NP[Non-student: 0.25%]

    SA --> R
    SB --> R
    SC --> R
    SD --> R
    SE --> R
    SF --> R
    SG --> R
    SH --> R
    NI --> R
    NJ --> R
    NK --> R
    NL --> R
    NM --> R
    NN --> R
    NO --> R
    NP --> R

    R[fee = amount × feePercentage] --> X[return fee]
```

The independent-path count is the 16 leaf assignments, one for each combination
of student/non-student, amount threshold, from-balance threshold, and
to-balance threshold.

### Student basis paths

| Path | Student amount condition | From-balance condition | To-balance condition | Specification fee percentage | Basis test |
|---|---|---|---|---:|---|
| P3-1 | `amount < 100` | `from < 1000` | `to < 1000` | 0.001 | 99.99 / 999.99 / 999.99 |
| P3-2 | `amount < 100` | `from < 1000` | `to >= 1000` | 0.0005 | 99.99 / 999.99 / 1000.00 |
| P3-3 | `amount < 100` | `from >= 1000` | `to < 1000` | 0.005 | 99.99 / 1000.00 / 999.99 |
| P3-4 | `amount < 100` | `from >= 1000` | `to >= 1000` | 0.0025 | 99.99 / 1000.00 / 1000.00 |
| P3-5 | `amount >= 100` | `from < 1000` | `to < 1000` | 0.0005 | 100.00 / 999.99 / 999.99 |
| P3-6 | `amount >= 100` | `from < 1000` | `to >= 1000` | 0.00025 | 100.00 / 999.99 / 1000.00 |
| P3-7 | `amount >= 100` | `from >= 1000` | `to < 1000` | 0.0025 | 100.00 / 1000.00 / 999.99 |
| P3-8 | `amount >= 100` | `from >= 1000` | `to >= 1000` | 0.00125 | 100.00 / 1000.00 / 1000.00 |

### Person 3 JUnit test cases

The parameterized method
`studentTransferBasisPathTest` in `FeesCalculatorTest` executes
`calculateTransferFee` once for every row. The tolerance is `0.000001` because
fee calculations use Java `double` values.

| Case | Amount | From balance | To balance | Expected fee percentage | Expected fee | Basis path | Result |
|---|---:|---:|---:|---:|---:|---|---|
| ST-1 | 99.99 | 999.99 | 999.99 | 0.001 | 0.09999 | P3-1 | Fail |
| ST-2 | 99.99 | 999.99 | 1000.00 | 0.0005 | 0.049995 | P3-2 | Fail |
| ST-3 | 99.99 | 1000.00 | 999.99 | 0.005 | 0.49995 | P3-3 | Fail |
| ST-4 | 99.99 | 1000.00 | 1000.00 | 0.0025 | 0.249975 | P3-4 | Fail |
| ST-5 | 100.00 | 999.99 | 999.99 | 0.0005 | 0.05 | P3-5 | Fail |
| ST-6 | 100.00 | 999.99 | 1000.00 | 0.00025 | 0.025 | P3-6 | Fail |
| ST-7 | 100.00 | 1000.00 | 999.99 | 0.0025 | 0.25 | P3-7 | Fail |
| ST-8 | 100.00 | 1000.00 | 1000.00 | 0.00125 | 0.125 | P3-8 | Fail |

### Actual failures from the local Maven run

`mvn -B test` ran 11 tests and reported eight failures. The eight parameterized
student invocations reported their actual fees as 10 times their expected
specification fees:

| Case | Actual fee | Difference from specification |
|---|---:|---|
| ST-1 | 0.9999 | code uses 0.01 instead of 0.001 |
| ST-2 | 0.49995 | code uses 0.005 instead of 0.0005 |
| ST-3 | 4.9995 | code uses 0.05 instead of 0.005 |
| ST-4 | 2.49975 | code uses 0.025 instead of 0.0025 |
| ST-5 | 0.50 | code uses 0.005 instead of 0.0005 |
| ST-6 | 0.25 | code uses 0.0025 instead of 0.00025 |
| ST-7 | 2.50 | code uses 0.025 instead of 0.0025 |
| ST-8 | 1.25 | code uses 0.0125 instead of 0.00125 |

### Fault localization

All eight failing cases expose the same fault:

- **Class and method:** `bank.utils.FeesCalculator.calculateTransferFee`
- **Fault:** all eight student `feePercentage` assignments use constants that
  are ten times larger than the specification percentages.
- **Justification:** every student basis path reaches a leaf assignment that
  does not match the specification oracle, and the observed fee is exactly ten
  times the expected fee.

The `mvn -B checkstyle:check` run passed with zero Checkstyle violations.

### JUnit test results

The test run produced two passing existing ATM tests, one passing withdrawal
fee test, and eight failing student transfer basis-path tests. The transfer
failures are expected in the `phase:tests` phase because the implementation
uses incorrect student transfer fee percentages.

| Test | Status |
|---|---|
| `atm.ATMTest.checkCorrectPINTest` | Passed |
| `atm.ATMTest.checkIncorrectPINTest` | Passed |
| `bank.utils.FeesCalculatorTest.withdrawalTest` | Passed |
| `bank.utils.FeesCalculatorTest.studentTransferBasisPathTest...[1]` | Failed |
| `bank.utils.FeesCalculatorTest.studentTransferBasisPathTest...[2]` | Failed |
| `bank.utils.FeesCalculatorTest.studentTransferBasisPathTest...[3]` | Failed |
| `bank.utils.FeesCalculatorTest.studentTransferBasisPathTest...[4]` | Failed |
| `bank.utils.FeesCalculatorTest.studentTransferBasisPathTest...[5]` | Failed |
| `bank.utils.FeesCalculatorTest.studentTransferBasisPathTest...[6]` | Failed |
| `bank.utils.FeesCalculatorTest.studentTransferBasisPathTest...[7]` | Failed |
| `bank.utils.FeesCalculatorTest.studentTransferBasisPathTest...[8]` | Failed |

### JaCoCo coverage

The JaCoCo report was informational and showed the following overall coverage:

| Coverage type | Coverage |
|---|---:|
| Line | 7.1% |
| Branch | 13.7% |
| Method | 14.5% |

## Transfer: Basis Path Testing - Non-Student

### Process and assumptions

For the transfer fee calculations, we utilized basis path testing to produce test cases--one test case for each basis path found in the calculateTransferFee function in FeesCalculator.java

The transfer fee basis paths were found through the construction of a control flow graph (found above) for the method, and tracing paths from start to finish. We trace these paths repeatedly, "flipping" the condition at each junction so that all edges and conditions are fully covered in our basis paths. Test cases were then written with these basis paths in mind. 

### Non-Student Basis Paths

All the paths and tests outlined below are for the non-student transfer fee calculations

| Path | Amount condition | From-balance condition | To-balance condition | Specification fee percentage | Basis test (amount / from-balance / to-balance / expected fee)|
|---|---|---|---|---:|---|
| P4-1 | `amount < 100` | `from < 1000` | `to < 1000` | 0.002 | 50.00 / 500.00 / 500.00 / 0.1 |
| P4-2 | `amount < 100` | `from < 1000` | `to >= 1000` | 0.001 | 50.00 / 500.00 / 1500.00 / 0.05 |
| P4-3 | `amount < 100` | `from >= 1000` | `to < 1000` | 0.01 | 50.00 / 1500.00 / 500.00 / 0.5 |
| P4-4 | `amount < 100` | `from >= 1000` | `to >= 1000` | 0.005 | 50.00 / 1500.00 / 1500.00 / 0.25 |
| P4-5 | `amount >= 100` | `from < 1000` | `to < 1000` | 0.001 | 100.00 / 500.00 / 500.00 / 0.1 |
| P4-6 | `amount >= 100` | `from < 1000` | `to >= 1000` | 0.0005 | 100.00 / 500.00 / 1500.00 / 0.05 |
| P4-7 | `amount >= 100` | `from >= 1000` | `to < 1000` | 0.005 | 100.00 / 1500.00 / 500.00 / 0.5 |
| P4-8 | `amount >= 100` | `from >= 1000` | `to >= 1000` | 0.0025 | 100.00 / 1500.00 / 1500.00 / 0.25 |

### Person4 (Transfer fees, Non-Student) JUnit Test Cases

| Test | Amount | From balance | To balance | Expected fee percentage | Expected fee | Actual Fee | Basis path | Result |
|---|---|---|---|---|---|---|---|---:|
| NST-1 | 50.00 | 500.00 | 500.00 | 0.002 | 0.1 | 1.0 | P4-1 | Fail |
| NST-2 | 50.00 | 500.00 | 1500.00 | 0.001 | 0.05 | 0.5 | P4-2 | Fail |
| NST-3 | 50.00 | 1500.00 | 500.00 | 0.01 | 0.5 | 5.0 | P4-3 | Fail |
| NST-4 | 50.00 | 1500.00 | 1500.00 | 0.005 | 0.25 | 2.5 | P4-4 | Fail |
| NST-5 | 100.00 | 500.00 | 500.00 | 0.001 | 0.1 | 1.0 | P4-5 | Fail |
| NST-6 | 100.00 | 500.00 | 1500.00 | 0.0005 | 0.05 | 0.5 | P4-6 | Fail |
| NST-7 | 100.00 | 1500.00 | 500.00 | 0.005 | 0.5 | 5.0 | P4-7 | Fail |
| NST-8 | 100.00 | 1500.00 | 1500.00 | 0.0025 | 0.25 | 5.5 | P4-8 | Fail |


### Fault Localization

| Failing Test | Suspected fault (file, method, line) | Justification |
|---|---|---|
| NST-1 | FeesCalculator.java, calculateTransferFee, 113 | A fee percentage value of 0.02 would correspond to a 2% fee, not the expected 0.2% |
| NST-2 |  FeesCalculator.java, calculateTransferFee, 115 | A fee percentage value of 0.01 would correspond to a 1% fee, not the expected 0.1% |
| NST-3 |  FeesCalculator.java, calculateTransferFee, 119 | A fee percentage value of 0.1 would correspond to a 10% fee, not the expected 1% |
| NST-4 |  FeesCalculator.java, calculateTransferFee, 121 | A fee percentage value of 0.05 would correspond to a 5% fee, not the expected 0.5% |
| NST-5 |  FeesCalculator.java, calculateTransferFee, 127 | A fee percentage value of 0.01 would correspond to a 1% fee, not the expected 0.1% |
| NST-6 |  FeesCalculator.java, calculateTransferFee, 129 | A fee percentage value of 0.005 would correspond to a 0.5% fee, not the expected 0.05% |
| NST-7 |  FeesCalculator.java, calculateTransferFee, 133 | A fee percentage value of 0.05 would correspond to a 5% fee, not the expected 0.5% |
| NST-8 |  FeesCalculator.java, calculateTransferFee, 115 | A fee percentage value of 0.055 would correspond to a 5.5% fee, not the expected 0.25% |

### JaCoCo Coverage

| Type | Coverage |
|---|---|
| Line | 7.0% |
| Branch | 13.2% |
| Method | 14.5% |
