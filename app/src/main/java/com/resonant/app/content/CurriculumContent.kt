package com.resonant.app.content

/**
 * First wave of lessons grouped by subject and grade (see [Curriculum]): one lesson and one quiz for each of
 * nine subjects, grades 7 to 9. Written in English, in the same shape as [MoreContent]: five sections, the last
 * one "Key takeaway", short sentences, no symbols, numbers written as words.
 *
 * These are original summaries of common topics, NOT text from an Albanian textbook. The topics and the
 * grade given to each are provisional: a teacher must check them against the current program for that grade
 * before anything is called curriculum-aligned.
 *
 * Section keywords follow the rule in [LessonSection]: extra words a person might use when asking, never
 * question words (what, how, why, when, where, who, which).
 */
object CurriculumContent {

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

    // ------------------------------------------------------------------ English, grade 8

    val pastSimpleLesson = Lesson(
        id = "lesson_past_simple",
        title = "Talking About the Past",
        subject = "English",
        grade = 8,
        sections = listOf(
            section("s1", "When do we use the past simple?", introWords + listOf("tense", "simple", "past", "yesterday", "finished"),
                "We use the past simple to talk about things that started and finished in the past.",
                "Words like yesterday, last week, and two years ago often go with it.",
                "For example: I visited my grandmother last Sunday."),
            section("s2", "Regular verbs",
                listOf("regular", "ending", "spelling", "walked", "played", "studied"),
                "Most verbs are regular. To make the past simple, add e d to the end of the verb.",
                "Walk becomes walked, and play becomes played.",
                "If the verb already ends in e, just add d. Like becomes liked.",
                "If the verb ends in a consonant and y, change the y to i and add e d. Study becomes studied."),
            section("s3", "Irregular verbs",
                listOf("irregular", "went", "saw", "had", "ate", "wrote", "memorize", "memorise", "list"),
                "Some very common verbs are irregular. They do not follow the e d rule.",
                "Go becomes went. See becomes saw. Have becomes had. Eat becomes ate. Write becomes wrote.",
                "There is no rule for these, so the best way is to practise them often until they feel natural."),
            section("s4", "Questions and negatives",
                listOf("question", "questions", "negative", "negatives", "did", "not", "ask", "asking"),
                "To ask a question in the past simple, start with did, then the subject, then the base verb.",
                "For example: Did you go to school yesterday?",
                "To make a negative, use did not before the base verb. For example: I did not go.",
                "Notice that after did, the main verb goes back to its basic form. We say did you go, not did you went."),
            section("s5", "Key takeaway", takeawayWords,
                "The past simple talks about finished actions in the past.",
                "Regular verbs add e d. Irregular verbs change in their own way and have to be learned.",
                "For questions and negatives, use did, and keep the main verb in its basic form.")
        )
    )

    val pastSimpleQuiz = QuizSet(
        id = "quiz_past_simple",
        title = "Past simple",
        category = Curriculum.categoryFor("English", 8),
        subject = "English",
        grade = 8,
        questions = listOf(
            q("psx_q1", "What is the past simple of the regular verb walk?", 1,
                "Regular verbs add e d, so walk becomes walked.",
                "Walks", "Walked", "Walking", "Went"),
            q("psx_q2", "What is the past simple of the irregular verb go?", 2,
                "Go is irregular. Its past simple form is went.",
                "Goed", "Gone", "Went", "Going"),
            q("psx_q3", "Which sentence is correct?", 0,
                "After did, the main verb stays in its basic form.",
                "Did you see the film?", "Did you saw the film?", "Did you seen the film?", "You did saw the film?"),
            q("psx_q4", "What happens to the verb study in the past simple?", 3,
                "A verb that ends in a consonant and y changes the y to i and adds e d.",
                "Studyed", "Studed", "Studing", "Studied")
        )
    )

    // ------------------------------------------------------------------ Math, grade 7

