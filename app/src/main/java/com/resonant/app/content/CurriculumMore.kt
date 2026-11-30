package com.resonant.app.content

/**
 * Second wave of lessons grouped by subject and grade (see [Curriculum]): four more lessons each for Biology,
 * Physics and Chemistry, grades 7 to 9, with a quiz for each. Same shape as [CurriculumContent]: five sections,
 * the last one "Key takeaway", short sentences, no symbols, numbers written as words.
 *
 * Unlike [CurriculumContent], this file may hold several lessons for the same subject and grade, so it is
 * not part of that object's one-lesson-per-subject-and-grade tests.
 *
 * These are original summaries of common topics, NOT text from an Albanian textbook. The topics and the grade
 * given to each are provisional: a teacher must check them against the current program for that grade before
 * anything is called curriculum-aligned.
 *
 * Section keywords follow the rule in [LessonSection]: extra words a person might use when asking, never
 * question words (what, how, why, when, where, who, which).
 */
object CurriculumMore {

    private fun section(id: String, title: String, keywords: List<String>, vararg sentences: String) =
        LessonSection(
            id = id,
            title = title,
            units = sentences.mapIndexed { i, text -> SemanticUnit("${id}u${i + 1}", text) },
            keywords = keywords
        )

    private val takeawayWords =
        listOf("summary", "summarize", "summarise", "recap", "takeaway", "remember", "important", "conclusion", "key", "main")

    private val introWords = listOf("define", "definition", "meaning", "mean", "overview", "intro", "basics", "beginner")

    private fun q(id: String, prompt: String, correct: Int, explanation: String, vararg options: String) = QuizQuestion(
        id = id,
        prompt = SemanticUnit("${id}_prompt", prompt),
        options = options.mapIndexed { i, text -> QuizOption('A' + i, text) },
        correctIndex = correct,
        explanation = explanation
    )

    // ------------------------------------------------------------------ Biology, grade 7: bones and muscles

    val bonesMusclesLesson = Lesson(
        id = "lesson_bones_muscles",
        title = "Bones and Muscles",
        subject = "Biology",
        grade = 7,
        sections = listOf(
            section("s1", "What the skeleton does", introWords + listOf("skeleton", "bone", "bones", "support", "protect", "marrow"),
                "The skeleton is the frame of the body. An adult human skeleton has two hundred and six bones.",
                "It does four jobs. It holds the body up, it protects soft organs, it lets us move, and it makes blood cells.",
                "The skull protects the brain, and the ribs protect the heart and lungs. Blood cells are made inside the soft marrow in the middle of some bones.",
                "Bones also store minerals such as calcium."),
            section("s2", "Joints",
                listOf("joint", "joints", "hinge", "knee", "elbow", "shoulder", "hip", "ligament", "ligaments", "cartilage"),
                "A joint is a place where two bones meet.",
                "A hinge joint, like the knee or the elbow, moves back and forth, like a door.",
                "A ball and socket joint, like the shoulder or the hip, can move in many directions.",
                "Ligaments are strong bands that hold bones together at a joint. Cartilage is a smooth, springy material that cushions the ends of the bones."),
            section("s3", "Muscles",
                listOf("muscle", "muscles", "tendon", "tendons", "biceps", "triceps", "contract", "relax", "pair", "pairs", "pull"),
                "Muscles make the body move. A muscle can only pull. It can never push.",
                "A tendon is a tough cord that joins a muscle to a bone.",
                "Because muscles only pull, they work in pairs. In the upper arm, the biceps and the triceps work as a pair.",
                "When the biceps contracts, it gets shorter and bends the arm, while the triceps relaxes. To straighten the arm, the triceps contracts and the biceps relaxes."),
            section("s4", "Looking after bones and muscles",
                listOf("healthy", "calcium", "vitamin", "exercise", "diet", "posture", "strong", "sleep", "protein"),
                "Foods with calcium, such as milk, cheese, and leafy green vegetables, help bones stay strong.",
                "The body also needs vitamin D to use calcium well. The skin makes vitamin D when it is in sunlight.",
                "Regular exercise makes muscles stronger. Exercise where the legs carry your weight, like walking or running, also helps bones grow strong.",
                "Good posture, enough sleep, and a balanced diet with protein all help the body repair and build muscle."),
            section("s5", "Key takeaway", takeawayWords,
                "The skeleton supports the body, protects organs, allows movement, and makes blood cells.",
                "Bones meet at joints. Muscles pull on bones through tendons, and they work in pairs.",
                "Healthy food, sunlight, and exercise keep bones and muscles strong.")
        )
    )

    val bonesMusclesQuiz = QuizSet(
        id = "quiz_bones_muscles",
        title = "Bones and muscles",
        category = Curriculum.categoryFor("Biology", 7),
        subject = "Biology",
        grade = 7,
        questions = listOf(
            q("bm_q1", "How many bones does an adult human skeleton have?", 2,
                "An adult human skeleton has two hundred and six bones.",
                "One hundred and six", "Three hundred", "Two hundred and six", "Fifty"),
            q("bm_q2", "What joins a muscle to a bone?", 0,
                "A tendon is a tough cord that joins a muscle to a bone. Ligaments join bone to bone.",
                "A tendon", "A ligament", "Cartilage", "Marrow"),
            q("bm_q3", "What happens in the arm when the biceps contracts?", 3,
                "When the biceps contracts, it gets shorter and bends the arm, while the triceps relaxes.",
                "The arm straightens", "The triceps contracts too", "Nothing happens", "The arm bends"),
            q("bm_q4", "Which of these is a ball and socket joint?", 1,
                "The shoulder and the hip are ball and socket joints. They move in many directions.",
                "The knee", "The shoulder", "The elbow", "The skull")
        )
    )

    // ------------------------------------------------------------------ Biology, grade 8: breathing

