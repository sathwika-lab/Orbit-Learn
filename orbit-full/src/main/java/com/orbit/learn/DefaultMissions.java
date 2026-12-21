package com.orbit.learn;

import java.util.ArrayList;
import java.util.List;

/** A broad, interview-focused roadmap seeded for every Orbit learner. */
public final class DefaultMissions {
    private DefaultMissions() {}

    public record Seed(String category, String key, String title, String description, String solution) {}

    private static final String ROADMAP = """
Core Java|java-setup|Setup & Hello World|Install JDK and VS Code, compile and run a Java program.|Checkpoint: explain JDK, JRE, JVM and the main method.
Core Java|java-types|Variables & Data Types|Practice primitive types, String, casting and type conversion.|Checkpoint: choose the right type and explain stack versus heap at a high level.
Core Java|java-operators|Operators & Input|Use arithmetic, relational, logical and bitwise operators with Scanner.|Checkpoint: solve input/output and operator-precedence exercises.
Core Java|java-conditions|Conditions & Switch|Write if/else, nested conditions and switch expressions.|Checkpoint: solve even/odd, greatest-of-three and grading problems.
Core Java|java-loops|Loops & Patterns|Practice for, while, do-while, nested loops and pattern printing.|Checkpoint: trace loop variables and solve digit-based problems.
Core Java|java-arrays-strings|Java Arrays & Strings|Use arrays, String, StringBuilder and common library methods.|Checkpoint: reverse, rotate, search and compare strings/arrays.
Core Java|java-methods|Methods & Recursion Basics|Use parameters, return values, overloading and simple recursion.|Checkpoint: write reusable methods and trace recursive calls.
Core Java|java-oop|Object-Oriented Programming|Practice classes, objects, constructors, inheritance, polymorphism and abstraction.|Checkpoint: explain the four pillars of OOP with examples.
Core Java|java-exceptions|Exceptions & File Handling|Use try/catch/finally, custom exceptions and basic file I/O.|Checkpoint: handle invalid input safely.
Core Java|java-collections|Collections & Generics|Practice ArrayList, LinkedList, HashMap, HashSet, Queue and generics.|Checkpoint: choose a suitable collection for a given problem.
Core Java|java-streams|Streams, Lambdas & Comparable|Use lambdas, streams, Comparator and sorting custom objects.|Checkpoint: sort objects by multiple fields.
Core Java|java-complexity|Complexity Analysis|Estimate time and space complexity using Big-O, Big-Theta and Big-Omega.|Checkpoint: analyse nested loops, recursion and common library operations.
DSA Foundations|dsa-arrays|Arrays Fundamentals|Traversal, insertion, deletion, frequency counts, rotation and subarrays.|Practice: solve maximum, second-largest, move-zeroes and rotate-array problems.
DSA Foundations|dsa-strings|Strings & Character Arrays|Reverse, palindrome, anagram, subsequence, substring and pattern matching.|Practice: group anagrams, longest common prefix and string compression.
DSA Foundations|dsa-hashing|Hashing & Frequency Maps|Use hash maps and sets for counting, lookup and duplicate detection.|Practice: Two Sum, first non-repeating element and longest consecutive sequence.
DSA Foundations|dsa-prefix-sum|Prefix Sum & Difference Arrays|Build prefix/suffix sums and answer range-sum queries efficiently.|Practice: subarray sum equals K and range update queries.
DSA Foundations|dsa-two-pointers|Two Pointers|Use left/right pointers on sorted arrays and strings.|Practice: pair sum, 3Sum, container with most water and remove duplicates.
DSA Foundations|dsa-sliding-window|Sliding Window|Use fixed and variable windows for contiguous subarray/substring problems.|Practice: maximum sum window, longest substring without repeats and minimum window.
DSA Foundations|dsa-fast-slow|Fast & Slow Pointers|Use two speeds to detect cycles and find middle positions.|Practice: linked-list cycle, happy number and middle of a linked list.
DSA Foundations|dsa-matrix|2D Arrays & Matrices|Traverse rows/columns, diagonals, boundaries and in-place matrix transforms.|Practice: rotate matrix, spiral traversal and search a sorted matrix.
DSA Foundations|dsa-bit|Bit Manipulation|Use AND, OR, XOR, shifts, masks and bit counting.|Practice: single number, count set bits and power-of-two checks.
DSA Foundations|dsa-math|Math for DSA|Use GCD, LCM, primes, sieve, modular arithmetic and number properties.|Practice: count primes, fast power and modular combinations.
Searching & Sorting|dsa-linear-search|Linear Search|Search unsorted collections and reason about best/average/worst cases.|Practice: first/last occurrence and search in a 2D array.
Searching & Sorting|dsa-binary-search|Binary Search Fundamentals|Implement iterative and recursive binary search on sorted data.|Practice: lower bound, upper bound and first/last position.
Searching & Sorting|dsa-binary-answer|Binary Search on Answer|Binary-search a monotonic answer space using a feasibility check.|Practice: ship packages, minimum eating speed and allocate pages.
Searching & Sorting|dsa-rotated-search|Rotated & Nearly Sorted Search|Search rotated arrays and find rotation pivots/peaks.|Practice: search rotated array and find minimum in rotated array.
Searching & Sorting|dsa-bubble|Bubble Sort|Understand adjacent swaps and the optimised early-exit version.|Practice: implement and analyse bubble sort.
Searching & Sorting|dsa-selection|Selection Sort|Select the minimum/maximum for each position.|Practice: implement selection sort and count swaps.
Searching & Sorting|dsa-insertion|Insertion Sort|Build a sorted prefix by inserting each new value in its position.|Practice: implement insertion sort and discuss nearly sorted data.
Searching & Sorting|dsa-merge|Merge Sort|Divide, sort and merge arrays; understand stable sorting.|Practice: merge sort and count inversions.
Searching & Sorting|dsa-quick|Quick Sort|Choose pivots, partition and understand average versus worst case.|Practice: implement quick sort and kth-largest using partitioning.
Searching & Sorting|dsa-counting-radix|Counting & Radix Sort|Sort integer keys without comparison-based sorting.|Practice: counting sort and radix sort for non-negative integers.
Searching & Sorting|dsa-intervals|Intervals & Sweep Line|Sort intervals and merge or count overlaps.|Practice: merge intervals, meeting rooms and insert interval.
Linked Lists|dsa-singly-list|Singly Linked List|Create nodes and implement traversal, insertion and deletion.|Practice: reverse a list and delete a node by value.
Linked Lists|dsa-doubly-list|Doubly & Circular Linked Lists|Manage previous/next pointers and circular connections.|Practice: insert/delete in a doubly linked list.
Linked Lists|dsa-reverse-list|Reverse Linked List Patterns|Reverse iteratively and recursively; reverse in groups.|Practice: reverse list, reverse between positions and reverse K-group.
Linked Lists|dsa-merge-list|Merge & Sort Linked Lists|Merge sorted lists and apply merge sort to linked lists.|Practice: merge two lists and sort a linked list.
Linked Lists|dsa-list-cycle|Cycle Detection & Entry Point|Use Floyd's algorithm to detect a cycle and find its entry.|Practice: linked-list cycle I and II.
Linked Lists|dsa-list-intersection|Linked List Intersection|Find the first common node of two linked lists.|Practice: intersection of two linked lists.
Stacks & Queues|dsa-stack|Stack Fundamentals|Implement stack operations with arrays and linked structures.|Practice: implement stack and evaluate basic expressions.
Stacks & Queues|dsa-queue|Queue, Deque & Circular Queue|Implement FIFO queues, double-ended queues and circular buffers.|Practice: implement queue using arrays and stacks.
Stacks & Queues|dsa-parentheses|Balanced Brackets & Expression Parsing|Use stacks to validate brackets and evaluate expressions.|Practice: valid parentheses and infix/postfix evaluation.
Stacks & Queues|dsa-monotonic-stack|Monotonic Stack|Maintain increasing/decreasing stacks for next-greater/smaller problems.|Practice: next greater element, daily temperatures and stock span.
Stacks & Queues|dsa-histogram|Largest Rectangle & Histogram|Use a monotonic stack to calculate maximal areas.|Practice: largest rectangle in histogram and maximal rectangle.
Stacks & Queues|dsa-min-stack|Min Stack & Design Problems|Design stack/queue structures with additional O(1) operations.|Practice: min stack, queue using stacks and stack using queues.
Stacks & Queues|dsa-priority-queue|Priority Queue Applications|Use heaps/priority queues for scheduling and top-K queries.|Practice: top K frequent elements and merge K sorted lists.
Stacks & Queues|dsa-lru|LRU Cache|Combine a hash map and doubly linked list for O(1) cache operations.|Practice: implement an LRU cache.
Recursion & Backtracking|dsa-recursion|Recursion & Call Stack|Define base cases, recursive transitions and call-stack state.|Practice: factorial, Fibonacci, sum of digits and recursive arrays.
Recursion & Backtracking|dsa-subsets|Subsets & Subsequences|Generate every subset using recursion and bit masks.|Practice: subsets and subset sum.
Recursion & Backtracking|dsa-permutations|Permutations & Combinations|Generate arrangements and combinations without duplicates.|Practice: permutations, combinations and combination sum.
Recursion & Backtracking|dsa-backtracking|Backtracking Templates|Choose, explore, undo and prune a search path.|Practice: combination sum and palindrome partitioning.
Recursion & Backtracking|dsa-nqueens|N-Queens & Constraint Search|Place items while checking row, column and diagonal constraints.|Practice: N-Queens.
Recursion & Backtracking|dsa-sudoku|Sudoku Solver|Use constraint checking and backtracking to fill a board.|Practice: solve a 9×9 Sudoku.
Recursion & Backtracking|dsa-word-search|Grid Backtracking & Word Search|Search paths in a grid while avoiding revisiting cells.|Practice: word search and rat in a maze.
Trees & BST|dsa-tree-traversal|Binary Tree Traversals|Implement preorder, inorder, postorder and level-order traversals.|Practice: recursive and iterative traversals.
Trees & BST|dsa-tree-depth|Tree Height, Depth & Diameter|Calculate height, depth, balance and tree diameter.|Practice: maximum depth, balanced tree and diameter.
Trees & BST|dsa-tree-paths|Tree Paths & Root-to-Leaf Problems|Explore root-to-leaf paths and path-sum variants.|Practice: path sum, all paths and maximum path sum.
Trees & BST|dsa-tree-views|Tree Views & Width|Use level traversal to calculate left/right/top/bottom views and width.|Practice: right side view and maximum width.
Trees & BST|dsa-tree-lca|Lowest Common Ancestor|Find common ancestors in binary trees and BSTs.|Practice: LCA of binary tree and BST.
Trees & BST|dsa-tree-construct|Build Tree from Traversals|Reconstruct trees using traversal arrays and index maps.|Practice: build from preorder/inorder and inorder/postorder.
Trees & BST|dsa-bst|Binary Search Tree Operations|Search, insert, delete and validate BST ordering.|Practice: validate BST, kth smallest and BST iterator.
Trees & BST|dsa-bst-successor|Successor, Predecessor & Range Queries|Find neighbours and values inside a BST range.|Practice: inorder successor and range sum of BST.
Trees & BST|dsa-serialize|Serialize & Deserialize Trees|Convert trees to strings and rebuild their structure.|Practice: serialize and deserialize binary tree.
Trees & BST|dsa-tree-morris|Morris Traversal|Traverse a binary tree in O(1) auxiliary space using threads.|Practice: Morris inorder traversal.
Trees & BST|dsa-tree-advanced|Tries in Trees & Tree DP|Apply tree recursion to independent-set and subtree aggregation problems.|Practice: maximum sum of non-adjacent tree nodes.
Heaps & Tries|dsa-heaps|Binary Heap & Heapify|Build min/max heaps and understand push, pop and heapify.|Practice: implement a binary heap.
Heaps & Tries|dsa-topk|Top-K & K-Way Merge|Use heaps to solve ranking and merge problems efficiently.|Practice: kth largest, top K frequent and merge K sorted arrays.
Heaps & Tries|dsa-median-stream|Median from Data Stream|Maintain two heaps to track a running median.|Practice: find median from data stream.
Heaps & Tries|dsa-trie|Trie / Prefix Tree|Insert, search and delete words using prefix nodes.|Practice: implement trie and prefix search.
Heaps & Tries|dsa-trie-advanced|Trie Applications|Use tries for autocomplete, wildcard search and word dictionaries.|Practice: word search II and replace words.
Graphs|dsa-graph-basics|Graph Representation|Represent directed/undirected and weighted graphs with lists and matrices.|Practice: build adjacency lists and count components.
Graphs|dsa-bfs|Breadth-First Search (BFS)|Use queues to visit vertices level by level.|Practice: BFS traversal and shortest path in an unweighted graph.
Graphs|dsa-dfs|Depth-First Search (DFS)|Use recursion or an explicit stack to explore graph paths.|Practice: DFS traversal and connected components.
Graphs|dsa-cycle|Cycle Detection in Graphs|Detect cycles in directed and undirected graphs.|Practice: cycle detection with DFS and disjoint sets.
Graphs|dsa-components|Connected Components & Islands|Count components in graphs and 2D grids.|Practice: number of islands and number of provinces.
Graphs|dsa-bipartite|Bipartite Graphs & Coloring|Use BFS/DFS two-colouring to test bipartiteness.|Practice: is graph bipartite and possible bipartition.
Graphs|dsa-toposort|Topological Sorting|Order DAG vertices using DFS or Kahn's algorithm.|Practice: course schedule and alien dictionary.
Graphs|dsa-dsu|Disjoint Set Union (Union-Find)|Implement path compression and union by rank/size.|Practice: redundant connection and accounts merge.
Graphs|dsa-dijkstra|Dijkstra's Shortest Path|Find non-negative weighted shortest paths with a priority queue.|Practice: network delay time.
Graphs|dsa-bellman|Bellman-Ford & Negative Edges|Relax edges repeatedly and detect negative cycles.|Practice: shortest path with negative weights.
Graphs|dsa-floyd|Floyd-Warshall & All-Pairs Paths|Compute shortest paths between every pair of vertices.|Practice: city with the smallest number of neighbours.
Graphs|dsa-mst|Minimum Spanning Tree|Use Kruskal and Prim to connect weighted graphs at minimum cost.|Practice: minimum cost to connect all points.
Graphs|dsa-bridges|Bridges, Articulation Points & SCC|Use discovery/low-link times to find critical graph structure.|Practice: bridges in a graph and strongly connected components.
Graphs|dsa-graph-grid|Grid Graphs & Multi-Source BFS|Treat matrices as graphs and start BFS from multiple sources.|Practice: rotten oranges and shortest path in binary matrix.
Greedy|dsa-greedy-basics|Greedy Strategy & Proof|Choose locally optimal steps and justify when greedy is valid.|Practice: activity selection and minimum platforms.
Greedy|dsa-greedy-intervals|Interval Scheduling|Sort by start/end points to select or remove overlapping intervals.|Practice: non-overlapping intervals and meeting rooms.
Greedy|dsa-greedy-jobs|Job Sequencing & Deadlines|Schedule jobs to maximise profit under deadlines.|Practice: job sequencing with deadlines.
Greedy|dsa-huffman|Huffman Coding|Build an optimal prefix code using a min heap.|Practice: construct Huffman codes.
Greedy|dsa-gasstation|Greedy Array Problems|Track balances and prove a one-pass greedy choice.|Practice: gas station and jump game.
Dynamic Programming|dsa-dp-intro|Dynamic Programming Foundations|Identify states, transitions, base cases and memoisation/tabulation.|Practice: climbing stairs and Fibonacci with memoisation.
Dynamic Programming|dsa-dp-1d|1D DP & House Robber|Build one-dimensional DP from smaller subproblems.|Practice: house robber and minimum cost climbing stairs.
Dynamic Programming|dsa-dp-grid|Grid & 2D DP|Use row/column states for paths and matrix optimisation.|Practice: unique paths and minimum path sum.
Dynamic Programming|dsa-dp-knapsack|0/1 & Unbounded Knapsack|Choose items under capacity constraints with DP.|Practice: 0/1 knapsack and coin change.
Dynamic Programming|dsa-dp-subset|Subset Sum & Partition DP|Track reachable sums and equal partition states.|Practice: partition equal subset sum and target sum.
Dynamic Programming|dsa-dp-lis|Longest Increasing Subsequence|Compare O(n²) DP with the O(n log n) tails method.|Practice: LIS and Russian doll envelopes.
Dynamic Programming|dsa-dp-lcs|Longest Common Subsequence|Use 2D DP for common subsequences and edit operations.|Practice: LCS and shortest common supersequence.
Dynamic Programming|dsa-dp-edit|Edit Distance & String DP|Model insertions, deletions, replacements and string states.|Practice: edit distance and wildcard matching.
Dynamic Programming|dsa-dp-palindrome|Palindromic DP|Solve palindrome substring/subsequence problems with interval DP.|Practice: longest palindromic subsequence and minimum cuts.
Dynamic Programming|dsa-dp-stock|Stock Buy/Sell DP|Model holding/not-holding states and transaction limits.|Practice: stock buy/sell I, II, III and cooldown.
Dynamic Programming|dsa-dp-interval|Interval & Partition DP|Combine solutions of sub-intervals using split points.|Practice: matrix chain multiplication and burst balloons.
Dynamic Programming|dsa-dp-bitmask|Bitmask DP & State Compression|Represent subsets as bitmasks for small-state optimisation.|Practice: travelling salesperson for small N.
Advanced Data Structures|dsa-segment-tree|Segment Tree|Build, query and update range aggregates in logarithmic time.|Practice: range sum/minimum query with point updates.
Advanced Data Structures|dsa-fenwick|Fenwick / Binary Indexed Tree|Use low-bit operations for prefix sums and point updates.|Practice: count smaller numbers after self.
Advanced Data Structures|dsa-sparse|Sparse Table & Range Queries|Precompute idempotent range answers for static arrays.|Practice: range minimum query.
Advanced Data Structures|dsa-ordered|Ordered Sets & Maps|Use balanced trees and ordered maps for sorted dynamic data.|Practice: floor/ceiling and range count queries.
Advanced Data Structures|dsa-randomized|Randomized & Amortized Techniques|Use expected-time structures and amortized analysis.|Practice: reservoir sampling and dynamic array analysis.
Interview Patterns|dsa-mixed|Mixed DSA Pattern Practice|Recognise the underlying pattern from constraints and examples.|Practice: solve a mixed set without looking at topic labels.
Interview Patterns|dsa-debug|Dry Run, Edge Cases & Debugging|Trace code, test boundaries and explain complexity before coding.|Practice: write tests for empty, singleton, duplicate and large inputs.
Interview Patterns|dsa-company|Timed Interview Sets|Combine arrays, strings, trees, graphs and DP under interview time limits.|Practice: explain approach, complexity and trade-offs aloud.
""";

    public static final List<Seed> ALL = build();

    private static List<Seed> build() {
        List<Seed> seeds = new ArrayList<>();
        for (String line : ROADMAP.split("\\R")) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|", 5);
            if (p.length != 5) throw new IllegalStateException("Invalid mission seed: " + line);
            seeds.add(new Seed(p[0], p[1], p[2], p[3], p[4]));
        }
        return List.copyOf(seeds);
    }
}