    val perimeterAreaLesson = Lesson(
        id = "lesson_perimeter_area",
        title = "Perimeter and Area",
        subject = "Math",
        grade = 7,
        sections = listOf(
            section("s1", "Perimeter and area: the difference", introWords + listOf("shape", "shapes", "square", "units"),
                "Perimeter is the distance all the way around the edge of a shape.",
                "Area is the amount of flat space inside the shape.",
                "Imagine a garden. The fence around it is the perimeter. The grass inside is the area."),
            section("s2", "The rectangle",
                listOf("rectangle", "rectangles", "length", "width", "sides", "multiply"),
                "A rectangle has a length and a width. Opposite sides are equal.",
                "To find the perimeter, add all four sides. Or add the length and the width, then double the answer.",
                "To find the area, multiply the length by the width.",
                "For a rectangle that is eight meters long and five meters wide, the perimeter is twenty-six meters and the area is forty square meters."),
            section("s3", "The triangle",
                listOf("triangle", "triangles", "base", "height", "half"),
                "The perimeter of a triangle is the sum of its three sides.",
                "For the area, take the base and the height. The height is the straight distance from the base up to the opposite corner.",
                "Multiply the base by the height, then take half of the result.",
                "A triangle with a base of ten and a height of six has an area of thirty."),
            section("s4", "Units and combined shapes",
                listOf("unit", "meters", "metres", "centimeters", "centimetres", "combined", "compound", "split"),
                "Perimeter is measured in ordinary units, like meters. Area is measured in square units, like square meters.",
                "To find the area of a shape made of several parts, split it into rectangles and triangles.",
                "Find the area of each part, then add them together."),
            section("s5", "Key takeaway", takeawayWords,
                "Perimeter is the distance around a shape. Area is the space inside it.",
                "Rectangle area is length times width. Triangle area is half of base times height.",
                "Always say the units: meters for perimeter, square meters for area.")
        )
    )

    val perimeterAreaQuiz = QuizSet(
        id = "quiz_perimeter_area",
        title = "Perimeter and area",
        category = Curriculum.categoryFor("Math", 7),
        subject = "Math",
        grade = 7,
        questions = listOf(
            q("pax_q1", "A rectangle is six meters long and four meters wide. What is its area?", 2,
                "Area is length times width, and six times four is twenty-four square meters.",
                "Ten square meters", "Twenty square meters", "Twenty-four square meters", "Thirty square meters"),
            q("pax_q2", "The same rectangle is six meters long and four meters wide. What is its perimeter?", 1,
                "Add the four sides: six plus four plus six plus four makes twenty meters.",
                "Twenty-four meters", "Twenty meters", "Ten meters", "Sixteen meters"),
            q("pax_q3", "A triangle has a base of eight and a height of five. What is its area?", 0,
                "Multiply base by height to get forty, then take half. The area is twenty.",
                "Twenty", "Forty", "Thirteen", "Eighty"),
            q("pax_q4", "A square has sides of seven meters. What is its area?", 3,
                "A square is a rectangle with equal sides, so the area is seven times seven, which is forty-nine square meters.",
                "Fourteen square meters", "Twenty-eight square meters", "Thirty-five square meters", "Forty-nine square meters")
        )
    )

    // ------------------------------------------------------------------ Biology, grade 7

    val classificationLesson = Lesson(
        id = "lesson_classification",
        title = "Classifying Living Things",
        subject = "Biology",
        grade = 7,
        sections = listOf(
            section("s1", "Why we classify", introWords + listOf("classify", "classification", "groups", "sort", "organisms"),
                "There are millions of different kinds of living things on Earth.",
                "To study them, scientists sort them into groups based on what they have in common.",
                "This sorting is called classification. It helps us name living things and see how they are related."),
            section("s2", "The big groups",
                listOf("kingdom", "kingdoms", "animals", "plants", "fungi", "bacteria", "microorganisms"),
                "The biggest groups are called kingdoms.",
                "Animals eat other living things and can usually move. Plants make their own food using sunlight.",
                "Fungi, like mushrooms and yeast, feed on dead or decaying material.",
                "Bacteria and other tiny organisms are too small to see without a microscope."),
            section("s3", "Animals with and without backbones",
                listOf("vertebrate", "vertebrates", "invertebrate", "invertebrates", "backbone", "spine", "insects", "worms"),
                "Animals are split into two big groups. Vertebrates have a backbone, and invertebrates do not.",
                "Fish, birds, and humans are vertebrates.",
                "Insects, spiders, worms, and snails are invertebrates. Most animals on Earth are invertebrates."),
            section("s4", "The five groups of vertebrates",
                listOf("fish", "amphibians", "amphibian", "reptiles", "reptile", "birds", "mammals", "mammal", "feathers", "fur"),
                "Fish live in water and breathe with gills. Their bodies are covered in scales.",
                "Amphibians, like frogs, begin life in water and can live on land as adults. Their skin is moist.",
                "Reptiles, like lizards and snakes, have dry, scaly skin. Most lay eggs on land.",
                "Birds have feathers and lay eggs. Most birds can fly, but not all.",
                "Mammals have hair or fur, and mothers feed their young with milk. Humans are mammals."),
            section("s5", "Key takeaway", takeawayWords,
                "Classification sorts living things into groups by what they share.",
                "The biggest groups are kingdoms, such as animals, plants, and fungi.",
                "Vertebrates have a backbone. The five vertebrate groups are fish, amphibians, reptiles, birds, and mammals.")
        )
    )

