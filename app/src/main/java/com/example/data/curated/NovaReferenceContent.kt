package com.example.data.curated

import com.example.data.model.DailyLearningItem
import com.example.data.model.FinancialTerm
import com.example.data.model.FutureTechBrief
import com.example.data.model.NewsCategory
import com.example.data.model.SpaceAgencyProfile
import com.example.data.model.StartupIdea
import java.util.Calendar

/**
 * Verified educational reference guides, agency overviews, and clearly labeled
 * AI-generated startup idea templates. Never presents rumors as confirmed news.
 */
object NovaReferenceContent {

    val spaceAgencies: List<SpaceAgencyProfile> = listOf(
        SpaceAgencyProfile(
            id = "nasa",
            name = "NASA",
            fullName = "National Aeronautics and Space Administration",
            country = "United States",
            founded = "1958",
            officialUrl = "https://www.nasa.gov",
            queryKeyword = "NASA",
            activeProjects = listOf(
                "Artemis Lunar Exploration Program",
                "James Webb Space Telescope (JWST) Deep-Field Science",
                "Mars Perseverance & Curiosity Surface Operations",
                "International Space Station (ISS) Low-Earth Orbit Research"
            ),
            testingTech = listOf(
                "SLS & Orion deep-space crew systems",
                "Next-gen nuclear thermal propulsion research (DRACO)",
                "Laser optical deep-space communications (DSOC)"
            ),
            upcomingMissions = listOf(
                "Artemis II crewed lunar flyby (confirmed program)",
                "Europa Clipper cruise to Jupiter's icy moon (launched Oct 2024)",
                "Nancy Grace Roman Space Telescope (in development)"
            ),
            recentDiscoveries = listOf(
                "JWST continues resolving early galaxies and exoplanet atmospheres",
                "OSIRIS-REx returned Bennu asteroid samples rich in organic compounds"
            ),
            futureGoals = listOf(
                "Sustainable human presence at the lunar south pole",
                "Mars sample return architecture and eventual crewed Mars missions"
            ),
            behindTheMissionTitle = "How Artemis Navigates to the Moon",
            behindTheMissionSteps = listOf(
                "1. Heavy Lift: SLS launches the Orion spacecraft into Earth parking orbit.",
                "2. Trans-Lunar Injection: The upper stage fires at peak speed to swing toward the Moon's gravity well.",
                "3. Gravity Capture: Orion loops into a distant retrograde or free-return trajectory to conserve fuel.",
                "4. Skip Re-entry: Returning at ~40,000 km/h, Orion's heat shield skips briefly off the atmosphere to safely slow down before splashdown."
            ),
            verificationNote = "Program status reflects published NASA roadmaps; exact launch dates shift with readiness reviews."
        ),
        SpaceAgencyProfile(
            id = "isro",
            name = "ISRO",
            fullName = "Indian Space Research Organisation",
            country = "India",
            founded = "1969",
            officialUrl = "https://www.isro.gov.in",
            queryKeyword = "ISRO",
            activeProjects = listOf(
                "Gaganyaan Human Spaceflight Program",
                "Aditya-L1 Solar Observatory at Sun-Earth L1",
                "NavIC Regional Navigation Constellation",
                "NISAR Dual-Frequency Radar Satellite (with NASA)"
            ),
            testingTech = listOf(
                "RLV-TD reusable winged landing experiments (Pushpak)",
                "Semi-cryogenic rocket engine development",
                "Orbital docking demonstrations (SpaDeX)"
            ),
            upcomingMissions = listOf(
                "Gaganyaan uncrewed test flights prior to crewed launch (confirmed)",
                "Chandrayaan-4 lunar sample return concept (approved study)",
                "Shukrayaan Venus orbiter mission (approved by Gov. of India)"
            ),
            recentDiscoveries = listOf(
                "Chandrayaan-3 confirmed sulfur and thermal soil gradients near the lunar south pole",
                "Aditya-L1 tracks coronal mass ejections to strengthen space-weather forecasting"
            ),
            futureGoals = listOf(
                "Indian crewed orbital flight and Bharatiya Antariksha Station (BAS) roadmap",
                "Cost-effective global small-satellite launch leadership via SSLV"
            ),
            behindTheMissionTitle = "How ISRO Reaches Orbit Efficiently",
            behindTheMissionSteps = listOf(
                "1. Orbit Raising: Instead of one giant burn, probes start in an elliptical Earth orbit and fire near perigee (Oberth effect) multiple times.",
                "2. Slingshot Transfer: Once velocity crosses escape threshold, the probe coasts toward lunar or interplanetary gravity.",
                "3. Precision Braking: Retro-burns at target arrival slow the spacecraft into a circular mapping or landing orbit."
            ),
            verificationNote = "Based on public ISRO announcements; Gaganyaan and BAS timelines depend on flight-safety milestones."
        ),
        SpaceAgencyProfile(
            id = "spacex",
            name = "SpaceX",
            fullName = "Space Exploration Technologies Corp.",
            country = "United States",
            founded = "2002",
            officialUrl = "https://www.spacex.com",
            queryKeyword = "SpaceX",
            activeProjects = listOf(
                "Falcon 9 & Falcon Heavy reusable orbital launches",
                "Starlink global low-Earth orbit broadband constellation",
                "Crew Dragon ISS astronaut transportation",
                "Starship Super Heavy integrated flight test campaign"
            ),
            testingTech = listOf(
                "Raptor full-flow staged combustion methalox engines",
                "Booster catch & thermal-tile reentry systems on Starship",
                "Orbital cryogenic propellant transfer demonstrations"
            ),
            upcomingMissions = listOf(
                "High-cadence Falcon 9 commercial & Starlink launches",
                "Continued Starship orbital & landing test flights",
                "Starship Human Landing System (HLS) demo for NASA Artemis"
            ),
            recentDiscoveries = listOf(
                "Demonstrated routine orbital booster reuse exceeding 20+ flights per core",
                "Achieved Mechazilla launch-tower booster catch milestones"
            ),
            futureGoals = listOf(
                "Rapid, full reusability to lower cost per kilogram to orbit",
                "Lunar lander delivery and long-term Mars transport architecture"
            ),
            behindTheMissionTitle = "How a Falcon 9 Lands Back Upright",
            behindTheMissionSteps = listOf(
                "1. Stage Separation: After pushing the payload high and fast, the first stage separates and flips using cold-gas thrusters.",
                "2. Entry Burn: Three Merlin engines briefly fire to shield the booster from hypersonic atmospheric heating.",
                "3. Grid Fin Guidance: Titanium fins steer precisely toward the drone ship or landing pad.",
                "4. Hoverslam: A single engine fires at the last seconds to zero vertical velocity just as landing legs unfold."
            ),
            verificationNote = "Operational manifests come from Launch Library 2; Mars settlement dates are aspirational company targets."
        ),
        SpaceAgencyProfile(
            id = "esa",
            name = "ESA",
            fullName = "European Space Agency",
            country = "Europe (22 Member States)",
            founded = "1975",
            officialUrl = "https://www.esa.int",
            queryKeyword = "ESA",
            activeProjects = listOf(
                "Euclid Dark Universe Space Telescope",
                "JUICE mission cruising to Jupiter's icy moons",
                "Copernicus Earth Observation satellites (Sentinel series)",
                "Ariane 6 & Vega-C European launch vehicle fleet"
            ),
            testingTech = listOf(
                "Reusable Themis demonstrator stage",
                "Space-debris active removal technologies (ClearSpace-1)"
            ),
            upcomingMissions = listOf(
                "Hera planetary defense mission visiting asteroid Dimorphos",
                "Ariel exoplanet atmosphere survey telescope (in development)"
            ),
            recentDiscoveries = listOf(
                "Euclid released ultra-wide cosmic atlases mapping millions of galaxies",
                "Gaia created the most detailed 3D star map of the Milky Way"
            ),
            futureGoals = listOf(
                "Independent European launch access and climate monitoring leadership",
                "LISA space-based gravitational wave observatory (planned 2030s)"
            ),
            behindTheMissionTitle = "How Euclid Maps Invisible Dark Matter",
            behindTheMissionSteps = listOf(
                "1. Deep Survey: Euclid images billions of galaxies out to 10 billion light-years.",
                "2. Gravitational Lensing: Massive invisible dark matter bends light rays slightly, distorting galaxy shapes.",
                "3. 3D Reconstruction: Comparing those distortions reveals the cosmic web structure."
            ),
            verificationNote = "Reflects official ESA program documentation."
        ),
        SpaceAgencyProfile(
            id = "jaxa",
            name = "JAXA",
            fullName = "Japan Aerospace Exploration Agency",
            country = "Japan",
            founded = "2003",
            officialUrl = "https://global.jaxa.jp",
            queryKeyword = "JAXA",
            activeProjects = listOf(
                "H3 next-generation launch vehicle operations",
                "XRISM X-ray astrophysics telescope (with NASA)",
                "Hayabusa2 extended asteroid flyby mission"
            ),
            testingTech = listOf(
                "Pinpoint optical terrain-relative lunar landing",
                "High-efficiency ion propulsion for deep-space probes"
            ),
            upcomingMissions = listOf(
                "MMX (Martian Moons eXploration) sample return from Phobos (confirmed)",
                "BepiColombo Mercury orbit insertion (joint with ESA)"
            ),
            recentDiscoveries = listOf(
                "SLIM achieved historic pinpoint landing accuracy within ~55m on the Moon",
                "Ryugu asteroid samples revealed pristine early solar system water chemistry"
            ),
            futureGoals = listOf(
                "Lunar polar water prospecting (LUPEX with ISRO)",
                "Sustainable crewed pressurized lunar rover for Artemis"
            ),
            behindTheMissionTitle = "How Pinpoint Landing Works (SLIM)",
            behindTheMissionSteps = listOf(
                "1. Vision Matching: Cameras photograph craters during descent and compare them to onboard maps in real time.",
                "2. Obstacle Avoidance: Software selects a rock-free slope instead of landing blindly.",
                "3. Precision Touchdown: Thrusters cancel sideways drift to hit a ~100m target zone."
            ),
            verificationNote = "Verified public JAXA roadmap."
        ),
        SpaceAgencyProfile(
            id = "cnsa",
            name = "CNSA",
            fullName = "China National Space Administration",
            country = "China",
            founded = "1993",
            officialUrl = "https://www.cnsa.gov.cn",
            queryKeyword = "CNSA",
            activeProjects = listOf(
                "Tiangong modular orbital space station",
                "Chang'e lunar exploration program",
                "Tianwen planetary missions"
            ),
            testingTech = listOf(
                "Heavy-lift Long March 10 crewed lunar rocket",
                "Far-side lunar relay communication satellites (Queqiao-2)"
            ),
            upcomingMissions = listOf(
                "Chang'e-7 lunar south pole scout mission",
                "Tianwen-2 near-Earth asteroid sample return"
            ),
            recentDiscoveries = listOf(
                "Chang'e-6 returned the first-ever samples from the Moon's far side",
                "Zhurong rover mapped layered subsurface structures on Mars"
            ),
            futureGoals = listOf(
                "Crewed lunar landing before 2030 (stated national goal)",
                "International Lunar Research Station (ILRS) cooperation"
            ),
            behindTheMissionTitle = "Why the Lunar Far Side Needs a Relay Satellite",
            behindTheMissionSteps = listOf(
                "1. Radio Block: The Moon's solid body blocks direct radio signals between the far side and Earth.",
                "2. Halo Orbit: A relay satellite hovers beyond the Moon (Earth-Moon L2 point) seeing both sides at once.",
                "3. Two-Way Bridge: Commands and high-resolution science bounce cleanly around the Moon."
            ),
            verificationNote = "Summarized from publicly announced CNSA missions."
        ),
        SpaceAgencyProfile(
            id = "blueorigin",
            name = "Blue Origin",
            fullName = "Blue Origin Enterprises",
            country = "United States",
            founded = "2000",
            officialUrl = "https://www.blueorigin.com",
            queryKeyword = "Blue Origin",
            activeProjects = listOf(
                "New Glenn heavy-lift reusable orbital rocket",
                "New Shepard suborbital research & tourism flights",
                "Blue Moon lunar lander development (Artemis)"
            ),
            testingTech = listOf(
                "BE-4 LNG/LOX rocket engines",
                "Solar-cell manufacturing from simulated lunar regolith (Blue Alchemist)"
            ),
            upcomingMissions = listOf(
                "New Glenn operational orbital launches & booster recovery",
                "Blue Moon Mark 1 uncrewed lunar cargo demonstrator"
            ),
            recentDiscoveries = listOf(
                "Completed multiple BE-4 engine deliveries for Vulcan & New Glenn rockets"
            ),
            futureGoals = listOf(
                "Commercial low-Earth orbit station infrastructure (Orbital Reef concept)",
                "Reusable lunar access economy"
            ),
            behindTheMissionTitle = "How BE-4 Uses Liquefied Natural Gas",
            behindTheMissionSteps = listOf(
                "1. Clean Burn: Methane leaves less soot than kerosene, making engine reuse faster.",
                "2. Oxygen-Rich Cycle: Hot oxygen-rich gas spins the main turbopump before entering the combustion chamber.",
                "3. Throttle Control: Deep throttling lets the heavy booster slow gently for marine barge landings."
            ),
            verificationNote = "Public milestones only; commercial station timelines remain subject to funding & contracts."
        )
    )