    val breathingLesson = Lesson(
        id = "lesson_breathing",
        title = "Breathing and the Lungs",
        subject = "Biology",
        grade = 8,
        sections = listOf(
            section("s1", "Why we breathe", introWords + listOf("breathe", "breathing", "oxygen", "respiration", "energy", "carbon", "dioxide"),
                "Every cell in the body needs oxygen to release energy from food.",
                "When cells release energy, they make carbon dioxide as a waste gas.",
                "Breathing brings fresh oxygen into the body and takes carbon dioxide out."),
            section("s2", "The path of the air",
                listOf("windpipe", "trachea", "bronchi", "bronchus", "bronchioles", "alveoli", "airway", "path", "nose", "lungs"),
                "Air enters through the nose or the mouth and goes down the windpipe, which is also called the trachea.",
                "The windpipe splits into two tubes called bronchi, one for each lung.",
                "Inside each lung, the bronchi divide into smaller and smaller tubes called bronchioles.",
                "At the end of the smallest tubes are millions of tiny air sacs called alveoli."),
            section("s3", "Gas exchange",
                listOf("exchange", "gas", "gases", "blood", "capillary", "capillaries", "diffuse", "diffusion", "surface"),
                "Gas exchange happens in the alveoli. Their walls are very thin, and each one is wrapped in tiny blood vessels.",
                "Oxygen passes from the air in the alveoli into the blood. Carbon dioxide passes the other way, from the blood into the air.",
                "Red blood cells then carry the oxygen around the body.",
                "There are so many alveoli that together they give a huge surface area, which makes the exchange fast."),
            section("s4", "How we breathe in and out",
                listOf("diaphragm", "ribs", "inhale", "exhale", "muscle", "chest", "smoking", "exercise"),
                "The diaphragm is a large muscle under the lungs. The muscles between the ribs help too.",
                "To breathe in, the diaphragm contracts and moves down, and the ribs move up and out. The chest space gets bigger, and air flows in.",
                "To breathe out, the diaphragm relaxes and the ribs move down and in. The chest space gets smaller, and air is pushed out.",
                "During exercise we breathe faster and deeper, because the muscles need more oxygen. Smoking damages the lungs and makes breathing harder."),
            section("s5", "Key takeaway", takeawayWords,
                "We breathe to bring oxygen in and carry carbon dioxide out.",
                "Air travels through the windpipe, the bronchi, and the bronchioles to the alveoli.",
                "Gas exchange happens in the alveoli, and the diaphragm and rib muscles move the air in and out.")
        )
    )

    val breathingQuiz = QuizSet(
        id = "quiz_breathing",
        title = "Breathing and the lungs",
        category = Curriculum.categoryFor("Biology", 8),
        subject = "Biology",
        grade = 8,
        questions = listOf(
            q("br_q1", "In which part of the lungs does gas exchange happen?", 1,
                "Gas exchange happens in the alveoli, the tiny air sacs with very thin walls.",
                "The windpipe", "The alveoli", "The ribs", "The bronchi"),
            q("br_q2", "Which large muscle moves down when we breathe in?", 3,
                "The diaphragm contracts and moves down, which makes the chest space bigger.",
                "The biceps", "The heart", "The tongue", "The diaphragm"),
            q("br_q3", "Which gas does the body make as a waste and breathe out?", 0,
                "Cells make carbon dioxide when they release energy, and we breathe it out.",
                "Carbon dioxide", "Oxygen", "Helium", "Only nitrogen"),
            q("br_q4", "Into what does the windpipe split?", 2,
                "The windpipe splits into two bronchi, one going to each lung.",
                "Two alveoli", "Many ribs", "Two bronchi", "Four capillaries")
        )
    )

    // ------------------------------------------------------------------ Biology, grade 8: microbes

    val microbesLesson = Lesson(
        id = "lesson_microbes",
        title = "Bacteria, Viruses, and Staying Healthy",
        subject = "Biology",
        grade = 8,
        sections = listOf(
            section("s1", "Tiny living things", introWords + listOf("microorganism", "microorganisms", "microbe", "microbes", "germ", "germs", "microscope", "fungi"),
                "Microorganisms are living things too small to see without a microscope. The main groups are bacteria, viruses, and some fungi.",
                "They live everywhere: in soil, in water, in the air, and on and inside our bodies.",
                "Most microorganisms are harmless, and many are useful. Only a small number cause disease."),
            section("s2", "Bacteria",
                listOf("bacteria", "bacterium", "antibiotic", "antibiotics", "infection", "yogurt", "gut", "digestion"),
                "Bacteria are single cells. They multiply quickly by dividing in two.",
                "Some bacteria cause illnesses, such as some sore throats and stomach infections.",
                "Other bacteria are helpful. Bacteria in the gut help with digestion, and bacteria are used to make yogurt and some cheeses.",
                "Antibiotics are medicines that kill bacteria. They do not work on viruses, and a doctor should decide when to use them."),
            section("s3", "Viruses",
                listOf("virus", "viruses", "cold", "flu", "influenza", "measles", "cell", "multiply", "vaccine"),
                "Viruses are much smaller than bacteria. A virus cannot multiply on its own. It has to get inside a living cell and use that cell to make copies of itself.",
                "Viruses cause colds, flu, and measles, among other illnesses.",
                "Many scientists do not count viruses as fully alive, because they cannot multiply without a host cell."),
            section("s4", "Staying healthy",
                listOf("hygiene", "wash", "washing", "hands", "soap", "spread", "vaccination", "immune", "clean", "water", "food", "cough"),
                "Germs spread through droplets in the air, through touch, through unclean food or water, and sometimes through animal bites.",
                "Washing your hands with soap, covering coughs and sneezes, drinking clean water, and cooking food well all stop germs from spreading.",
                "A vaccine trains the immune system to recognize a germ, so the body can fight it quickly if it appears. Vaccines are one of the most effective tools in medicine."),
            section("s5", "Key takeaway", takeawayWords,
                "Bacteria, viruses, and fungi are tiny. Most are harmless, and many are useful.",
                "Antibiotics treat bacterial infections, not viruses. A virus needs a living cell to make copies.",
                "Washing hands, clean water and food, and vaccines help stop disease from spreading.")
        )
    )