    val classificationQuiz = QuizSet(
        id = "quiz_classification",
        title = "Classifying living things",
        category = Curriculum.categoryFor("Biology", 7),
        subject = "Biology",
        grade = 7,
        questions = listOf(
            q("cxx_q1", "What does classification mean in biology?", 3,
                "Classification is sorting living things into groups by what they have in common.",
                "Counting every animal", "Studying only plants", "Keeping animals in a zoo", "Sorting living things into groups"),
            q("cxx_q2", "Which of these is a vertebrate?", 0,
                "A bird has a backbone, so it is a vertebrate. Snails, worms, and spiders do not have one.",
                "A bird", "A snail", "A worm", "A spider"),
            q("cxx_q3", "Which group of animals feeds its young with milk?", 2,
                "Only mammals feed their young with milk.",
                "Reptiles", "Birds", "Mammals", "Amphibians"),
            q("cxx_q4", "Mushrooms belong to which kingdom?", 1,
                "Mushrooms are fungi. They feed on dead or decaying material instead of making their own food.",
                "Plants", "Fungi", "Animals", "Bacteria")
        )
    )

    // ------------------------------------------------------------------ Physics, grade 8

    val lightLesson = Lesson(
        id = "lesson_light_reflection",
        title = "Light and Reflection",
        subject = "Physics",
        grade = 8,
        sections = listOf(
            section("s1", "What is light?", introWords + listOf("light", "ray", "rays", "straight", "source", "shadow"),
                "Light is a form of energy that lets us see.",
                "It comes from sources such as the sun, a lamp, or a flame.",
                "Light travels in straight lines, which is why objects make shadows when they block it.",
                "It is the fastest thing we know. Light from the sun reaches Earth in about eight minutes."),
            section("s2", "Reflection",
                listOf("reflect", "reflects", "reflection", "bounce", "bounces", "angle", "mirror"),
                "Reflection happens when light hits a surface and bounces back.",
                "We see most objects because light bounces off them and enters our eyes.",
                "The law of reflection says that the angle at which light arrives equals the angle at which it leaves.",
                "A smooth surface, like a mirror, reflects light in an orderly way. A rough surface scatters it in many directions."),
            section("s3", "Mirrors",
                listOf("mirror", "mirrors", "plane", "flat", "concave", "convex", "curved", "image"),
                "A flat mirror shows an image the same size as you, but with left and right swapped.",
                "A concave mirror curves inward. It can make things look bigger, so it is used in make-up mirrors and torches.",
                "A convex mirror curves outward. It shows a wide view, so it is used on car side mirrors and in shops."),
            section("s4", "Refraction",
                listOf("refraction", "refract", "bend", "bends", "lens", "lenses", "water", "glass"),
                "Light also changes direction when it passes from one material into another, such as from air into water.",
                "This bending is called refraction. It is why a straw in a glass of water looks bent.",
                "Lenses use refraction on purpose. Glasses, cameras, and magnifying glasses all use lenses."),
            section("s5", "Key takeaway", takeawayWords,
                "Light travels in straight lines and can bounce, which is reflection.",
                "The angle in equals the angle out.",
                "When light passes into a new material it bends, which is refraction, and lenses use this.")
        )
    )