    val financialTerms: List<FinancialTerm> = listOf(
        FinancialTerm(
            "Repo Rate",
            "The interest rate at which India's central bank (RBI) lends short-term money to commercial banks.",
            "When RBI lowers the repo rate, home loans and business EMIs usually become cheaper over time."
        ),
        FinancialTerm(
            "GDP Growth",
            "The percentage change in the total value of goods and services produced inside a country over a year.",
            "If India's GDP grows 6.5%, the economy is producing 6.5% more real value than the previous year."
        ),
        FinancialTerm(
            "Inflation (CPI)",
            "How fast everyday prices for groceries, fuel, rent, and services are rising compared to last year.",
            "5% inflation means an item costing ₹100 last year averages ₹105 today."
        ),
        FinancialTerm(
            "Market Cap",
            "Total stock-market value of a company: current share price multiplied by total shares.",
            "1 million shares at ₹500 each equals a ₹50 crore market cap."
        ),
        FinancialTerm(
            "P/E Ratio",
            "Price-to-Earnings ratio measures how many years of current profit investors are paying per share.",
            "High P/E often means investors expect rapid future growth; low P/E can mean slower growth or undervaluation."
        ),
        FinancialTerm(
            "Fiscal Deficit",
            "The gap when a government spends more money than it collects in taxes and revenues in a year.",
            "Governments bridge the deficit by issuing bonds that banks and pension funds buy."
        )
    )

