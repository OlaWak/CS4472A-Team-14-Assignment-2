# Assignment 2: White-Box Testing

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
| P4-1 | `amount < 100` | `from < 1000` | `to < 1000` | 0.001 | 50.00 / 500.00 / 500.00 / 0.1 |
| P4-2 | `amount < 100` | `from < 1000` | `to >= 1000` | 0.0005 | 50.00 / 500.00 / 1500.00 / 0.05 |
| P4-3 | `amount < 100` | `from >= 1000` | `to < 1000` | 0.005 | 50.00 / 1500.00 / 500.00 / 0.5 |
| P4-4 | `amount < 100` | `from >= 1000` | `to >= 1000` | 0.0025 | 50.00 / 1500.00 / 1500.00 / 0.25 |
| P4-5 | `amount >= 100` | `from < 1000` | `to < 1000` | 0.0005 | 100.00 / 500.00 / 500.00 / 0.05 |
| P4-6 | `amount >= 100` | `from < 1000` | `to >= 1000` | 0.00025 | 100.00 / 500.00 / 1500.00 / 0.025 |
| P4-7 | `amount >= 100` | `from >= 1000` | `to < 1000` | 0.0025 | 100.00 / 1500.00 / 500.00 / 0.25 |
| P4-8 | `amount >= 100` | `from >= 1000` | `to >= 1000` | 0.00125 | 100.00 / 1500.00 / 1500.00 / 0.125 |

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