    val microbesQuiz = QuizSet(
        id = "quiz_microbes",
        title = "Bacteria, viruses, and staying healthy",
        category = Curriculum.categoryFor("Biology", 8),
        subject = "Biology",
        grade = 8,
        questions = listOf(
            q("mi_q1", "Antibiotics are used to treat infections caused by what?", 2,
                "Antibiotics kill bacteria. They do not work on viruses.",
                "Viruses", "Fungus only", "Bacteria", "Dust"),
            q("mi_q2", "What does a virus need in order to make copies of itself?", 0,
                "A virus has to get inside a living cell and use it to make copies.",
                "A living cell", "Sunlight", "Cold water", "A microscope"),
            q("mi_q3", "Which of these is a helpful use of bacteria?", 3,
                "Bacteria are used to make yogurt and some cheeses.",
                "Making colds", "Making noise", "Spoiling food", "Making yogurt"),
            q("mi_q4", "Which everyday habit best helps stop germs from spreading?", 1,
                "Washing hands with soap removes germs and is one of the best ways to prevent infections.",
                "Staying indoors all day", "Washing hands with soap", "Eating more sugar", "Sleeping with the window shut")
        )
    )

    // ------------------------------------------------------------------ Biology, grade 9: inheritance

    val inheritanceLesson = Lesson(
        id = "lesson_inheritance",
        title = "Inheritance and Genes",
        subject = "Biology",
        grade = 9,
        sections = listOf(
            section("s1", "Passing traits on", introWords + listOf("trait", "traits", "inherit", "inherited", "heredity", "parents", "offspring", "genetics"),
                "A trait is a characteristic of a living thing, such as eye color, blood type, or the shape of a leaf.",
                "Many traits are passed from parents to their offspring. This is called inheritance.",
                "Children look like their parents in some ways, but they are never exactly the same. The environment also affects some traits, such as height and weight."),
            section("s2", "DNA, genes, and chromosomes",
                listOf("dna", "gene", "genes", "chromosome", "chromosomes", "nucleus", "instructions", "code"),
                "DNA is a very long molecule that carries the instructions for building and running a living thing.",
                "A gene is a short section of DNA with the instructions for one trait or one protein.",
                "DNA is packed into structures called chromosomes, which are found in the nucleus of a cell.",
                "Most human cells have forty-six chromosomes. A child gets twenty-three from the mother and twenty-three from the father."),
            section("s3", "Dominant and recessive",
                listOf("allele", "alleles", "dominant", "recessive", "version", "versions", "copy", "copies", "show"),
                "Different versions of the same gene are called alleles. A person has two copies of each gene, one from each parent.",
                "A dominant allele shows its trait even when only one copy is present.",
                "A recessive allele shows its trait only when both copies are recessive.",
                "So a recessive trait can skip a generation, and then appear again."),
            section("s4", "Mendel and the pea plants",
                listOf("mendel", "gregor", "pea", "peas", "plant", "plants", "experiment", "experiments", "cross", "ratio"),
                "Gregor Mendel was a monk who lived in the nineteenth century. He studied inheritance by growing thousands of pea plants.",
                "He crossed tall plants with short plants and carefully counted the offspring of each cross.",
                "When he crossed two plants that each carried one tall and one short allele, about three out of four offspring were tall and about one out of four was short.",
                "From patterns like this, Mendel worked out that traits are passed on in separate units. We now call these units genes."),
            section("s5", "Key takeaway", takeawayWords,
                "Traits are passed from parents to offspring through genes, which are sections of DNA on chromosomes.",
                "Each person has two copies of every gene. A dominant allele shows when one copy is present, and a recessive allele needs two.",
                "Gregor Mendel discovered the basic rules of inheritance by studying pea plants.")
        )
    )

    val inheritanceQuiz = QuizSet(
        id = "quiz_inheritance",
        title = "Inheritance and genes",
        category = Curriculum.categoryFor("Biology", 9),
        subject = "Biology",
        grade = 9,
        questions = listOf(
            q("in_q1", "How many chromosomes do most human cells have?", 3,
                "Most human cells have forty-six chromosomes, twenty-three from each parent.",
                "Twenty-three", "Sixty-four", "Ninety-two", "Forty-six"),
            q("in_q2", "What is a gene?", 0,
                "A gene is a short section of DNA with the instructions for one trait or protein.",
                "A short section of DNA", "A type of cell", "A kind of muscle", "A whole chromosome"),
            q("in_q3", "When does a recessive trait show up?", 2,
                "A recessive allele shows its trait only when both copies are recessive.",
                "Whenever one copy is present", "Only in children", "When both copies are recessive", "Never"),
            q("in_q4", "Which scientist studied inheritance using pea plants?", 1,
                "Gregor Mendel counted the offspring of pea plant crosses and found the patterns of inheritance.",
                "Isaac Newton", "Gregor Mendel", "Louis Pasteur", "Marie Curie")
        )
    )

    // ------------------------------------------------------------------ Physics, grade 7: speed and motion