    val futureTechBriefs: List<FutureTechBrief> = listOf(
        FutureTechBrief(
            id = "ft_quantum_ec",
            title = "Fault-Tolerant Quantum Error Correction",
            stage = "Active R&D • Lab Milestones",
            whatIsIt = "Encoding quantum information across dozens of noisy physical qubits so errors can be detected and corrected faster than they build up.",
            whoDevelopedIt = "Research groups including Google Quantum AI, IBM, Microsoft, Quantinuum, and academic labs worldwide.",
            howItWorks = "Stabilizer codes continuously measure parity relationships between neighbor qubits without collapsing the protected logical state.",
            problemSolved = "Today's quantum chips lose coherence quickly, blocking useful chemistry and materials simulations.",
            futureImpact = "Could unlock new battery electrolytes, fertilizer catalysts, and cryptography testing over the next decade.",
            referenceUrl = "https://arxiv.org/list/quant-ph/recent"
        ),
        FutureTechBrief(
            id = "ft_solid_state",
            title = "Solid-State EV Batteries",
            stage = "Pilot Production",
            whatIsIt = "Batteries that replace flammable liquid electrolyte with a solid ceramic, sulfide, or polymer conductor.",
            whoDevelopedIt = "Toyota, QuantumScape, CATL, Samsung SDI, Solid Power, and university spinoffs.",
            howItWorks = "Solid ions still shuttle lithium between electrodes while blocking dendrite needles that cause short circuits.",
            problemSolved = "Reduces fire risk, boosts energy density per kilogram, and enables faster charging cycles.",
            futureImpact = "Lighter electric vehicles, longer ranges, and safer electric aviation prototypes.",
            referenceUrl = "https://www.sciencedaily.com/news/matter_energy/batteries/"
        ),
        FutureTechBrief(
            id = "ft_humanoid_vla",
            title = "Vision-Language-Action Robotics",
            stage = "Commercial Pilots",
            whatIsIt = "AI models that see through cameras, understand plain-language instructions, and output direct robotic joint motions.",
            whoDevelopedIt = "Research teams across academia, robotics labs, and industrial automation companies.",
            howItWorks = "Multimodal transformers map video frames and text goals straight into smooth motor trajectories.",
            problemSolved = "Traditional robots break whenever an object shifts a few centimeters; VLA models adapt in real time.",
            futureImpact = "Flexible warehouse logistics, hazardous-environment maintenance, and assistive eldercare.",
            referenceUrl = "https://arxiv.org/list/cs.RO/recent"
        )
    )

