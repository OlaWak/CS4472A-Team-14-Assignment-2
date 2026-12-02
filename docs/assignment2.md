## Transfer: Basis Path Testing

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
| NST-8 | 100.00 | 1500.00 | 1500.00 | 0.0025 | 0.25 | 0.5 | P4-8 | Fail |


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