    val speedMotionLesson = Lesson(
        id = "lesson_speed_motion",
        title = "Speed and Motion",
        subject = "Physics",
        grade = 7,
        sections = listOf(
            section("s1", "What is motion?", introWords + listOf("motion", "moving", "position", "reference", "rest", "relative"),
                "An object is in motion when its position changes over time, compared with a reference point.",
                "Whether something is moving depends on what you compare it with.",
                "A passenger sitting on a bus is not moving compared with the bus. But the passenger is moving compared with the road."),
            section("s2", "Speed",
                listOf("speed", "fast", "slow", "distance", "time", "divide", "divided", "metres", "meters", "kilometres", "kilometers", "hour"),
                "Speed tells us how fast something moves. It is the distance travelled divided by the time taken.",
                "Speed is measured in meters per second, or in kilometers per hour.",
                "For example, a runner who covers one hundred meters in twenty seconds has a speed of five meters per second."),
            section("s3", "Finding distance and time",
                listOf("formula", "calculate", "calculation", "multiply", "multiplied", "travel", "travelled", "journey"),
                "The same rule can be turned around. Distance is speed multiplied by time.",
                "Time is distance divided by speed.",
                "A bus that travels at sixty kilometers per hour for two hours covers one hundred and twenty kilometers.",
                "A car that must travel one hundred and fifty kilometers at fifty kilometers per hour needs three hours."),
            section("s4", "Velocity and acceleration",
                listOf("velocity", "acceleration", "accelerate", "decelerate", "direction", "speeding", "slowing", "change"),
                "Velocity is speed in a certain direction. A car moving north at fifty kilometers per hour has a different velocity from a car moving south at the same speed.",
                "Acceleration is any change in velocity. An object accelerates when it speeds up, slows down, or changes direction.",
                "A car driving around a bend at a steady speed is still accelerating, because its direction keeps changing."),
            section("s5", "Key takeaway", takeawayWords,
                "Motion means a change of position compared with a reference point.",
                "Speed equals distance divided by time. Distance equals speed multiplied by time.",
                "Velocity includes direction, and acceleration is any change in velocity.")
        )
    )

    val speedMotionQuiz = QuizSet(
        id = "quiz_speed_motion",
        title = "Speed and motion",
        category = Curriculum.categoryFor("Physics", 7),
        subject = "Physics",
        grade = 7,
        questions = listOf(
            q("sm_q1", "How do you calculate speed?", 0,
                "Speed is the distance travelled divided by the time taken.",
                "Distance divided by time", "Time divided by distance", "Distance plus time", "Distance minus time"),
            q("sm_q2", "A car travels one hundred and fifty kilometers in three hours. What is its average speed?", 2,
                "One hundred and fifty divided by three is fifty, so the speed is fifty kilometers per hour.",
                "Thirty kilometers per hour", "Forty kilometers per hour", "Fifty kilometers per hour", "Four hundred and fifty kilometers per hour"),
            q("sm_q3", "How far does a cyclist go at four meters per second for ten seconds?", 3,
                "Distance is speed multiplied by time. Four times ten is forty meters.",
                "Fourteen meters", "Six meters", "Four meters", "Forty meters"),
            q("sm_q4", "Which of these counts as acceleration?", 1,
                "Acceleration is any change in velocity, including speeding up, slowing down, or changing direction.",
                "Moving at a steady speed in a straight line", "Slowing down", "Standing still", "Staying at rest on a shelf")
        )
    )

    // ------------------------------------------------------------------ Physics, grade 8: heat and temperature

    val heatLesson = Lesson(
        id = "lesson_heat_temperature",
        title = "Heat and Temperature",
        subject = "Physics",
        grade = 8,
        sections = listOf(
            section("s1", "Heat and temperature are different", introWords + listOf("heat", "temperature", "hot", "cold", "thermometer", "celsius", "degrees", "joules", "particles"),
                "Temperature tells us how hot or cold something is. It is measured in degrees Celsius with a thermometer.",
                "All matter is made of particles that are always moving. The hotter something is, the faster its particles move.",
                "Heat is the energy that moves from a hotter object to a colder one. Heat is measured in joules.",
                "Heat always flows from the hotter object to the colder one, never the other way."),
            section("s2", "How heat travels",
                listOf("conduction", "convection", "radiation", "transfer", "touch", "fluid", "sun", "space"),
                "Heat travels in three ways.",
                "In conduction, heat passes through a solid when its particles bump into each other. A metal spoon in hot soup gets hot this way.",
                "In convection, warm liquid or gas rises and cooler liquid or gas sinks, which sets up a flow. This is how a room is heated by a radiator.",
                "In radiation, heat travels as waves and needs no material to carry it. This is how the heat of the Sun crosses empty space to reach Earth."),
            section("s3", "Conductors and insulators",
                listOf("conductor", "conductors", "insulator", "insulators", "metal", "wool", "wood", "plastic", "air", "jacket"),
                "A conductor lets heat pass through easily. Metals are good conductors.",
                "An insulator slows heat down. Wood, plastic, wool, and air are good insulators.",
                "A winter jacket keeps you warm because it traps air, which slows the loss of your body heat.",
                "A cooking pot has a metal base to pass heat to the food, and a plastic handle so it stays cool to hold."),
            section("s4", "Heat and change",
                listOf("expand", "expansion", "contract", "melting", "boiling", "freezing", "point", "points", "bridge", "rail"),
                "When a material is heated, its particles move faster and spread out a little, so most materials expand. When it cools, it contracts.",
                "A liquid thermometer works this way. The liquid inside expands and rises as the temperature goes up.",
                "Engineers leave small gaps in bridges and railway tracks, so they have room to expand in hot weather.",
                "At sea level, water freezes at zero degrees Celsius and boils at one hundred degrees Celsius."),
            section("s5", "Key takeaway", takeawayWords,
                "Temperature measures how hot something is, and heat is energy that flows from hot to cold.",
                "Heat travels by conduction, convection, and radiation.",
                "Metals conduct heat well, insulators slow it down, and most materials expand when heated.")
        )
    )

