package com.example.data

import com.example.data.DifficultyLevel.CORE
import com.example.data.DifficultyLevel.MODERATE
import com.example.data.DifficultyLevel.TOUGH
import com.example.data.EngineeringBranch.CE
import com.example.data.EngineeringBranch.CSE
import com.example.data.EngineeringBranch.ECE
import com.example.data.EngineeringBranch.EE
import com.example.data.EngineeringBranch.IT
import com.example.data.EngineeringBranch.ME
import com.example.data.ExamType.END_SEM
import com.example.data.ExamType.MID_SEM
import com.example.data.ExamType.QUIZ

/**
 * Curated multi-semester, multi-branch university PYQ archive (Semesters 1 through 8).
 */
object PyqCatalog {
    val allPapers: List<PyqPaper> = listOf(
        // ==================== SEMESTER 1 ====================
        paper(
            "core-s1-ma101-2025", "MA101", "Engineering Mathematics I", CSE, 1, 2025, END_SEM, CORE,
            listOf("Calculus", "Linear Algebra"),
            q(1, "Find the eigenvalues and eigenvectors of the symmetric matrix A = [[2, -1, 0], [-1, 2, -1], [0, -1, 2]] and verify Cayley-Hamilton theorem.", 15, "Matrices", "Compute det(A - λI) = 0; roots are 2, 2±√2."),
            q(2, "Evaluate the triple integral ∭ (x² + y² + z²) dV over the sphere x² + y² + z² ≤ R² using spherical coordinates.", 15, "Multiple Integrals", "Use Jacobian r² sinφ dr dφ dθ with φ ∈ [0, π]."),
            q(3, "Test the convergence of the infinite series Σ (n! / nⁿ) from n=1 to ∞ using D'Alembert's ratio test.", 10, "Infinite Series", "Limit reduces to 1/e < 1, hence convergent."),
            q(4, "Expand f(x, y) = eˣ cos(y) using Taylor's theorem up to third-degree terms about (0, 0).", 10, "Partial Differentiation", "Compute partial derivatives up to order 3 at the origin.")
        ),
        paper(
            "core-s1-ph101-2024", "PH101", "Applied Physics & Quantum", ECE, 1, 2024, END_SEM, MODERATE,
            listOf("Optics", "Quantum"),
            q(1, "Derive the time-independent Schrödinger wave equation and solve it for a particle confined in a 1D infinite potential well.", 20, "Quantum Mechanics", "Apply boundary conditions ψ(0) = ψ(L) = 0 to obtain quantized energy levels."),
            q(2, "Explain the construction and working of a Michelson interferometer. How is it used to measure the wavelength of monochromatic light?", 15, "Interference", "Relate mirror displacement d to fringe shift n via 2d = nλ."),
            q(3, "Derive Einstein's relation connecting spontaneous and stimulated emission coefficients.", 15, "Lasers", "Equate upward and downward transition rates in thermal equilibrium.")
        ),
        paper(
            "core-s1-cs101-2025", "CS101", "Programming in C", IT, 1, 2025, MID_SEM, CORE,
            listOf("Pointers", "Recursion"),
            q(1, "Differentiate between pass-by-value and pass-by-reference with memory diagrams. Write a C function to swap two arrays using pointers.", 15, "Pointers", "Track stack frame addresses when passing pointer arguments."),
            q(2, "Write a recursive C function to generate the Tower of Hanoi moves for n disks and derive its recurrence relation.", 15, "Recursion", "T(n) = 2T(n-1) + 1 yields O(2ⁿ) total moves."),
            q(3, "Explain structure padding and unions in C. Calculate sizeof() for a struct containing char, int, and double on a 64-bit platform.", 10, "Memory Layout", "Align each member to its natural word boundary.")
        ),
        paper(
            "core-s1-ee101-2024", "EE101", "Basic Electrical Circuits", EE, 1, 2024, END_SEM, CORE,
            listOf("KVL/KCL", "Thevenin"),
            q(1, "State Thevenin's and Norton's theorems. Find the current through the 10 Ω load resistor using Thevenin equivalent circuit.", 20, "Network Theorems", "Compute Voc across load terminals and Rth with independent sources zeroed."),
            q(2, "Derive the resonance frequency and quality factor Q for a series RLC circuit driven by sinusoidal AC voltage.", 15, "AC Resonance", "At resonance ωL = 1/(ωC), impedance equals R."),
            q(3, "Compare star (Y) and delta (Δ) balanced three-phase loads in terms of line vs phase voltage and current.", 15, "3-Phase Systems", "Use √3 factor and 30° phase shift.")
        ),

        // ==================== SEMESTER 2 ====================
        paper(
            "core-s2-ma102-2025", "MA102", "Differential Equations & Laplace", CSE, 2, 2025, END_SEM, MODERATE,
            listOf("ODE", "Laplace"),
            q(1, "Solve the second-order ODE (D² + 4D + 4)y = e⁻²ˣ sin(3x) using the method of variation of parameters.", 20, "Linear ODE", "Repeated root -2 gives complementary function (C₁ + C₂x)e⁻²ˣ."),
            q(2, "Find the inverse Laplace transform of s / [(s² + a²)(s² + b²)] using the convolution theorem.", 15, "Laplace Transform", "Write as product of cos(at) and sin(bt)/b transforms."),
            q(3, "Expand f(x) = |x| in (-π, π) as a Fourier series and deduce the value of Σ 1/(2n-1)².", 15, "Fourier Series", "Even function implies bₙ = 0; substitute x = 0.")
        ),
        paper(
            "core-s2-me102-2024", "ME102", "Engineering Thermodynamics", ME, 2, 2024, END_SEM, MODERATE,
            listOf("Entropy", "Cycles"),
            q(1, "Derive the Steady Flow Energy Equation (SFEE) and apply it to a throttling valve, nozzle, and steam turbine.", 20, "First Law", "Apply conservation of mass and energy across control volume."),
            q(2, "Prove that the efficiency of a reversible Carnot engine depends solely on the absolute temperatures of the source and sink.", 15, "Second Law", "Use Kelvin-Planck statement and reversible work ratio."),
            q(3, "Compare Otto and Diesel cycles on P-V and T-S diagrams for the same compression ratio and heat input.", 15, "Air Standard Cycles", "Otto cycle achieves higher efficiency at identical compression ratio.")
        ),
        paper(
            "core-s2-ce102-2025", "CE102", "Engineering Mechanics", CE, 2, 2025, MID_SEM, CORE,
            listOf("Trusses", "Friction"),
            q(1, "Determine the force in members BC, BF, and EF of a simply supported Pratt truss using the method of sections.", 20, "Statics", "Cut through at most three members and take moments about pin joints."),
            q(2, "Calculate the moment of inertia of an unsymmetrical I-section about its horizontal centroidal axis.", 15, "Centroid & MOI", "Apply parallel axis theorem I = Ig + Ad² for each rectangle."),
            q(3, "State laws of dry friction and find the minimum angle of inclination for a ladder resting against a rough vertical wall.", 15, "Friction", "Combine ΣFx=0, ΣFy=0, and ΣM=0 with F = μN.")
        ),
        paper(
            "core-s2-ec102-2024", "EC102", "Digital Logic Design", ECE, 2, 2024, END_SEM, CORE,
            listOf("K-Map", "Flip-Flops"),
            q(1, "Minimize the Boolean function F(A,B,C,D) = Σm(0,1,2,5,8,9,10) + Σd(4,12) using a Karnaugh map and implement using NAND gates only.", 20, "Boolean Algebra", "Group wrap-around quads including don't-cares carefully."),
            q(2, "Design a 3-bit synchronous UP/DOWN counter using JK flip-flops and draw the complete state transition table.", 20, "Sequential Circuits", "Derive J/K excitation equations via K-maps."),
            q(3, "Compare Mealy and Moore finite state machines with a sequence detector (101) example.", 10, "FSM", "Mealy outputs depend on current state and input; Moore depends on state only.")
        ),

        // ==================== SEMESTER 3 ====================
        paper(
            "cse-s3-cs201-2025", "CS201", "Data Structures & Algorithms", CSE, 3, 2025, END_SEM, CORE,
            listOf("Trees", "Graphs", "Sorting"),
            q(1, "Explain AVL tree rotations (LL, RR, LR, RL). Insert the sequence 40, 20, 10, 25, 30, 22, 50 showing balance factors at each step.", 20, "Balanced Trees", "Maintain height difference |hL - hR| ≤ 1 after each insertion."),
            q(2, "Write Dijkstra's shortest path algorithm using a min-heap. Analyze time complexity and explain why negative weights fail.", 15, "Graphs", "Greedy relaxation fails if a later negative edge reduces an already finalized vertex."),
            q(3, "Compare QuickSort, MergeSort, and HeapSort across best/average/worst time complexity, auxiliary space, and stability.", 15, "Sorting", "Include recurrence relation for balanced vs skewed partitions.")
        ),
        paper(
            "ece-s3-ec201-2024", "EC201", "Signals & Systems", ECE, 3, 2024, END_SEM, TOUGH,
            listOf("Fourier", "Z-Transform"),
            q(1, "Determine the region of convergence (ROC) and inverse Z-transform of X(z) = (1 - 0.5z⁻¹) / (1 - 1.5z⁻¹ + 0.5z⁻²) for causal and anti-causal cases.", 20, "Z-Transform", "Use partial fractions and align ROC circles with causality."),
            q(2, "State and prove the Nyquist-Shannon sampling theorem. Explain aliasing distortion and anti-aliasing filters.", 15, "Sampling", "Ensure fs ≥ 2·fmax so shifted spectral replicas do not overlap."),
            q(3, "Compute the linear convolution of x[n] = {1, 2, 1, -1} and h[n] = {1, -1, 2} graphically and verify via DFT multiplication.", 15, "LTI Systems", "Pad both sequences to length N = L + M - 1 = 6.")
        ),
        paper(
            "me-s3-me201-2025", "ME201", "Strength of Materials", ME, 3, 2025, END_SEM, MODERATE,
            listOf("Bending", "Torsion"),
            q(1, "Draw shear force and bending moment diagrams for an overhanging beam carrying both UDL and point load; locate points of contraflexure.", 20, "SFD & BMD", "Points of contraflexure occur where bending moment crosses zero."),
            q(2, "Derive the torsion equation T/J = τ/r = Gθ/L for a solid circular shaft and state all underlying assumptions.", 15, "Torsion", "Assume plane circular cross-sections remain plane and linear elastic material."),
            q(3, "Explain Mohr's circle construction to determine principal stresses and maximum shear stress under biaxial loading.", 15, "Stress Transformation", "Center = (σx + σy)/2; radius = √[((σx - σy)/2)² + τxy²].")
        ),
        paper(
            "ee-s3-ee201-2024", "EE201", "Electrical Machines I", EE, 3, 2024, MID_SEM, MODERATE,
            listOf("Transformers", "DC Machines"),
            q(1, "Explain Open-Circuit and Short-Circuit tests on a single-phase transformer. How are core and copper loss parameters computed?", 20, "Transformers", "OC gives shunt branch (R0, X0); SC gives series impedance (Req, Xeq)."),
            q(2, "Derive the condition for maximum efficiency of a power transformer and define all-day efficiency.", 15, "Efficiency", "Maximum efficiency occurs when iron loss equals variable copper loss."),
            q(3, "Explain armature reaction in DC generators and describe the role of interpoles and compensating windings.", 15, "DC Machines", "Interpoles neutralize reactance voltage and cross-magnetizing flux.")
        ),
        paper(
            "it-s3-it201-2025", "IT201", "Object-Oriented Systems", IT, 3, 2025, QUIZ, CORE,
            listOf("SOLID", "Design Patterns"),
            q(1, "Illustrate Liskov Substitution Principle and Dependency Inversion Principle with clean Kotlin or Java interfaces.", 15, "SOLID Principles", "Subtypes must preserve parent contracts without throwing unexpected errors."),
            q(2, "Compare Factory Method, Strategy, and Observer design patterns with real-world mobile app use cases.", 15, "Design Patterns", "Highlight coupling reduction and open/closed extensibility.")
        ),

        // ==================== SEMESTER 4 ====================
        paper(
            "cse-s4-cs401-2025", "CS401", "Design & Analysis of Algorithms", CSE, 4, 2025, END_SEM, TOUGH,
            listOf("DP", "NP-Complete"),
            q(1, "Solve the 0/1 Knapsack problem using dynamic programming for W = 10, weights = {2,3,4,5}, profits = {3,4,5,8} and trace selected items.", 20, "Dynamic Programming", "Fill dp[i][w] = max(dp[i-1][w], vi + dp[i-1][w-wi])."),
            q(2, "State the Master Theorem with all three cases. Solve T(n) = 4T(n/2) + n² log(n) and justify any extensions.", 15, "Recurrences", "Compare f(n) with n^(log_b a) = n² using extended Case 2."),
            q(3, "Differentiate P, NP, NP-Hard, and NP-Complete. Outline how 3-SAT reduces in polynomial time to Vertex Cover.", 15, "Complexity Theory", "Map each variable to an edge and each clause to a triangle gadget.")
        ),
        paper(
            "cse-s4-cs402-2024", "CS402", "Operating Systems", CSE, 4, 2024, END_SEM, CORE,
            listOf("Scheduling", "Deadlocks", "Paging"),
            q(1, "Compare Round Robin (q = 3), SRTF, and Priority CPU scheduling on the given arrival/burst table. Compute average waiting & turnaround time.", 20, "CPU Scheduling", "Construct the Gantt chart carefully tracking preemption timestamps."),
            q(2, "Explain Banker's algorithm for deadlock avoidance. Verify whether the given Allocation/Max/Available matrices represent a safe state.", 15, "Deadlocks", "Compute Need = Max - Allocation and search for a safe sequence."),
            q(3, "Calculate the page fault count for reference string 7,0,1,2,0,3,0,4,2,3,0,3,2 with 3 frames using LRU and Optimal replacement.", 15, "Virtual Memory", "Optimal serves as the theoretical lower bound.")
        ),
        paper(
            "ece-s4-ec401-2025", "EC401", "Analog Communication", ECE, 4, 2025, END_SEM, MODERATE,
            listOf("AM", "FM"),
            q(1, "Derive the spectral expression and transmission efficiency for DSB-LC amplitude modulation with modulation index μ.", 15, "AM", "η = μ² / (2 + μ²), peaking at 33.3% when μ = 1."),
            q(2, "Explain Armstrong's indirect method for generating wideband FM using frequency multipliers and mixers.", 20, "FM Generation", "Start with NBFM and multiply frequency deviation Δf without altering fm."),
            q(3, "Compare SNR performance of AM envelope detection versus wideband FM discriminator detection.", 15, "Noise in Comm", "FM trades bandwidth for quadratic SNR improvement (β² factor).")
        ),
        paper(
            "ce-s4-ce401-2024", "CE401", "Structural Analysis I", CE, 4, 2024, END_SEM, TOUGH,
            listOf("ILD", "Slope-Deflection"),
            q(1, "Analyze a three-span continuous beam with sinking middle support using the slope-deflection method.", 20, "Indeterminate Beams", "Include chord rotation ψ = Δ/L in end moment equations."),
            q(2, "Draw Influence Line Diagrams (ILD) for reaction, shear, and bending moment at a section C for a simply supported beam.", 15, "Influence Lines", "Apply Müller-Breslau principle for unit displacement."),
            q(3, "Derive Castigliano's second theorem and compute vertical deflection at the free end of a curved cantilever ring.", 15, "Energy Methods", "δ = ∂U/∂P where U is bending strain energy ∫ M²/(2EI) ds.")
        ),
        paper(
            "me-s4-me401-2025", "ME401", "Fluid Mechanics & Turbomachines", ME, 4, 2025, MID_SEM, MODERATE,
            listOf("Navier-Stokes", "Boundary Layer"),
            q(1, "Derive Bernoulli's equation from Euler's equation of motion along a streamline and discuss head loss adaptations.", 15, "Fluid Dynamics", "Assume steady, incompressible, inviscid, irrotational flow."),
            q(2, "Explain boundary layer separation over curved surfaces and define displacement, momentum, and energy thickness.", 15, "Boundary Layer", "Separation occurs under adverse pressure gradient ∂p/∂x > 0."),
            q(3, "Perform Buckingham π-theorem dimensional analysis for drag force on a submerged sphere.", 15, "Dimensional Analysis", "Relate drag coefficient CD to Reynolds number Re.")
        ),

        // ==================== SEMESTER 5 ====================
        paper(
            "cse-s5-cs501-2025", "CS501", "Database Management Systems", CSE, 5, 2025, END_SEM, CORE,
            listOf("Normalization", "ACID", "B+ Tree"),
            q(1, "Decompose relation R(A,B,C,D,E) with FDs {A→BC, CD→E, B→D, E→A} into BCNF and test lossless-join & dependency preservation.", 20, "Normalization", "Compute attribute closures for each candidate key first."),
            q(2, "Explain conflict serializability vs view serializability. Test schedule S = R1(A); W2(A); R2(B); W1(B); C1; C2 using a precedence graph.", 15, "Transactions", "Schedule is conflict serializable iff precedence graph is acyclic."),
            q(3, "Illustrate insertion into a B+ tree of order 4 with keys 5, 12, 19, 25, 31, 40, 44 showing leaf node splits.", 15, "Indexing", "Copy up the split key to parent for leaves; push up for internal nodes.")
        ),
        paper(
            "cse-s5-cs502-2024", "CS502", "Computer Networks", CSE, 5, 2024, END_SEM, MODERATE,
            listOf("TCP/IP", "Routing", "Subnetting"),
            q(1, "Subnet the IPv4 block 192.168.16.0/22 into departments requiring 500, 220, 110, and 50 hosts using VLSM.", 20, "IP Addressing", "Allocate largest block first to prevent fragmentation."),
            q(2, "Explain TCP congestion control phases: Slow Start, Congestion Avoidance, Fast Retransmit, and Fast Recovery with a cwnd graph.", 15, "Transport Layer", "Halve ssthresh on 3 duplicate ACKs vs resetting cwnd to 1 MSS on timeout."),
            q(3, "Compare Distance Vector (RIP) and Link State (OSPF) routing protocols, including count-to-infinity mitigations.", 15, "Routing", "Mention split horizon, poisoned reverse, and Dijkstra SPF tree.")
        ),
        paper(
            "ee-s5-ee501-2025", "EE501", "Power Systems I", EE, 5, 2025, END_SEM, MODERATE,
            listOf("Transmission Lines", "Load Flow"),
            q(1, "Derive ABCD parameters for a medium transmission line using nominal-π model and verify AD - BC = 1.", 20, "Transmission Lines", "Apply KCL/KVL with half-shunt admittance Y/2 at each end."),
            q(2, "Explain the Ferranti effect on long lightly loaded transmission lines and methods of reactive power compensation.", 15, "Line Performance", "Receiving-end voltage rises above sending-end due to charging current."),
            q(3, "Compare Gauss-Seidel and Newton-Raphson load flow methods in convergence rate and memory scaling.", 15, "Load Flow", "Newton-Raphson exhibits quadratic convergence via Jacobian matrix.")
        ),
        paper(
            "it-s5-it501-2024", "IT501", "Software Engineering & Agile", IT, 5, 2024, END_SEM, CORE,
            listOf("Architecture", "Testing"),
            q(1, "Compare Clean Architecture, MVVM, and Microservices patterns for high-reliability mobile applications.", 15, "Architecture", "Highlight separation of concerns, testability, and deployment boundaries."),
            q(2, "Design equivalence class partitions and boundary value test cases for a semester GPA calculator accepting 0.0 to 10.0 credits.", 15, "Testing", "Test edges: -0.1, 0.0, 0.1, 9.9, 10.0, 10.1 plus non-numeric input.")
        ),

        // ==================== SEMESTER 6 ====================
        paper(
            "cse-s6-cs601-2025", "CS601", "Compiler Design", CSE, 6, 2025, END_SEM, TOUGH,
            listOf("LL(1)", "LALR", "Code Gen"),
            q(1, "Eliminate left recursion, compute FIRST and FOLLOW sets, and construct the LL(1) parsing table for E → E+T | T, T → T*F | F, F → (E) | id.", 20, "Syntax Analysis", "Verify no cell contains multiple productions for LL(1) validity."),
            q(2, "Differentiate SLR(1), CLR(1), and LALR(1) parsers in terms of state count and reduce-reduce conflict potential.", 15, "Bottom-Up Parsing", "LALR merges LR(1) states sharing identical LR(0) cores."),
            q(3, "Translate the expression a = b * (-c) + b * (-c) into three-address code, DAG representation, and optimized target instructions.", 15, "Optimization", "Eliminate common subexpression b * (-c).")
        ),
        paper(
            "cse-s6-cs602-2024", "CS602", "Machine Learning Foundations", CSE, 6, 2024, END_SEM, MODERATE,
            listOf("SVM", "Neural Nets", "Bias-Variance"),
            q(1, "Derive the dual Lagrangian formulation of a soft-margin Support Vector Machine and explain the role of slack variables and kernel trick.", 20, "SVM", "Maximize margin 2/||w|| while penalizing margin violations with C."),
            q(2, "Explain the bias-variance tradeoff mathematically using MSE decomposition and illustrate with polynomial regression.", 15, "Generalization", "E[(y - f̂)²] = Bias² + Variance + Irreducible Noise."),
            q(3, "Derive the backpropagation gradient update rule for a 2-layer MLP using cross-entropy loss and softmax output.", 15, "Deep Learning", "Softmax + cross-entropy simplifies nicely to ∂L/∂z = p - y.")
        ),
        paper(
            "ece-s6-ec601-2025", "EC601", "VLSI Circuit Design", ECE, 6, 2025, END_SEM, TOUGH,
            listOf("CMOS", "Stick Diagram"),
            q(1, "Derive the DC transfer characteristic and noise margins (NMH, NML) of a symmetrical CMOS inverter.", 20, "CMOS Logic", "Match kn = kp for switching threshold VM = VDD/2."),
            q(2, "Draw the stick diagram and Euler path layout for the complex CMOS gate Y = ¬((A + B)·C + D).", 15, "Layout", "Identify common Euler trail across pull-up and pull-down networks."),
            q(3, "Explain Elmore delay modeling and logical effort optimization for multi-stage inverter chains.", 15, "Timing", "Minimum delay occurs when stage effort equals roughly 4 (FO4).")
        ),
        paper(
            "me-s6-me601-2024", "ME601", "Heat & Mass Transfer", ME, 6, 2024, END_SEM, MODERATE,
            listOf("Conduction", "Heat Exchangers"),
            q(1, "Derive the critical radius of insulation for a cylindrical steam pipe and explain why thin insulation can increase heat loss.", 15, "Conduction", "r_cr = k/h where convection gain outweighs conduction resistance."),
            q(2, "Compare LMTD and ε-NTU methods for sizing a counter-flow shell-and-tube heat exchanger.", 20, "Heat Exchangers", "Use ε-NTU when outlet temperatures are unknown."),
            q(3, "State Stefan-Boltzmann law and derive radiation heat exchange between two infinite parallel gray planes with radiation shield.", 15, "Radiation", "Adding N identical shields reduces heat transfer by factor 1/(N+1).")
        ),

        // ==================== SEMESTER 7 ====================
        paper(
            "cse-s7-cs701-2025", "CS701", "Distributed Systems", CSE, 7, 2025, END_SEM, TOUGH,
            listOf("Raft", "CAP", "Vector Clocks"),
            q(1, "Compare Lamport logical clocks and Vector clocks. Show how vector clocks detect concurrent events without a global clock.", 20, "Logical Time", "Event a || b iff neither vector timestamp dominates the other."),
            q(2, "Explain the Raft consensus algorithm: leader election, log replication, safety invariants, and split-vote prevention.", 20, "Consensus", "Randomized election timeouts break symmetry rapidly."),
            q(3, "Analyze the CAP theorem and contrast CP vs AP trade-offs in cloud databases with concrete production failure scenarios.", 10, "System Design", "During network partition P, systems choose either linearizable C or available A.")
        ),
        paper(
            "it-s7-it701-2025", "IT701", "Cloud Computing & Security", IT, 7, 2025, END_SEM, MODERATE,
            listOf("Kubernetes", "Zero-Trust"),
            q(1, "Explain Kubernetes pod autoscaling (HPA/VPA), liveness vs readiness probes, and blue-green vs canary deployments.", 20, "Cloud Native", "Readiness removes pod from service endpoints; liveness restarts container."),
            q(2, "Design a Zero-Trust authentication architecture using short-lived JWT tokens, mTLS, and least-privilege IAM policies.", 15, "Security", "Never trust network perimeter implicitly; verify every request.")
        ),
        paper(
            "ce-s7-ce701-2024", "CE701", "Geotechnical Engineering II", CE, 7, 2024, END_SEM, MODERATE,
            listOf("Foundations", "Bearing Capacity"),
            q(1, "Compare Terzaghi's and Meyerhof's bearing capacity theories for shallow strip footings on cohesive-frictional soil.", 20, "Shallow Foundations", "Account for shape, depth, and inclination factors in Meyerhof."),
            q(2, "Explain negative skin friction in pile groups installed in consolidating soft clay deposits.", 15, "Deep Foundations", "Downward drag transfers additional load onto pile shaft.")
        ),
        paper(
            "ee-s7-ee701-2025", "EE701", "Control Systems Engineering", EE, 7, 2025, MID_SEM, MODERATE,
            listOf("Root Locus", "Bode Plot"),
            q(1, "Sketch the complete root locus for G(s)H(s) = K / [s(s+2)(s+4)] determining breakaway point and imaginary axis crossings.", 20, "Root Locus", "Use Routh-Hurwitz array to solve jω crossover gain K."),
            q(2, "Explain Gain Margin, Phase Margin, and resonant peak Mp from Bode plots for closed-loop stability design.", 15, "Frequency Response", "Measure PM at gain crossover ωgc and GM at phase crossover ωpc.")
        ),

        // ==================== SEMESTER 8 ====================
        paper(
            "cse-s8-cs801-2025", "CS801", "Deep Learning & Transformers", CSE, 8, 2025, END_SEM, TOUGH,
            listOf("Attention", "Diffusion", "Optimization"),
            q(1, "Explain scaled dot-product self-attention Attention(Q,K,V) = softmax(QKᵀ/√dₖ)V. Why is scaling by √dₖ critical for gradient stability?", 20, "Transformers", "Prevents large dot-products from saturating softmax into vanishing gradients."),
            q(2, "Compare Layer Normalization vs Batch Normalization in sequence models during variable-length training and inference.", 15, "Normalization", "LayerNorm computes stats per token independently of batch size."),
            q(3, "Derive the Adam optimizer update equations with bias correction and explain decoupled weight decay in AdamW.", 15, "Optimization", "Corrects first/second moment bias near t = 0.")
        ),
        paper(
            "cse-s8-cs802-2024", "CS802", "Cryptography & Network Security", CSE, 8, 2024, END_SEM, MODERATE,
            listOf("RSA", "TLS 1.3", "ECDSA"),
            q(1, "Demonstrate RSA encryption and decryption with p = 11, q = 17, e = 7, M = 15. Prove correctness via Euler's totient theorem.", 20, "Public Key Crypto", "φ(187) = 160; compute modular inverse d ≡ e⁻¹ (mod 160)."),
            q(2, "Trace the TLS 1.3 1-RTT handshake emphasizing forward secrecy using ephemeral Diffie-Hellman (ECDHE).", 15, "Protocols", "Removes static RSA key transport and compresses handshake rounds."),
            q(3, "Compare SHA-256 Merkle-Damgård construction with HMAC and explain resistance against length-extension attacks.", 15, "Integrity", "HMAC wraps outer and inner padded key hashes.")
        ),
        paper(
            "ece-s8-ec801-2025", "EC801", "Wireless & 5G Communications", ECE, 8, 2025, END_SEM, MODERATE,
            listOf("OFDM", "Massive MIMO"),
            q(1, "Explain OFDM orthogonality, cyclic prefix length selection, and PAPR mitigation techniques (SLM, PTS, clipping).", 20, "5G PHY", "Cyclic prefix must exceed maximum channel delay spread τmax."),
            q(2, "Describe Massive MIMO beamforming and spatial multiplexing gains in millimeter-wave 5G NR deployments.", 15, "MIMO", "Channel hardening and favorable propagation reduce inter-user interference.")
        ),
        paper(
            "me-s8-me801-2024", "ME801", "Robotics & Mechatronics", ME, 8, 2024, END_SEM, CORE,
            listOf("Kinematics", "PID"),
            q(1, "Derive forward kinematics transformation matrices using Denavit-Hartenberg (DH) parameters for a 2-link planar manipulator.", 20, "Kinematics", "Multiply homogeneous transformation matrices ⁰T₁ · ¹T₂."),
            q(2, "Explain Jacobian singularity configurations in robotic arms and how damped least squares prevents unstable joint velocities.", 15, "Differential Motion", "Near det(J) = 0, pseudo-inverse amplifies velocity commands.")
        )
    )

    private fun paper(
        id: String,
        code: String,
        name: String,
        branch: EngineeringBranch,
        semester: Int,
        year: Int,
        examType: ExamType,
        difficulty: DifficultyLevel,
        tags: List<String>,
        vararg questions: ExamQuestion
    ) = PyqPaper(
        id = id,
        subjectCode = code,
        subjectName = name,
        branch = branch,
        semester = semester,
        year = year,
        examType = examType,
        difficulty = difficulty,
        durationMinutes = when (examType) {
            END_SEM -> 180
            MID_SEM -> 90
            QUIZ -> 45
            ExamType.PRACTICAL -> 120
        },
        totalMarks = questions.sumOf { it.marks },
        tags = tags,
        questions = questions.toList(),
        customUploaded = false
    )

    private fun q(number: Int, prompt: String, marks: Int, topic: String, hint: String) =
        ExamQuestion(number, prompt, marks, topic, hint)
}