    val lightQuiz = QuizSet(
        id = "quiz_light_reflection",
        title = "Light and reflection",
        category = Curriculum.categoryFor("Physics", 8),
        subject = "Physics",
        grade = 8,
        questions = listOf(
            q("lxx_q1", "What do we call light bouncing off a surface?", 1,
                "Light that bounces back from a surface is reflected.",
                "Refraction", "Reflection", "Absorption", "Evolution"),
            q("lxx_q2", "According to the law of reflection, the angle light arrives at is what?", 3,
                "The angle of arrival equals the angle of leaving.",
                "Twice the angle it leaves at", "Half the angle it leaves at", "Always ninety degrees", "Equal to the angle it leaves at"),
            q("lxx_q3", "Why does a straw in water look bent?", 0,
                "Light bends as it passes from water to air. This is called refraction.",
                "Light is refracted at the water surface", "The straw really is bent", "Water melts the straw", "The glass makes it shorter"),
            q("lxx_q4", "Which mirror gives a wide view, like a car side mirror?", 2,
                "A convex mirror curves outward and shows a wider area.",
                "A flat mirror", "A concave mirror", "A convex mirror", "A frosted mirror")
        )
    )

    // ------------------------------------------------------------------ Chemistry, grade 9

    val acidsBasesLesson = Lesson(
        id = "lesson_acids_bases",
        title = "Acids and Bases",
        subject = "Chemistry",
        grade = 9,
        sections = listOf(
            section("s1", "Acids and bases around us", introWords + listOf("acid", "acids", "base", "bases", "alkali", "household"),
                "Acids and bases are two important kinds of chemicals.",
                "Lemon juice and vinegar contain acids. Soap and baking soda are bases.",
                "Some are harmless in food. Others are strong and dangerous, so never taste or touch an unknown chemical."),
            section("s2", "Properties",
                listOf("sour", "bitter", "slippery", "taste", "corrosive", "properties", "characteristics"),
                "Acids taste sour, like lemon. Bases taste bitter and feel slippery, like soap.",
                "Strong acids and strong bases can burn skin. They are called corrosive.",
                "In a laboratory we never test a chemical by tasting it."),
            section("s3", "The pH scale",
                listOf("ph", "scale", "number", "neutral", "acidic", "alkaline", "strength"),
                "The pH scale measures how acidic or basic a substance is. It runs from zero to fourteen.",
                "A pH below seven means acidic. The lower the number, the stronger the acid.",
                "A pH of seven is neutral. Pure water is about seven.",
                "A pH above seven means basic. The higher the number, the stronger the base."),
            section("s4", "Indicators and neutralization",
                listOf("indicator", "indicators", "litmus", "neutralization", "neutralisation", "neutralize", "neutralise", "salt", "antacid"),
                "An indicator is a substance that changes color to show if something is acidic or basic.",
                "Litmus paper turns red in an acid and blue in a base.",
                "When an acid and a base react together, they cancel each other out. This is called neutralization, and it makes a salt and water.",
                "An antacid tablet uses this idea. It is a base that neutralizes extra acid in the stomach."),
            section("s5", "Key takeaway", takeawayWords,
                "Acids are sour and have a pH below seven. Bases are bitter and slippery and have a pH above seven.",
                "A pH of seven is neutral.",
                "Acids and bases neutralize each other and make a salt and water. Never taste laboratory chemicals.")
        )
    )

    val acidsBasesQuiz = QuizSet(
        id = "quiz_acids_bases",
        title = "Acids and bases",
        category = Curriculum.categoryFor("Chemistry", 9),
        subject = "Chemistry",
        grade = 9,
        questions = listOf(
            q("abx_q1", "A substance has a pH of three. What is it?", 2,
                "A pH below seven is acidic.",
                "A base", "Neutral", "An acid", "A salt"),
            q("abx_q2", "What pH value is neutral?", 1,
                "Seven is neutral. Pure water is about seven.",
                "Zero", "Seven", "Ten", "Fourteen"),
            q("abx_q3", "Blue litmus paper is dipped in vinegar. What happens?", 3,
                "Litmus turns red in an acid, and vinegar contains an acid.",
                "It stays blue", "It turns green", "It dissolves", "It turns red"),
            q("abx_q4", "What is made when an acid and a base neutralize each other?", 0,
                "Neutralization makes a salt and water.",
                "A salt and water", "A bigger acid", "Only a gas", "A metal")
        )
    )

    // ------------------------------------------------------------------ History, grade 9