    val heatQuiz = QuizSet(
        id = "quiz_heat_temperature",
        title = "Heat and temperature",
        category = Curriculum.categoryFor("Physics", 8),
        subject = "Physics",
        grade = 8,
        questions = listOf(
            q("hx_q1", "In which direction does heat flow?", 1,
                "Heat flows from the hotter object to the colder one.",
                "From colder to hotter", "From hotter to colder", "In both directions equally", "It does not flow"),
            q("hx_q2", "How does the heat of the Sun reach Earth through empty space?", 3,
                "Radiation needs no material to carry it, so it can cross empty space.",
                "Conduction", "Convection", "Evaporation", "Radiation"),
            q("hx_q3", "Which of these is a good insulator?", 0,
                "Wool, wood, plastic, and trapped air all slow down the flow of heat.",
                "Wool", "Copper", "Iron", "Aluminum"),
            q("hx_q4", "At what temperature does water boil at sea level?", 2,
                "At sea level, water boils at one hundred degrees Celsius.",
                "Zero degrees Celsius", "Fifty degrees Celsius", "One hundred degrees Celsius", "Two hundred degrees Celsius")
        )
    )

    // ------------------------------------------------------------------ Physics, grade 8: magnets

    val magnetsLesson = Lesson(
        id = "lesson_magnets",
        title = "Magnets and Magnetism",
        subject = "Physics",
        grade = 8,
        sections = listOf(
            section("s1", "What magnets do", introWords + listOf("magnet", "magnets", "magnetic", "attract", "iron", "steel", "nickel", "cobalt", "force"),
                "A magnet attracts some metals. Iron, steel, nickel, and cobalt are magnetic.",
                "Wood, plastic, glass, and most other materials are not magnetic. Copper and aluminum are metals, but they are not attracted by a magnet.",
                "The magnetic force acts at a distance. A magnet can pull on an object without touching it."),
            section("s2", "Poles",
                listOf("pole", "poles", "north", "south", "repel", "attract", "repulsion", "opposite"),
                "Every magnet has two poles, a north pole and a south pole. The force is strongest at the poles.",
                "Opposite poles attract each other. Like poles repel, which means they push apart.",
                "A magnet cannot have just one pole. If you cut a magnet in half, each piece becomes a smaller magnet with its own north and south pole."),
            section("s3", "Magnetic fields",
                listOf("field", "fields", "lines", "filings", "region", "invisible", "compass", "pattern"),
                "A magnetic field is the space around a magnet where its force can be felt.",
                "We draw the field as lines that leave the north pole and curve around to the south pole. The lines are closest together where the field is strongest.",
                "You can see the pattern of a field by sprinkling iron filings on paper placed over a magnet."),
            section("s4", "The Earth and electromagnets",
                listOf("earth", "compass", "needle", "electromagnet", "electromagnets", "coil", "current", "wire", "crane", "motor", "bell"),
                "The Earth acts like a giant magnet and has its own magnetic field. A compass needle is a small magnet that lines up with this field, so it points roughly north.",
                "An electromagnet is a coil of wire wrapped around an iron core. It becomes a magnet when an electric current flows through the wire.",
                "Unlike an ordinary magnet, an electromagnet can be switched on and off, and made stronger with more current or more turns of wire.",
                "Electromagnets are used in cranes that lift scrap metal, in doorbells, and in electric motors."),
            section("s5", "Key takeaway", takeawayWords,
                "Magnets attract iron, steel, nickel, and cobalt. Like poles repel and opposite poles attract.",
                "A magnet is surrounded by a magnetic field. The Earth has one too, which is why a compass works.",
                "An electromagnet is made with an electric current in a coil of wire, and it can be switched off.")
        )
    )

    val magnetsQuiz = QuizSet(
        id = "quiz_magnets",
        title = "Magnets and magnetism",
        category = Curriculum.categoryFor("Physics", 8),
        subject = "Physics",
        grade = 8,
        questions = listOf(
            q("mg_q1", "What happens when two north poles are brought close together?", 2,
                "Like poles repel, so two north poles push each other apart.",
                "They attract", "Nothing happens", "They repel", "They join into one pole"),
            q("mg_q2", "Which of these materials does a magnet attract?", 0,
                "Iron is magnetic. Wood, plastic, and glass are not.",
                "Iron", "Wood", "Plastic", "Glass"),
            q("mg_q3", "A compass needle lines up with what?", 3,
                "The needle is a small magnet, and it lines up with the Earth's magnetic field.",
                "The Sun", "The wind", "The nearest mountain", "The Earth's magnetic field"),
            q("mg_q4", "What do you need to make an electromagnet?", 1,
                "An electromagnet is a coil of wire, usually around an iron core, with an electric current flowing through it.",
                "A piece of wood", "A coil of wire with a current", "Only a battery", "A bar of copper")
        )
    )

    // ------------------------------------------------------------------ Physics, grade 9: circuits

    val circuitsLesson = Lesson(
        id = "lesson_circuits",
        title = "Electric Circuits",
        subject = "Physics",
        grade = 9,
        sections = listOf(
            section("s1", "Current, voltage, and resistance", introWords + listOf("current", "voltage", "resistance", "amperes", "amps", "volts", "ohms", "charge", "electricity"),
                "Electric current is a flow of electric charge. It is measured in amperes.",
                "Voltage is the push that moves the charge around a circuit. A battery provides it, and it is measured in volts.",
                "Resistance is how much a part of the circuit opposes the flow. It is measured in ohms."),
            section("s2", "A simple circuit",
                listOf("circuit", "battery", "bulb", "lamp", "switch", "wire", "wires", "loop", "complete", "open", "closed", "safety"),
                "A simple circuit has a source of energy such as a battery, wires to carry the current, and a device such as a bulb.",
                "Current flows only if the circuit is a complete loop. A switch lets us open the loop to stop the current or close it to let it flow.",
                "Mains electricity at home is dangerous. Never touch sockets or wires with wet hands, and never push anything into a socket."),
            section("s3", "Series and parallel",
                listOf("series", "parallel", "branch", "branches", "path", "paths", "household", "home", "homes", "appliances"),
                "In a series circuit, the parts are connected one after another, so there is only one path for the current. If one bulb is removed, the loop is broken and all the bulbs go out.",
                "In a parallel circuit, the current has several branches. If one bulb is removed, the others stay on, and each bulb gets the full voltage.",
                "Homes are wired in parallel, so each appliance works on its own."),
            section("s4", "Ohm's law",
                listOf("ohm", "law", "formula", "calculate", "calculation", "multiply", "divide", "equals"),
                "Ohm's law links the three quantities. Voltage equals current multiplied by resistance.",
                "It can be turned around. Current equals voltage divided by resistance.",
                "For example, a nine-volt battery connected to a resistance of three ohms makes a current of three amperes.",
                "If the resistance goes up and the voltage stays the same, the current goes down."),
            section("s5", "Key takeaway", takeawayWords,
                "Current is measured in amperes, voltage in volts, and resistance in ohms.",
                "A circuit needs a complete loop. Series circuits have one path, and parallel circuits have branches.",
                "Voltage equals current multiplied by resistance.")
        )
    )

