package com.example.data.seed

import com.example.data.model.ChapterEntity
import com.example.data.model.ChemistryBranch
import com.example.data.model.Subject

object JeeSyllabusSeed {

    fun createAllUnits(): List<ChapterEntity> = buildList {
        var idx = 0

        fun addUnit(
            id: String,
            subject: Subject,
            branch: ChemistryBranch = ChemistryBranch.NONE,
            title: String,
            subtopics: String
        ) {
            add(
                ChapterEntity(
                    id = id,
                    subject = subject.name,
                    branch = branch.name,
                    orderIndex = idx++,
                    title = title,
                    subtopics = subtopics
                )
            )
        }

        // MATHEMATICS (14 Units)
        addUnit(
            id = "math_01",
            subject = Subject.MATHEMATICS,
            title = "Sets, Relations and Functions",
            subtopics = "Sets & representations; Union, intersection, complement & algebraic properties; Power set; Relations, types & equivalence relations; One-one, into, onto functions; Composition of functions"
        )
        addUnit(
            id = "math_02",
            subject = Subject.MATHEMATICS,
            title = "Complex Numbers and Quadratic Equations",
            subtopics = "Complex numbers as ordered pairs, a+ib form, Argand diagram; Algebra, modulus & argument; Quadratic equations in real & complex systems; Roots-coefficients relations, nature & formation of equations"
        )
        addUnit(
            id = "math_03",
            subject = Subject.MATHEMATICS,
            title = "Matrices and Determinants",
            subtopics = "Types & algebra of matrices; Determinants of order 2 & 3, evaluation, area of triangles; Adjoint & inverse of square matrix; Consistency & solution of simultaneous linear equations (2 & 3 variables)"
        )
        addUnit(
            id = "math_04",
            subject = Subject.MATHEMATICS,
            title = "Permutations and Combinations",
            subtopics = "Fundamental principle of counting; Permutations & combinations; Meaning of P(n,r) and C(n,r); Simple applications"
        )
        addUnit(
            id = "math_05",
            subject = Subject.MATHEMATICS,
            title = "Binomial Theorem and its Simple Applications",
            subtopics = "Binomial theorem for positive integral index; General term & middle term; Simple applications"
        )
        addUnit(
            id = "math_06",
            subject = Subject.MATHEMATICS,
            title = "Sequence and Series",
            subtopics = "Arithmetic & Geometric progressions; Insertion of AM & GM; Relation between AM and GM"
        )
        addUnit(
            id = "math_07",
            subject = Subject.MATHEMATICS,
            title = "Limit, Continuity and Differentiability",
            subtopics = "Real-valued, polynomial, rational, trig, log, exponential & inverse functions & graphs; Limits, continuity, differentiability; Differentiation rules (sum, difference, product, quotient, composite, implicit, trig, inverse trig, log, exp); Derivatives up to order 2; Applications: rate of change, monotonicity, maxima & minima"
        )
        addUnit(
            id = "math_08",
            subject = Subject.MATHEMATICS,
            title = "Integral Calculus",
            subtopics = "Anti-derivatives & fundamental integrals; Substitution, parts, partial fractions, trig identities; Standard integral forms; Fundamental theorem of calculus; Properties & evaluation of definite integrals; Area bounded by simple standard curves"
        )
        addUnit(
            id = "math_09",
            subject = Subject.MATHEMATICS,
            title = "Differential Equations",
            subtopics = "Order & degree of ODEs; Separation of variables; Homogeneous differential equations; Linear differential equations of the form dy/dx + p(x)y = q(x)"
        )
        addUnit(
            id = "math_10",
            subject = Subject.MATHEMATICS,
            title = "Co-ordinate Geometry",
            subtopics = "Cartesian plane, distance, section formula, locus; Straight line equations, slope, parallel/perpendicular, intercepts, angles, concurrence, distance of point from line, centroid/orthocentre/circumcentre; Circle standard/general/diameter forms & line intersection; Conic sections (parabola, ellipse, hyperbola) in standard forms"
        )
        addUnit(
            id = "math_11",
            subject = Subject.MATHEMATICS,
            title = "Three Dimensional Geometry",
            subtopics = "Coordinates in space, distance & section formula; Direction ratios & cosines; Angle between intersecting lines; Equation of a line; Skew lines & shortest distance"
        )
        addUnit(
            id = "math_12",
            subject = Subject.MATHEMATICS,
            title = "Vector Algebra",
            subtopics = "Vectors & scalars; Addition & components in 2D and 3D; Scalar (dot) and vector (cross) products"
        )
        addUnit(
            id = "math_13",
            subject = Subject.MATHEMATICS,
            title = "Statistics and Probability",
            subtopics = "Mean, median, mode (grouped & ungrouped); Standard deviation, variance, mean deviation; Probability of an event, addition & multiplication theorems, Bayes' theorem, probability distribution of a random variable"
        )
        addUnit(
            id = "math_14",
            subject = Subject.MATHEMATICS,
            title = "Trigonometry",
            subtopics = "Trigonometrical identities & functions; Inverse trigonometrical functions and their properties"
        )

        // PHYSICS (20 Units)
        addUnit(
            id = "phy_01",
            subject = Subject.PHYSICS,
            title = "Units and Measurements",
            subtopics = "System of units, SI units, fundamental & derived units; Least count, significant figures, errors in measurements; Dimensions & dimensional analysis"
        )
        addUnit(
            id = "phy_02",
            subject = Subject.PHYSICS,
            title = "Kinematics",
            subtopics = "Frame of reference, straight-line motion, speed/velocity, v-t & x-t graphs, uniform acceleration, relative velocity; Motion in a plane, projectile motion, uniform circular motion"
        )
        addUnit(
            id = "phy_03",
            subject = Subject.PHYSICS,
            title = "Laws of Motion",
            subtopics = "Force, inertia, Newton's laws, momentum, impulse, conservation of linear momentum, equilibrium of concurrent forces; Static, kinetic & rolling friction; Circular motion dynamics, level & banked circular road"
        )
        addUnit(
            id = "phy_04",
            subject = Subject.PHYSICS,
            title = "Work, Energy and Power",
            subtopics = "Work by constant & variable force; Kinetic & potential energy, work-energy theorem, power; Spring PE, conservation of mechanical energy, conservative/non-conservative forces; Vertical circle motion; 1D & 2D elastic and inelastic collisions"
        )
        addUnit(
            id = "phy_05",
            subject = Subject.PHYSICS,
            title = "Rotational Motion",
            subtopics = "Centre of mass (2-particle & rigid body); Torque, angular momentum & conservation; Moment of inertia, radius of gyration, parallel & perpendicular axes theorems; Rigid body equilibrium, rotational equations, linear vs rotational comparison"
        )
        addUnit(
            id = "phy_06",
            subject = Subject.PHYSICS,
            title = "Gravitation",
            subtopics = "Universal law of gravitation; Variation of g with altitude & depth; Kepler's laws; Gravitational potential & PE; Escape velocity, orbital velocity, satellite time period & energy"
        )
        addUnit(
            id = "phy_07",
            subject = Subject.PHYSICS,
            title = "Properties of Solids and Liquids",
            subtopics = "Elasticity, stress-strain, Hooke's law, Young's/bulk/rigidity modulus; Fluid pressure, Pascal's law, viscosity, Stokes' law, terminal velocity, streamline/turbulent flow, Bernoulli's principle; Surface energy, surface tension, drops, bubbles, capillary rise; Thermal expansion, calorimetry, latent heat, conduction, convection, radiation"
        )
        addUnit(
            id = "phy_08",
            subject = Subject.PHYSICS,
            title = "Thermodynamics",
            subtopics = "Thermal equilibrium, zeroth law; Heat, work, internal energy; First law, isothermal & adiabatic processes; Second law, reversible & irreversible processes"
        )
        addUnit(
            id = "phy_09",
            subject = Subject.PHYSICS,
            title = "Kinetic Theory of Gases",
            subtopics = "Perfect gas equation, work on compressing gas; Kinetic theory assumptions, pressure, RMS speed, degrees of freedom, equipartition of energy, specific heat capacities, mean free path, Avogadro's number"
        )
        addUnit(
            id = "phy_10",
            subject = Subject.PHYSICS,
            title = "Oscillations and Waves",
            subtopics = "Periodic motion, SHM equation, phase, spring oscillations, energy in SHM, simple pendulum; Longitudinal & transverse waves, progressive wave, superposition, reflection, standing waves in strings & organ pipes, harmonics, beats"
        )
        addUnit(
            id = "phy_11",
            subject = Subject.PHYSICS,
            title = "Electrostatics",
            subtopics = "Charge conservation, Coulomb's law, superposition; Electric field, field lines, dipole & torque; Electric flux, Gauss's law (wire, sheet, shell); Electric potential, equipotential surfaces, electrostatic PE; Conductors, dielectrics, capacitors (series/parallel, parallel plate with/without dielectric, stored energy)"
        )
        addUnit(
            id = "phy_12",
            subject = Subject.PHYSICS,
            title = "Current Electricity",
            subtopics = "Drift velocity, mobility, Ohm's law, resistance, I-V curves, electrical energy/power, resistivity, temperature dependence; Series/parallel resistors; Internal resistance, emf, cells in series/parallel; Kirchhoff's laws, Wheatstone bridge, Metre Bridge"
        )
        addUnit(
            id = "phy_13",
            subject = Subject.PHYSICS,
            title = "Magnetic Effects of Current and Magnetism",
            subtopics = "Biot-Savart law (circular loop), Ampere's law (straight wire, solenoid); Force on moving charge & current-carrying conductor, force between parallel wires (ampere); Torque on current loop, moving coil galvanometer & ammeter/voltmeter conversion; Magnetic dipole, bar magnet, para/dia/ferromagnetic materials & temperature effects"
        )
        addUnit(
            id = "phy_14",
            subject = Subject.PHYSICS,
            title = "Electromagnetic Induction and Alternating Currents",
            subtopics = "Faraday's law, induced emf/current, Lenz's law, eddy currents, self & mutual inductance; AC peak/RMS values, reactance, impedance, LCR series circuit, resonance, AC power, wattless current, AC generator & transformer"
        )
        addUnit(
            id = "phy_15",
            subject = Subject.PHYSICS,
            title = "Electromagnetic Waves",
            subtopics = "Displacement current; EM waves characteristics & transverse nature; EM spectrum (radio to gamma) & applications"
        )
        addUnit(
            id = "phy_16",
            subject = Subject.PHYSICS,
            title = "Optics",
            subtopics = "Reflection, spherical mirrors, mirror formula; Refraction, thin lens & lens maker formula, TIR, power & lens combinations, prism, microscope & telescope; Wave optics: Huygens' principle, Young's double-slit interference, single-slit diffraction, polarization & Brewster's law"
        )
        addUnit(
            id = "phy_17",
            subject = Subject.PHYSICS,
            title = "Dual Nature of Matter and Radiation",
            subtopics = "Photoelectric effect, Hertz & Lenard observations, Einstein's photoelectric equation, particle nature of light; Matter waves & de Broglie relation"
        )
        addUnit(
            id = "phy_18",
            subject = Subject.PHYSICS,
            title = "Atoms and Nuclei",
            subtopics = "Alpha-particle scattering, Rutherford & Bohr models, hydrogen spectrum; Nucleus composition & size, mass-energy relation, mass defect, binding energy per nucleon, nuclear fission & fusion"
        )
        addUnit(
            id = "phy_19",
            subject = Subject.PHYSICS,
            title = "Electronic Devices",
            subtopics = "Semiconductors, p-n junction diode (forward/reverse bias), rectifier; LED, photodiode, solar cell, Zener diode voltage regulator; Logic gates (OR, AND, NOT, NAND, NOR)"
        )
        addUnit(
            id = "phy_20",
            subject = Subject.PHYSICS,
            title = "Experimental Skills",
            subtopics = "Vernier calipers, screw gauge, simple pendulum energy dissipation, metre scale moments, Young's modulus, surface tension capillary rise, viscosity terminal velocity, resonance tube speed of sound, specific heat mixtures, metre bridge resistivity, Ohm's law, galvanometer half-deflection, mirror/lens focal length parallax, prism deviation plot, glass slab refractive index, p-n & Zener diode curves, component identification"
        )

        // CHEMISTRY (20 Units)
        // Physical Chemistry (8)
        addUnit(
            id = "chem_01",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.PHYSICAL,
            title = "Some Basic Concepts in Chemistry",
            subtopics = "Matter, Dalton's theory, laws of chemical combination, atomic/molecular mass, mole concept, percentage composition, empirical & molecular formulae, stoichiometry"
        )
        addUnit(
            id = "chem_02",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.PHYSICAL,
            title = "Atomic Structure",
            subtopics = "EM radiation, photoelectric effect, H-spectrum, Bohr model & limitations; de Broglie, Heisenberg uncertainty; Quantum mechanical model, orbitals, ψ & ψ² plots (1s, 2s), quantum numbers, s/p/d shapes, Aufbau, Pauli, Hund's rule, electronic configuration"
        )
        addUnit(
            id = "chem_03",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.PHYSICAL,
            title = "Chemical Bonding and Molecular Structure",
            subtopics = "Kossel-Lewis, ionic bonds, lattice enthalpy; Covalent bonds, electronegativity, Fajan's rule, dipole moment, VSEPR shapes; VBT, hybridization (s, p, d), resonance; MOT (LCAO, homonuclear diatomics, bond order/length/energy); Metallic & hydrogen bonding"
        )
        addUnit(
            id = "chem_04",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.PHYSICAL,
            title = "Chemical Thermodynamics",
            subtopics = "System/surroundings, extensive/intensive properties, state functions, entropy; First law, work/heat/enthalpy, heat capacity, Hess's law, reaction enthalpies; Second law, ΔS universe, ΔG spontaneity, ΔG° and equilibrium constant"
        )
        addUnit(
            id = "chem_05",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.PHYSICAL,
            title = "Solutions",
            subtopics = "Concentration units (molality, molarity, mole fraction, %); Vapour pressure, Raoult's law, ideal/non-ideal solutions; Colligative properties (RLVP, ΔTf, ΔTb, osmotic pressure), abnormal molar mass, van't Hoff factor"
        )
        addUnit(
            id = "chem_06",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.PHYSICAL,
            title = "Equilibrium",
            subtopics = "Dynamic & physical equilibria, Henry's law; Chemical equilibrium, Kp & Kc, ΔG/ΔG°, Le Chatelier's principle; Ionic equilibrium: electrolytes, Arrhenius/Bronsted-Lowry/Lewis acids-bases, ionization constants, pH, common ion effect, salt hydrolysis, Ksp, buffer solutions"
        )
        addUnit(
            id = "chem_07",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.PHYSICAL,
            title = "Redox Reactions and Electrochemistry",
            subtopics = "Oxidation/reduction, oxidation numbers, balancing redox; Electrolytic & metallic conduction, molar conductivity, Kohlrausch's law; Electrolytic & Galvanic cells, standard electrode potential, Nernst equation, ΔG relation, dry cell, lead accumulator, fuel cells"
        )
        addUnit(
            id = "chem_08",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.PHYSICAL,
            title = "Chemical Kinetics",
            subtopics = "Rate of reaction & factors, elementary vs complex reactions, order & molecularity, rate law & constant; Zero & first-order equations & half-lives; Arrhenius equation, activation energy, collision theory"
        )

        // Inorganic Chemistry (4)
        addUnit(
            id = "chem_09",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.INORGANIC,
            title = "Classification of Elements and Periodicity in Properties",
            subtopics = "Modern periodic law, s/p/d/f blocks; Periodic trends (atomic/ionic radii, ionization enthalpy, electron gain enthalpy, valence, oxidation states, reactivity)"
        )
        addUnit(
            id = "chem_10",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.INORGANIC,
            title = "p-Block Elements (Group 13 to Group 18)",
            subtopics = "Electronic configuration, general trends in physical & chemical properties across periods and down groups; Unique behaviour of first element in each group"
        )
        addUnit(
            id = "chem_11",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.INORGANIC,
            title = "d- and f-Block Elements",
            subtopics = "Transition elements properties, oxidation states, colour, catalysis, magnetism, complexes, interstitials, alloys; K₂Cr₂O₇ & KMnO₄; Lanthanoids & lanthanoid contraction; Actinoids configuration & oxidation states"
        )
        addUnit(
            id = "chem_12",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.INORGANIC,
            title = "Coordination Compounds",
            subtopics = "Werner's theory, ligands, coordination number, denticity, chelation, IUPAC nomenclature, isomerism; VBT & basic Crystal Field Theory, colour, magnetism, importance in analysis/metals/biology"
        )

        // Organic Chemistry (8)
        addUnit(
            id = "chem_13",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.ORGANIC,
            title = "Purification and Characterisation of Organic Compounds",
            subtopics = "Crystallization, sublimation, distillation, differential extraction, chromatography; Qualitative detection (N, S, P, halogens); Quantitative estimation (C, H, N, halogens, S, P) & empirical/molecular formula problems"
        )
        addUnit(
            id = "chem_14",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.ORGANIC,
            title = "Some Basic Principles of Organic Chemistry",
            subtopics = "Carbon tetravalency, hybridization, functional groups, homologous series, structural & stereoisomerism; IUPAC & trivial nomenclature; Bond fission, carbocations/carbanions/free radicals, electrophiles & nucleophiles; Inductive, electromeric, resonance, hyperconjugation; Reaction types (substitution, addition, elimination, rearrangement)"
        )
        addUnit(
            id = "chem_15",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.ORGANIC,
            title = "Hydrocarbons",
            subtopics = "Alkanes (Sawhorse/Newman ethane conformations, halogenation); Alkenes (geometrical isomerism, electrophilic addition, Markownikoff/peroxide, ozonolysis, polymerization); Alkynes (acidic character, additions, polymerization); Aromatic hydrocarbons (benzene aromaticity, electrophilic substitution, halogenation, nitration, Friedel-Crafts, directive influence)"
        )
        addUnit(
            id = "chem_16",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.ORGANIC,
            title = "Organic Compounds Containing Halogens",
            subtopics = "Preparation, properties, C-X bond nature, substitution mechanisms; Uses & environmental effects of chloroform, iodoform, freons, DDT"
        )
        addUnit(
            id = "chem_17",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.ORGANIC,
            title = "Organic Compounds Containing Oxygen",
            subtopics = "Alcohols (1°/2°/3° identification, dehydration), Phenols (acidity, electrophilic substitution, Reimer-Tiemann), Ethers; Aldehydes & Ketones (nucleophilic addition, Grignard, Wolff-Kishner, Clemmensen, α-H acidity, Aldol, Cannizzaro, Haloform, distinguishing tests); Carboxylic acids (acidic strength)"
        )
        addUnit(
            id = "chem_18",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.ORGANIC,
            title = "Organic Compounds Containing Nitrogen",
            subtopics = "Amines (nomenclature, classification, structure, basic character, 1°/2°/3° identification); Diazonium salts & synthetic importance"
        )
        addUnit(
            id = "chem_19",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.ORGANIC,
            title = "Biomolecules",
            subtopics = "Carbohydrates (aldoses/ketoses, glucose, fructose, sucrose, lactose, maltose); Proteins (α-amino acids, peptide bond, 1°/2°/3°/4° structure, denaturation, enzymes); Vitamins; Nucleic acids (DNA & RNA); Hormones intro"
        )
        addUnit(
            id = "chem_20",
            subject = Subject.CHEMISTRY,
            branch = ChemistryBranch.ORGANIC,
            title = "Principles Related to Practical Chemistry",
            subtopics = "Detection of N/S/halogens & functional groups; Preparation of Mohr's salt, potash alum, acetanilide, p-nitroacetanilide, aniline yellow, iodoform; Titrations (oxalic acid/Mohr's salt vs KMnO₄); Qualitative salt analysis (cations & anions); Enthalpy of CuSO₄ solution & neutralization, lyophilic/lyophobic sols, iodide + H₂O₂ kinetics"
        )
    }
}