    val renaissanceLesson = Lesson(
        id = "lesson_albanian_renaissance",
        title = "The Albanian National Renaissance",
        subject = "History",
        grade = 9,
        sections = listOf(
            section("s1", "What was the Renaissance?", introWords + listOf("rilindja", "renaissance", "rebirth", "national", "awakening"),
                "Rilindja means rebirth. It is the name for the Albanian national awakening in the second half of the nineteenth century and the early twentieth century.",
                "At that time Albanian lands were part of the Ottoman Empire.",
                "Writers, teachers, and patriots worked to protect the Albanian language and to build a national identity."),
            section("s2", "The League of Prizren",
                listOf("league", "prizren", "eighteen", "seventy-eight", "autonomy", "congress", "berlin"),
                "In eighteen seventy-eight, Albanian leaders met in Prizren and formed the League of Prizren.",
                "They feared that neighboring states would take Albanian lands after the Ottoman Empire lost a war.",
                "The League asked for protection of the Albanian lands and for self-rule within the Ottoman Empire."),
            section("s3", "Language, schools, and writers",
                listOf("language", "schools", "school", "writers", "korçë", "korce", "alphabet", "monastir", "manastir", "frasheri", "frashëri"),
                "Teaching and printing in Albanian was restricted for a long time. Patriots fought for the right to learn in their own language.",
                "The first Albanian-language school opened in Korçë in eighteen eighty-seven.",
                "Writers such as Naim Frashëri and his brother Sami wrote about the Albanian language and homeland.",
                "In nineteen oh eight, a congress in Manastir agreed on a common alphabet based on Latin letters, which Albanians still use today."),
            section("s4", "Independence",
                listOf("independence", "vlora", "ismail", "qemali", "declaration", "nineteen", "twelve", "november"),
                "On the twenty-eighth of November, nineteen twelve, Ismail Qemali raised the Albanian flag in Vlora and declared independence.",
                "A national government was formed.",
                "Albanians celebrate Independence Day every year on the twenty-eighth of November."),
            section("s5", "Key takeaway", takeawayWords,
                "The Renaissance, or Rilindja, was the Albanian national awakening before independence.",
                "The League of Prizren in eighteen seventy-eight defended Albanian lands. Schools, writers, and a common alphabet strengthened the language.",
                "Independence was declared in Vlora on the twenty-eighth of November, nineteen twelve.")
        )
    )

    val renaissanceQuiz = QuizSet(
        id = "quiz_albanian_renaissance",
        title = "The Albanian National Renaissance",
        category = Curriculum.categoryFor("History", 9),
        subject = "History",
        grade = 9,
        questions = listOf(
            q("rnx_q1", "What does the word Rilindja mean?", 0,
                "Rilindja means rebirth, the name for the Albanian national awakening.",
                "Rebirth", "Freedom", "Harvest", "Union"),
            q("rnx_q2", "In which town was the League formed in eighteen seventy-eight?", 2,
                "The League of Prizren was formed in Prizren.",
                "Vlora", "Korçë", "Prizren", "Shkodër"),
            q("rnx_q3", "Where was Albanian independence declared in nineteen twelve?", 1,
                "Ismail Qemali declared independence in Vlora.",
                "Tirana", "Vlora", "Durrës", "Berat"),
            q("rnx_q4", "What did the congress in Manastir agree on in nineteen oh eight?", 3,
                "The congress agreed on a common alphabet based on Latin letters.",
                "A new flag", "A national anthem", "A capital city", "A common alphabet")
        )
    )

    // ------------------------------------------------------------------ Geography, grade 7

    val climateLesson = Lesson(
        id = "lesson_climate_zones",
        title = "Climate Zones",
        subject = "Geography",
        grade = 7,
        sections = listOf(
            section("s1", "Weather and climate", introWords + listOf("weather", "climate", "average", "temperature", "rainfall"),
                "Weather is what the air is like today: sunny, rainy, hot, or windy.",
                "Climate is the usual weather of a place, measured over many years.",
                "We describe climate with average temperature and average rainfall."),
            section("s2", "Hot and wet: the tropics",
                listOf("tropical", "tropics", "equator", "rainforest", "rainforests", "hot", "humid"),
                "Places near the equator get strong sunshine all year, so they are warm all year.",
                "Many of them also get heavy rain. This is the tropical climate.",
                "Tropical rainforests, like the Amazon, grow here and are home to a huge number of species."),
            section("s3", "Dry lands",
                listOf("desert", "deserts", "dry", "arid", "sahara", "sand"),
                "Deserts get very little rain, usually less than a few hundred millimeters a year.",
                "Days can be extremely hot and nights can be cold, because there are few clouds to hold the heat.",
                "Not all deserts are hot. Some, like parts of Antarctica, are cold and dry."),
            section("s4", "Mild and cold climates",
                listOf("mediterranean", "temperate", "polar", "cold", "seasons", "mountains", "altitude", "albania"),
                "A temperate climate has four seasons. The Mediterranean type has hot, dry summers and mild, wet winters. Albania's coast has this climate.",
                "Higher up in the mountains, the air is cooler, so Albania's mountain areas have colder winters with snow.",
                "Polar climates near the poles are cold all year, with very little warmth even in summer."),
            section("s5", "Key takeaway", takeawayWords,
                "Weather changes daily. Climate is the average weather over many years.",
                "Climate depends on how far a place is from the equator, how high it is, and how close it is to the sea.",
                "The main climate types are tropical, dry, temperate, and polar.")
        )
    )