    val circuitsQuiz = QuizSet(
        id = "quiz_circuits",
        title = "Electric circuits",
        category = Curriculum.categoryFor("Physics", 9),
        subject = "Physics",
        grade = 9,
        questions = listOf(
            q("ci_q1", "In which unit is resistance measured?", 3,
                "Resistance is measured in ohms. Current is measured in amperes and voltage in volts.",
                "Volts", "Amperes", "Joules", "Ohms"),
            q("ci_q2", "In a series circuit, what happens if one bulb is removed?", 0,
                "A series circuit has only one path, so removing a bulb breaks the loop and all the bulbs go out.",
                "All the bulbs go out", "Only that bulb goes out", "The other bulbs get brighter", "Nothing changes"),
            q("ci_q3", "A twelve-volt battery is connected to a resistance of four ohms. What is the current?", 1,
                "Current equals voltage divided by resistance. Twelve divided by four is three amperes.",
                "Sixteen amperes", "Three amperes", "Forty-eight amperes", "Eight amperes"),
            q("ci_q4", "Why are the appliances in a home wired in parallel?", 2,
                "In a parallel circuit each appliance has its own branch, so it works on its own and gets the full voltage.",
                "So that they all switch off together", "Because parallel wires are cheaper", "So that each one works on its own", "Because there is no current in them")
        )
    )

    // ------------------------------------------------------------------ Chemistry, grade 7: states of matter

    val statesMatterLesson = Lesson(
        id = "lesson_states_matter",
        title = "States of Matter",
        subject = "Chemistry",
        grade = 7,
        sections = listOf(
            section("s1", "Three states", introWords + listOf("matter", "state", "states", "solid", "liquid", "gas", "mass", "space"),
                "Matter is anything that has mass and takes up space.",
                "Matter usually exists in three states: solid, liquid, and gas.",
                "Water is a good example. Ice is solid water, the water in a glass is liquid water, and steam is water as a gas."),
            section("s2", "Particles in each state",
                listOf("particle", "particles", "volume", "shape", "container", "fill", "fixed", "vibrate", "slide", "spread"),
                "In a solid, the particles are packed closely together and can only vibrate in place. A solid has a fixed shape and a fixed volume.",
                "In a liquid, the particles are close together but can slide past each other. A liquid takes the shape of its container and has a fixed volume.",
                "In a gas, the particles are far apart and move freely in all directions. A gas fills its container and has no fixed shape or volume."),
            section("s3", "Changing state",
                listOf("melting", "freezing", "evaporation", "evaporate", "condensation", "condense", "boiling", "sublimation", "change", "changes"),
                "A substance changes state when it gains or loses heat energy.",
                "Melting changes a solid to a liquid. Freezing changes a liquid to a solid.",
                "Evaporation changes a liquid to a gas. Condensation changes a gas back to a liquid.",
                "Sublimation is when a solid turns straight into a gas, without becoming a liquid first. Dry ice does this."),
            section("s4", "Melting and boiling points",
                listOf("melting", "boiling", "point", "points", "temperature", "celsius", "degrees", "steady", "constant"),
                "Every pure substance has its own melting point and boiling point.",
                "At sea level, pure water melts and freezes at zero degrees Celsius, and it boils at one hundred degrees Celsius.",
                "While a substance is melting or boiling, its temperature stays steady. The heat energy is used to change the state, not to raise the temperature."),
            section("s5", "Key takeaway", takeawayWords,
                "The three common states of matter are solid, liquid, and gas. They differ in how their particles are arranged and how they move.",
                "A substance changes state by melting, freezing, evaporating, condensing, or sublimating.",
                "Each pure substance has its own melting point and boiling point.")
        )
    )

    val statesMatterQuiz = QuizSet(
        id = "quiz_states_matter",
        title = "States of matter",
        category = Curriculum.categoryFor("Chemistry", 7),
        subject = "Chemistry",
        grade = 7,
        questions = listOf(
            q("sx_q1", "Which state of matter has a fixed volume but takes the shape of its container?", 1,
                "A liquid has a fixed volume, but it flows to take the shape of its container.",
                "A solid", "A liquid", "A gas", "None of them"),
            q("sx_q2", "What is condensation?", 3,
                "Condensation is a gas changing back into a liquid, for example steam turning into water drops.",
                "A solid turning into a liquid", "A liquid turning into a solid", "A liquid turning into a gas", "A gas turning into a liquid"),
            q("sx_q3", "What are the particles of a gas like?", 0,
                "In a gas, the particles are far apart and move freely in all directions.",
                "Far apart and moving freely", "Packed tightly in fixed places", "Close together and sliding past each other", "Not moving at all"),
            q("sx_q4", "What happens to the temperature of ice while it is melting?", 2,
                "While a substance melts, its temperature stays steady, because the heat energy is used to change its state.",
                "It rises quickly", "It falls", "It stays the same", "It doubles")
        )
    )