    val startupIdeas: List<StartupIdea> = listOf(
        StartupIdea(
            id = "idea_solar_clinic",
            title = "Hyperlocal Solar & EV Maintenance Network",
            sector = "Clean Energy & Climate",
            isLowBudget = true,
            isAiGeneratedIdea = true,
            concept = "A subscription service connecting trained local technicians with rooftop solar owners and small EV fleet operators for preventive cleaning, inverter checks, and warranty audits.",
            problemSolved = "Rooftop solar panels lose 15–25% output from dust and loose wiring, yet small owners rarely have reliable maintenance plans.",
            targetCustomers = "Residential societies, schools, cold-storage units, and Tier-2/3 commercial rooftops.",
            requiredSkills = listOf("Basic electrical diagnostics", "WhatsApp/CRM ops", "Local B2B sales"),
            startingBudget = "₹1.5L – ₹4L (approx. $1,800 – $4,800)",
            budgetAssumptions = "Assumes solo founder + 2 part-time technicians, cleaning kit, clamp meter, thermal camera rental, and minimal software tools.",
            validationPlan = "Visit 25 solar rooftops in one pincode, offer a free efficiency inspection, and measure how many convert to a ₹499/month care plan.",
            mvpPlan = "Google Form booking + automated WhatsApp photo reports before and after cleaning, tracked in a simple spreadsheet.",
            revenueModels = listOf("Annual maintenance subscription", "One-time inverter/panel audit fee", "Commission on replacement parts"),
            challengesAndRisks = listOf("High monsoon seasonality", "Technician retention", "Warranty liability if panels are damaged"),
            scalingStrategy = "Standardize technician checklists, bundle insurance inspections, and expand pincode-by-pincode via solar installer partnerships."
        ),
        StartupIdea(
            id = "idea_vernacular_docs",
            title = "Vernacular Compliance & Invoice Assistant",
            sector = "B2B SaaS / India SMEs",
            isLowBudget = true,
            isAiGeneratedIdea = true,
            concept = "Voice-first mobile workflow helping small kirana shops, clinics, and distributors turn spoken regional-language notes into GST-ready invoices and reminder messages.",
            problemSolved = "Many SME owners find desktop accounting tools slow and intimidating, losing cash flow to delayed payment follow-ups.",
            targetCustomers = "Independent wholesalers, pharmacies, tutors, and service contractors across India.",
            requiredSkills = listOf("Mobile UI design", "Speech-to-text integration", "GST billing rules"),
            startingBudget = "₹80K – ₹2.5L (approx. $950 – $3,000)",
            budgetAssumptions = "Bootstrapped developer build covering cloud hosting, speech API usage, and local market onboarding visits.",
            validationPlan = "Shadow 15 local shopkeepers during closing time and test whether voice-generated PDFs save 30+ minutes daily.",
            mvpPlan = "Simple Android screen: record 10-second Hindi/regional note -> review editable invoice -> share PDF via WhatsApp.",
            revenueModels = listOf("Freemium (20 invoices/mo free, ₹199/mo Pro)", "CA firm white-label dashboards"),
            challengesAndRisks = listOf("Background shop noise hurting accuracy", "Low willingness to pay without proven time savings", "Intense competition from legacy ledger apps"),
            scalingStrategy = "Partner with local Chartered Accountants who manage dozens of small businesses each."
        ),
        StartupIdea(
            id = "idea_drone_agri",
            title = "Crop-Stress Thermal Snapshot Service",
            sector = "AgriTech & Robotics",
            isLowBudget = false,
            isAiGeneratedIdea = true,
            concept = "Pay-per-acre drone scanning service flagging early irrigation leaks and fungal stress weeks before crops show visible yellowing.",
            problemSolved = "Farmers often over-spray pesticides uniformly instead of treating only affected patches.",
            targetCustomers = "Orchards, vineyards, large vegetable growers, and farmer producer organizations (FPOs).",
            requiredSkills = listOf("DGCA-certified drone piloting", "Multispectral map interpretation", "Agronomy partnerships"),
            startingBudget = "₹6L – ₹12L (approx. $7,200 – $14,500)",
            budgetAssumptions = "Includes commercial agricultural drone lease/purchase, battery packs, certification, and mapping software.",
            validationPlan = "Run pilot scans on 3 cooperative farms during peak season and compare chemical spend against untreated control plots.",
            mvpPlan = "Deliver simple color-coded PDF stress maps with voice notes explaining exactly which corner needs attention.",
            revenueModels = listOf("Per-acre seasonal scan fee", "Subscription bundle with local agronomy input shops"),
            challengesAndRisks = listOf("Regulatory flight clearances", "Weather windows", "Hardware repair downtime"),
            scalingStrategy = "Train rural entrepreneurs on a franchise kit model after proving unit economics in one district."
        )
    )

