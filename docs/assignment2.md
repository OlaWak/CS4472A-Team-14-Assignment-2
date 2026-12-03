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
| DEP-4: `d4studentLowAmountLowBalance` | `bank/utils/FeesCalculator.java`, `calculateDepositInterest`, line 50: `interestPercentage = 0.002;` | The specification requires interest rate of 0.0 for a student depositing amount <= 100 with a balance <= 5000, but this assignment produces interest fee of `50 × 0.002 = 0.10` instead of `0.00`. |

### JaCOCO Coverage

The local JaCOCo report for `calculateDepositInterest` showed:

| Type | Coverage |
|---|---:|
| Line | 100% (24/24) |
| Branch | 100% |
| Method | 100% (1/1) |