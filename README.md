# CSC483-Algorithms-Assignment-U2022-5570189

---

## Project Directory

```
src/
  search/               Question 1 - search algorithms and hybrid index
    Product.java
    SearchAlgorithms.java
    HybridIndex.java
    SearchBenchmark.java
  sorting/              Question 2C - sorting algorithm comparison
    SortAlgorithms.java
    SortBenchmark.java
data/
  products_sample.csv   Small sample dataset (10 products)
```

---

## How to compile and run

Open a terminal and navigate to the project root folder (where `src/` is).

**Compile:**
```bash
javac src/search/*.java
javac src/sorting/*.java
```

**Run Question 1 benchmark (search performance):**
```bash
java -cp src search.SearchBenchmark
```

**Run Question 2C benchmark (sorting comparison):**
```bash
java -cp src sorting.SortBenchmark
```

---

## NOTE:

- When n=100,000 on random and reverse-sorted data Insertion Sort is skipped in the Q2C benchmark. At O(n²), it takes 30+ seconds to complete and would make the benchmark impractical to run. The N/A rows in the output table indicate this.