    val climateQuiz = QuizSet(
        id = "quiz_climate_zones",
        title = "Climate zones",
        category = Curriculum.categoryFor("Geography", 7),
        subject = "Geography",
        grade = 7,
        questions = listOf(
            q("clx_q1", "What is the difference between weather and climate?", 3,
                "Weather is today's conditions. Climate is the usual weather measured over many years.",
                "They mean the same thing", "Weather is yearly, climate is daily", "Climate only means rain", "Climate is the average over many years"),
            q("clx_q2", "Which climate is warm and wet all year, near the equator?", 0,
                "The tropical climate is warm all year with a lot of rain.",
                "Tropical", "Polar", "Desert", "Mediterranean"),
            q("clx_q3", "Why can desert nights be cold?", 1,
                "With few clouds, the heat escapes quickly after sunset.",
                "Deserts are close to the poles", "There are few clouds to hold in the heat", "The sand freezes", "The sun never shines"),
            q("clx_q4", "Which season pattern describes the Mediterranean climate?", 2,
                "A Mediterranean climate has hot, dry summers and mild, wet winters.",
                "Cold summers and hot winters", "Rain all year", "Hot, dry summers and mild, wet winters", "Snow all year")
        )
    )

    // ------------------------------------------------------------------ Civics, grade 8

    val rightsLesson = Lesson(
        id = "lesson_rights_responsibilities",
        title = "Rights and Responsibilities",
        subject = "Civics",
        grade = 8,
        sections = listOf(
            section("s1", "What are rights?", introWords + listOf("rights", "human", "freedoms", "dignity", "equal"),
                "Rights are basic freedoms and protections that belong to every person.",
                "Human rights belong to everyone, because they are human. They cannot be taken away for being different.",
                "In nineteen forty-eight, the United Nations adopted the Universal Declaration of Human Rights."),
            section("s2", "The rights of children",
                listOf("child", "children", "convention", "education", "protection", "health", "heard"),
                "In nineteen eighty-nine, the United Nations adopted a convention on the rights of the child.",
                "It says every child has the right to education, to health care, to protection from harm, and to be heard.",
                "Children's rights apply to every child in every country."),
            section("s3", "Equality and accessibility",
                listOf("equality", "discrimination", "disability", "disabilities", "accessible", "accessibility", "blind", "inclusion"),
                "Everyone has the right to be treated equally and without discrimination.",
                "In two thousand six, the United Nations adopted a convention on the rights of persons with disabilities.",
                "It says that people with disabilities, including blind and low-vision students, have the right to education and to information in a form they can use.",
                "That is why accessible books, technology, and teaching matter."),
            section("s4", "Responsibilities",
                listOf("responsibility", "responsibilities", "duty", "duties", "respect", "laws", "rules", "citizen"),
                "Rights come with responsibilities.",
                "A good citizen respects other people's rights, follows the law, and takes part in the life of the community.",
                "At school, this means respecting classmates and teachers, following school rules, and caring for shared spaces.",
                "My rights end where another person's rights begin."),
            section("s5", "Key takeaway", takeawayWords,
                "Human rights belong to every person, and children and persons with disabilities have special protections.",
                "Everyone has the right to equality and to learn.",
                "Every right comes with a responsibility to respect the rights of others.")
        )
    )