    // ------------------------------------------------------------------ Chemistry, grade 8: mixtures

    val mixturesLesson = Lesson(
        id = "lesson_mixtures",
        title = "Mixtures and Solutions",
        subject = "Chemistry",
        grade = 8,
        sections = listOf(
            section("s1", "Pure substances and mixtures", introWords + listOf("mixture", "mixtures", "pure", "substance", "substances", "air", "sea", "separate"),
                "A mixture contains two or more substances that are not chemically joined.",
                "Each substance in a mixture keeps its own properties, and the substances can be separated by physical methods.",
                "Air, sea water, and a fruit salad are all mixtures."),
            section("s2", "Solutions",
                listOf("solution", "solutions", "solute", "solvent", "dissolve", "dissolves", "dissolved", "saturated", "salt", "sugar", "water"),
                "A solution is a mixture in which one substance has dissolved in another, so that it is evenly spread throughout.",
                "The substance that dissolves is called the solute. The liquid it dissolves in is called the solvent.",
                "In salt water, the salt is the solute and the water is the solvent.",
                "A solution is saturated when no more solute can dissolve in it at that temperature. Warm water can usually dissolve more solid than cold water."),
            section("s3", "Separating mixtures",
                listOf("filtration", "filter", "evaporation", "distillation", "chromatography", "magnet", "method", "methods", "sand", "ink"),
                "Filtration separates an insoluble solid from a liquid. Sand and water are separated by pouring them through filter paper.",
                "Evaporation gets a dissolved solid back from a solution. If you heat salt water, the water evaporates and the salt is left behind.",
                "Distillation collects the liquid from a solution. The liquid is boiled, its vapor is cooled, and the pure liquid drips into a clean container.",
                "Chromatography separates the colors in an ink, and a magnet can pull iron out of a mixture."),
            section("s4", "Why separation matters",
                listOf("drinking", "recycling", "oil", "useful", "industry", "clean", "purify"),
                "Distillation can turn sea water into drinking water.",
                "Salt is made by letting sea water evaporate in shallow pools.",
                "Recycling centers use magnets and other methods to sort metals from rubbish.",
                "Crude oil is a mixture, and it is separated into petrol, diesel, and other fuels by a kind of distillation."),
            section("s5", "Key takeaway", takeawayWords,
                "A mixture holds substances that are not chemically joined, and they can be separated again.",
                "A solution is made of a solute dissolved in a solvent.",
                "Filtration, evaporation, distillation, chromatography, and magnets are all ways to separate mixtures.")
        )
    )

    val mixturesQuiz = QuizSet(
        id = "quiz_mixtures",
        title = "Mixtures and solutions",
        category = Curriculum.categoryFor("Chemistry", 8),
        subject = "Chemistry",
        grade = 8,
        questions = listOf(
            q("mx_q1", "In salt water, which substance is the solvent?", 2,
                "The solvent is the liquid that does the dissolving. In salt water, that is the water.",
                "The salt", "The sand", "The water", "The air"),
            q("mx_q2", "Which method gets salt back from salt water?", 0,
                "When salt water is heated, the water evaporates and the salt is left behind.",
                "Evaporation", "Filtration", "Using a magnet", "Chromatography"),
            q("mx_q3", "Which method separates sand from water?", 3,
                "Sand does not dissolve, so it can be filtered out with filter paper.",
                "Distillation", "Evaporation", "Chromatography", "Filtration"),
            q("mx_q4", "What is distillation used for?", 1,
                "In distillation a liquid is boiled and its vapor is cooled, so the pure liquid can be collected.",
                "Pulling iron out of a mixture", "Collecting a pure liquid", "Making a solution saturated", "Filtering out sand")
        )
    )

    // ------------------------------------------------------------------ Chemistry, grade 8: atoms and elements

    val atomsLesson = Lesson(
        id = "lesson_atoms_elements",
        title = "Atoms and Elements",
        subject = "Chemistry",
        grade = 8,
        sections = listOf(
            section("s1", "Atoms: the building blocks", introWords + listOf("atom", "atoms", "matter", "tiny", "particle"),
                "Everything around us is made of atoms.",
                "Atoms are so small that millions of them would fit across the thickness of a single hair.",
                "Different kinds of atoms join together in different ways to make all the substances we know."),
            section("s2", "Inside the atom",
                listOf("nucleus", "proton", "protons", "neutron", "neutrons", "electron", "electrons", "charge", "positive", "negative", "neutral"),
                "At the center of an atom is the nucleus. It contains protons, which have a positive charge, and neutrons, which have no charge.",
                "Electrons move around the nucleus. They have a negative charge and are much lighter than protons and neutrons.",
                "An atom has the same number of protons and electrons, so its charges cancel out and the atom is neutral overall."),
            section("s3", "Elements",
                listOf("element", "elements", "symbol", "symbols", "hydrogen", "oxygen", "carbon", "iron", "gold", "atomic"),
                "An element is a substance made of only one kind of atom. Hydrogen, oxygen, carbon, iron, and gold are elements.",
                "The number of protons in an atom is called its atomic number, and it decides which element the atom belongs to. Every carbon atom has six protons.",
                "There are just over one hundred known elements. Each has a short symbol of one or two letters. The symbol for oxygen is the letter O, and the symbol for iron is F e, from its Latin name, ferrum."),
            section("s4", "The periodic table",
                listOf("periodic", "table", "mendeleev", "group", "groups", "period", "periods", "metal", "metals", "nonmetal", "nonmetals", "column", "row"),
                "The periodic table arranges the elements in order of their atomic number.",
                "The rows are called periods and the columns are called groups. Elements in the same group have similar properties.",
                "Metals are found on the left and in the middle of the table, and nonmetals are on the right.",
                "The Russian chemist Dmitri Mendeleev published an early form of the table in eighteen sixty-nine."),
            section("s5", "Key takeaway", takeawayWords,
                "Atoms have a nucleus of protons and neutrons, with electrons moving around it.",
                "The number of protons decides which element an atom is.",
                "The periodic table lists the elements by atomic number, and elements in the same group behave alike.")
        )
    )