    val dailyLearningDeck: List<DailyLearningItem> = listOf(
        DailyLearningItem(
            id = "learn_sci",
            topic = "Science Fact",
            category = NewsCategory.SCIENCE,
            title = "Why Glass Is Neither a Simple Solid Nor a Flowing Liquid",
            simpleExplanation = "Glass is an amorphous solid — its atoms are locked in place like a solid, yet arranged randomly like a snapshot of a liquid.",
            whyItMatters = "Amorphous materials resist cracking uniformly and power fiber-optic internet cables and OLED displays.",
            realWorldExample = "Ancient cathedral windows are thicker at the bottom because of medieval blowing techniques, not because glass 'flows' downward.",
            funFact = "Metallic glass alloys can be stronger than steel while flexing like elastic!",
            furtherReadingUrl = "https://www.sciencedaily.com/news/matter_energy/materials_science/"
        ),
        DailyLearningItem(
            id = "learn_space",
            topic = "Space Fact",
            category = NewsCategory.SPACE,
            title = "Why Astronauts Float (It Isn't Zero Gravity!)",
            simpleExplanation = "At the Space Station's altitude (~400 km), Earth's gravity is still ~89% as strong as on the ground. Astronauts float because they are falling sideways around Earth at 27,600 km/h.",
            whyItMatters = "Understanding orbital free-fall explains how GPS, weather satellites, and ISS experiments stay aloft with zero fuel.",
            realWorldExample = "Throw a ball faster and faster — once it moves fast enough that Earth curves away at the same rate it falls, it orbits forever.",
            funFact = "Astronauts witness ~16 sunrises and sunsets every 24 hours.",
            furtherReadingUrl = "https://www.nasa.gov/learning-resources/"
        ),
        DailyLearningItem(
            id = "learn_ai",
            topic = "AI Discovery",
            category = NewsCategory.AI,
            title = "How Attention Layers Let AI Understand Context",
            simpleExplanation = "Instead of reading words strictly one by one, Transformer models compare every word in a sentence against every other word simultaneously to find relationships.",
            whyItMatters = "Self-attention unlocked modern translation, protein folding (AlphaFold), code generation, and multimodal reasoning.",
            realWorldExample = "In 'The bank flooded after rain' vs 'The bank approved the loan', attention scores connect 'bank' to 'flooded' or 'loan'.",
            funFact = "The landmark 2017 paper was titled 'Attention Is All You Need' and changed computing globally.",
            furtherReadingUrl = "https://arxiv.org/abs/1706.03762"
        ),
        DailyLearningItem(
            id = "learn_biz",
            topic = "Business Concept",
            category = NewsCategory.BUSINESS,
            title = "Network Effects: Why Some Products Snowball",
            simpleExplanation = "A product has a network effect when every new user automatically makes it more valuable for everyone else already using it.",
            whyItMatters = "Strong network effects defend startups from well-funded copycats far better than advertising alone.",
            realWorldExample = "UPI in India exploded because merchants joined where customers already paid, and customers joined where merchants accepted it.",
            funFact = "Marketplaces enjoy 'two-sided' network effects linking buyers and sellers.",
            furtherReadingUrl = "https://www.worldbank.org/en/topic/digitaldevelopment"
        ),
        DailyLearningItem(
            id = "learn_tech",
            topic = "Technology",
            category = NewsCategory.TECH,
            title = "What '3nm' Really Means Inside Your Phone Chip",
            simpleExplanation = "Modern chip labels like '3nm' describe transistor density generations rather than a literal ruler width of one wire — packing tens of billions of tiny switches onto a thumbnail.",
            whyItMatters = "Smaller, denser transistors cut battery drain while boosting AI and camera processing speeds.",
            realWorldExample = "Today's flagship smartphone silicon contains more transistors than entire room-sized supercomputers from the 1990s.",
            funFact = "EUV lithography machines etch circuits using tin droplets vaporized by lasers 50,000 times per second.",
            furtherReadingUrl = "https://www.ieee.org"
        ),
        DailyLearningItem(
            id = "learn_world",
            topic = "World Development",
            category = NewsCategory.POLITICS,
            title = "How Submarine Cables Carry 99% of Global Internet",
            simpleExplanation = "Despite satellite hype, almost all intercontinental video calls, bank transfers, and cloud traffic travel as laser pulses inside garden-hose-thick fiber cables resting on the ocean floor.",
            whyItMatters = "Maritime chokepoints like the Red Sea and Strait of Malacca directly affect global economic resilience.",
            realWorldExample = "India connects to Europe, Africa, and East Asia primarily through landing stations in Mumbai and Chennai.",
            funFact = "Sharks occasionally bite test cables, so deep segments are wrapped in Kevlar-like armor.",
            furtherReadingUrl = "https://www.submarinecablemap.com"
        )
    )

    fun startupIdeaOfTheDay(): StartupIdea {
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return startupIdeas[dayIndex % startupIdeas.size]
    }
}