    val rightsQuiz = QuizSet(
        id = "quiz_rights_responsibilities",
        title = "Rights and responsibilities",
        category = Curriculum.categoryFor("Civics", 8),
        subject = "Civics",
        grade = 8,
        questions = listOf(
            q("rrx_q1", "Who has human rights?", 2,
                "Human rights belong to every person, simply because they are human.",
                "Only adults", "Only citizens of rich countries", "Every person", "Only people who follow the law"),
            q("rrx_q2", "Which of these is a right of every child?", 1,
                "The convention on the rights of the child includes the right to education.",
                "The right to skip school", "The right to education", "The right to make laws", "The right to work full time"),
            q("rrx_q3", "What does it mean that rights come with responsibilities?", 3,
                "Using your rights should not stop others from using theirs, so you also respect other people's rights.",
                "Rights are only for the responsible", "Rights can be sold", "Responsibilities are only for adults", "You must also respect other people's rights"),
            q("rrx_q4", "Why do accessible books and technology matter for blind students?", 0,
                "Everyone has the right to education and to information in a form they can use.",
                "It protects their right to education and information", "They are a gift, not a right", "Only for school exams", "They are only needed at home")
        )
    )

    // ------------------------------------------------------------------ Music, grade 7

    val musicLesson = Lesson(
        id = "lesson_rhythm_melody_harmony",
        title = "Rhythm, Melody, and Harmony",
        subject = "Music",
        grade = 7,
        sections = listOf(
            section("s1", "The building blocks of music", introWords + listOf("music", "elements", "building", "blocks"),
                "Almost every piece of music is built from three main parts: rhythm, melody, and harmony.",
                "Each part does a different job, and together they make a song.",
                "Listening for each part separately is a good way to understand how a piece of music works."),
            section("s2", "Rhythm",
                listOf("rhythm", "beat", "tempo", "clap", "pulse", "fast", "slow", "speed"),
                "Rhythm is the pattern of long and short sounds in music.",
                "Underneath it is the beat, a steady pulse like a heartbeat. You can clap along to it.",
                "Tempo is how fast or slow the beat is. A lullaby has a slow tempo. A dance song has a fast tempo."),
            section("s3", "Melody",
                listOf("melody", "melodies", "tune", "notes", "note", "scale", "high", "low", "sing"),
                "A melody is the tune you sing or hum. It is a line of notes, one after another.",
                "Notes can be high or low. A melody moves up, moves down, or repeats.",
                "A scale is a ladder of notes in order. A common scale has seven different notes before it begins again."),
            section("s4", "Harmony and dynamics",
                listOf("harmony", "chord", "chords", "together", "dynamics", "loud", "soft", "forte", "piano"),
                "Harmony is what happens when different notes are played at the same time. A group of notes played together is called a chord.",
                "Harmony supports the melody and gives the music a fuller feeling.",
                "Dynamics tell us how loud or soft to play. Loud is called forte, and soft is called piano."),
            section("s5", "Key takeaway", takeawayWords,
                "Rhythm is the pattern of long and short sounds, on top of a steady beat.",
                "Melody is the tune, and harmony is notes played together.",
                "Tempo is the speed, and dynamics are how loud or soft the music is.")
        )
    )

    val musicQuiz = QuizSet(
        id = "quiz_rhythm_melody_harmony",
        title = "Rhythm, melody, and harmony",
        category = Curriculum.categoryFor("Music", 7),
        subject = "Music",
        grade = 7,
        questions = listOf(
            q("rmx_q1", "What is the steady pulse in music called?", 1,
                "The beat is the steady pulse you can clap along to.",
                "The melody", "The beat", "The chord", "The scale"),
            q("rmx_q2", "What do we call the tune you can sing or hum?", 0,
                "The melody is the line of notes you sing or hum.",
                "The melody", "The tempo", "The harmony", "The dynamics"),
            q("rmx_q3", "What is a chord?", 3,
                "A chord is a group of notes played at the same time.",
                "A very loud note", "A very fast beat", "A single note", "Notes played together"),
            q("rmx_q4", "What does tempo describe?", 2,
                "Tempo is how fast or slow the beat is.",
                "How loud the music is", "How many singers there are", "How fast or slow the beat is", "How high the notes are")
        )
    )

    // ------------------------------------------------------------------ the lists

    /** In display order: area and subject, then grade ([Curriculum.sortKey]). */
    val all: List<Lesson> = listOf(
        pastSimpleLesson, perimeterAreaLesson, classificationLesson, lightLesson, acidsBasesLesson,
        renaissanceLesson, climateLesson, rightsLesson, musicLesson
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }

    val allQuizzes: List<QuizSet> = listOf(
        pastSimpleQuiz, perimeterAreaQuiz, classificationQuiz, lightQuiz, acidsBasesQuiz,
        renaissanceQuiz, climateQuiz, rightsQuiz, musicQuiz
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }
}