    val atomsQuiz = QuizSet(
        id = "quiz_atoms_elements",
        title = "Atoms and elements",
        category = Curriculum.categoryFor("Chemistry", 8),
        subject = "Chemistry",
        grade = 8,
        questions = listOf(
            q("ae_q1", "Which particle in an atom has a negative charge?", 2,
                "Electrons have a negative charge. Protons are positive, and neutrons have no charge.",
                "The proton", "The neutron", "The electron", "The nucleus"),
            q("ae_q2", "What decides which element an atom belongs to?", 0,
                "The number of protons, called the atomic number, decides the element.",
                "The number of protons", "The number of neutrons only", "The size of the atom", "The color of the atom"),
            q("ae_q3", "Who published an early form of the periodic table in eighteen sixty-nine?", 3,
                "Dmitri Mendeleev arranged the known elements in a table that showed patterns in their properties.",
                "Isaac Newton", "Albert Einstein", "Charles Darwin", "Dmitri Mendeleev"),
            q("ae_q4", "What do elements in the same group of the periodic table have in common?", 1,
                "Elements in the same group have similar properties.",
                "The same number of protons", "Similar properties", "The same color", "The same size")
        )
    )

    // ------------------------------------------------------------------ Chemistry, grade 9: reactions

    val reactionsLesson = Lesson(
        id = "lesson_chemical_reactions",
        title = "Chemical Reactions",
        subject = "Chemistry",
        grade = 9,
        sections = listOf(
            section("s1", "What is a chemical reaction?", introWords + listOf("reaction", "reactions", "reactant", "reactants", "product", "products", "chemical", "substance"),
                "In a chemical reaction, substances change into new substances with different properties.",
                "The substances we start with are called the reactants. The new substances are called the products.",
                "Signs of a reaction include bubbles of gas, a change of color, heat or light given out, or a new solid forming. Burning, rusting, and baking are all chemical reactions."),
            section("s2", "Physical and chemical changes",
                listOf("physical", "chemical", "change", "changes", "reverse", "reversible", "melting", "burning", "dissolving"),
                "In a physical change, no new substance is made. Melting ice and dissolving sugar in water are physical changes, and they are usually easy to reverse.",
                "In a chemical change, one or more new substances are made. Burning wood and cooking an egg are chemical changes, and they are usually hard to reverse.",
                "A good test is to ask whether the original substance can easily be got back. Ice melts into water and freezes into ice again, but a burnt piece of wood cannot become wood again."),
            section("s3", "Mass is conserved",
                listOf("conservation", "conserved", "mass", "atoms", "rearranged", "lavoisier", "balance", "weigh", "weight", "sealed"),
                "In a chemical reaction, atoms are rearranged. They are never created or destroyed.",
                "So the total mass of the products equals the total mass of the reactants. This is called the conservation of mass.",
                "When wood burns, the ash weighs less than the wood. The missing mass is in the gases that escaped into the air. In a sealed container, the total mass would not change."),
            section("s4", "Word equations",
                listOf("equation", "equations", "word", "arrow", "rust", "rusting", "burning", "oxygen", "energy", "exothermic", "endothermic"),
                "A word equation shows a reaction in words. The reactants are written on the left, an arrow means makes, and the products are on the right.",
                "For example: hydrogen plus oxygen makes water.",
                "Rusting is another example: iron plus oxygen and water makes rust.",
                "Some reactions give out heat, like burning. Others take in heat from their surroundings."),
            section("s5", "Key takeaway", takeawayWords,
                "A chemical reaction turns reactants into new products with different properties.",
                "A chemical change makes new substances and is hard to reverse, while a physical change does not.",
                "Atoms are rearranged but never lost, so the total mass stays the same.")
        )
    )

    val reactionsQuiz = QuizSet(
        id = "quiz_chemical_reactions",
        title = "Chemical reactions",
        category = Curriculum.categoryFor("Chemistry", 9),
        subject = "Chemistry",
        grade = 9,
        questions = listOf(
            q("cr_q1", "Which of these is a chemical change?", 3,
                "Burning wood makes new substances, such as ash and gases. Melting, dissolving, and freezing are physical changes.",
                "Melting ice", "Dissolving sugar in water", "Freezing water", "Burning wood"),
            q("cr_q2", "What are the starting substances in a reaction called?", 0,
                "The starting substances are the reactants. The new substances are the products.",
                "Reactants", "Products", "Solvents", "Elements"),
            q("cr_q3", "What happens to the total mass in a reaction in a sealed container?", 1,
                "Atoms are only rearranged, so the total mass stays the same.",
                "It increases", "It stays the same", "It decreases", "It disappears"),
            q("cr_q4", "Rust forms when iron reacts with which substances?", 2,
                "Iron rusts when it reacts with oxygen and water.",
                "Hydrogen and helium", "Salt and sugar", "Oxygen and water", "Carbon only")
        )
    )

    // ------------------------------------------------------------------ the lists

    /** In display order: area and subject, then grade ([Curriculum.sortKey]). */
    val all: List<Lesson> = listOf(
        bonesMusclesLesson, breathingLesson, microbesLesson, inheritanceLesson,
        speedMotionLesson, heatLesson, magnetsLesson, circuitsLesson,
        statesMatterLesson, mixturesLesson, atomsLesson, reactionsLesson
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }

    val allQuizzes: List<QuizSet> = listOf(
        bonesMusclesQuiz, breathingQuiz, microbesQuiz, inheritanceQuiz,
        speedMotionQuiz, heatQuiz, magnetsQuiz, circuitsQuiz,
        statesMatterQuiz, mixturesQuiz, atomsQuiz, reactionsQuiz
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }
}
