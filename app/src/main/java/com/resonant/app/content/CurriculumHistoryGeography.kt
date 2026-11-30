package com.resonant.app.content

/**
 * Fourth wave of lessons grouped by subject and grade (see [Curriculum]): four more lessons each for History and
 * Geography, grades 7 to 9, with a quiz for each. Same shape as [CurriculumMore]: five sections, the last one
 * "Key takeaway", short sentences, no symbols, numbers and dates written as words.
 *
 * These are original summaries of common topics, NOT text from an Albanian textbook. The topics and the grade
 * given to each are provisional. History carries dates and names, so a teacher must check every one of them,
 * and all of it against the current program for that grade, before anything is called curriculum-aligned.
 *
 * Section keywords follow the rule in [LessonSection]: extra words a person might use when asking, never
 * question words (what, how, why, when, where, who, which).
 */
object CurriculumHistoryGeography {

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

    // ------------------------------------------------------------------ History, grade 7: the Illyrians

    val illyriansLesson = Lesson(
        id = "lesson_illyrians",
        title = "The Illyrians",
        subject = "History",
        grade = 7,
        sections = listOf(
            section("s1", "Who were the Illyrians?", introWords + listOf("illyrian", "illyrians", "illyria", "ancient", "tribes", "balkans", "ancestors"),
                "The Illyrians were a group of ancient peoples who lived in the western Balkans, including the land of present-day Albania.",
                "They were not one state. They were many tribes, each with its own chiefs or kings.",
                "Many historians believe that Albanians descend at least in part from the Illyrians, although this question is still debated."),
            section("s2", "Life, trade, and the Greek colonies",
                listOf("life", "trade", "colony", "colonies", "greek", "epidamnos", "apollonia", "durres", "hillfort", "coast", "sea"),
                "Most Illyrians were farmers and herders. They lived in villages and in hilltop forts, and they were skilled metalworkers and sailors.",
                "From the seventh century BC, Greek colonists founded cities on the Illyrian coast. Epidamnos, which is today's Durrës, was one of them. Apollonia was founded soon afterwards.",
                "The Greek cities traded with the Illyrian tribes, and the two peoples learned from each other."),
            section("s3", "Kings and queens",
                listOf("king", "queen", "kings", "queens", "bardhyl", "teuta", "genthius", "kingdom", "ruler", "rulers"),
                "In the fourth century BC, King Bardhyl built a strong Illyrian kingdom. He was defeated by Philip the Second of Macedon, the father of Alexander the Great.",
                "In the third century BC, Queen Teuta ruled the Ardiaei, a tribe with a powerful fleet. Her ships raided the Adriatic, and this led to war with Rome.",
                "The last Illyrian king was Genthius."),
            section("s4", "Rome arrives",
                listOf("rome", "roman", "romans", "conquest", "province", "illyricum", "egnatia", "road", "roads", "empire"),
                "In one hundred and sixty-eight BC, Rome defeated King Genthius. The Illyrian lands gradually came under Roman rule.",
                "The Romans organized the region as a province called Illyricum.",
                "They built roads, such as the Via Egnatia, which began at the Adriatic coast near Durrës and Apollonia and crossed the Balkans. Roman law, Latin, and Roman city life spread along it."),
            section("s5", "Key takeaway", takeawayWords,
                "The Illyrians were many tribes living in the western Balkans, including present-day Albania.",
                "Greek colonies such as Epidamnos, today's Durrës, grew up on their coast.",
                "Illyrian kings and queens resisted Rome, but Rome conquered the region after one hundred and sixty-eight BC.")
        )
    )

    val illyriansQuiz = QuizSet(
        id = "quiz_illyrians",
        title = "The Illyrians",
        category = Curriculum.categoryFor("History", 7),
        subject = "History",
        grade = 7,
        questions = listOf(
            q("il_q1", "Which modern Albanian city grew from the Greek colony of Epidamnos?", 1,
                "Epidamnos was founded by Greek colonists in the seventh century BC. Today it is Durrës.",
                "Shkodër", "Durrës", "Vlorë", "Korçë"),
            q("il_q2", "Which Illyrian queen ruled in the third century BC?", 3,
                "Queen Teuta ruled the Ardiaei and her fleet raided the Adriatic.",
                "Cleopatra", "Olympias", "Genthius", "Teuta"),
            q("il_q3", "Which power defeated the last Illyrian king, Genthius, in one hundred and sixty-eight BC?", 0,
                "Rome defeated King Genthius, and the Illyrian lands came under Roman rule.",
                "Rome", "Persia", "Egypt", "Carthage"),
            q("il_q4", "What did the Romans call the province formed from the Illyrian lands?", 2,
                "The Romans called it Illyricum.",
                "Dacia", "Gaul", "Illyricum", "Hispania")
        )
    )

    // ------------------------------------------------------------------ History, grade 7: ancient Greece

    val greeceLesson = Lesson(
        id = "lesson_ancient_greece",
        title = "Ancient Greece",
        subject = "History",
        grade = 7,
        sections = listOf(
            section("s1", "City-states", introWords + listOf("greece", "greek", "polis", "city", "states", "athens", "sparta", "corinth", "thebes"),
                "Ancient Greece was not one country. It was made up of many independent city-states, each with its own government and army.",
                "The most famous were Athens and Sparta. Corinth and Thebes were also powerful.",
                "The Greeks spoke the same language, honored the same gods, and met every four years at Olympia for the Olympic Games. By tradition, the first games were held in seven hundred and seventy-six BC."),
            section("s2", "Athens and democracy",
                listOf("democracy", "athens", "vote", "voting", "assembly", "citizens", "demos", "kratos", "government"),
                "In the fifth century BC, Athens developed an early form of democracy. The word comes from the Greek words demos, meaning people, and kratos, meaning power.",
                "Citizens met in an assembly and voted directly on laws and on war and peace.",
                "But only free adult men born in Athens counted as citizens. Women, slaves, and foreigners could not vote."),
            section("s3", "Sparta",
                listOf("sparta", "spartan", "spartans", "soldiers", "army", "military", "warrior", "warriors", "training"),
                "Sparta was a military society. Boys left their families at the age of seven to train as soldiers.",
                "Spartan soldiers were famous for their discipline and courage.",
                "Spartans valued simple living and strength, while Athenians valued debate, art, and trade."),
            section("s4", "War, thinkers, and legacy",
                listOf("persian", "wars", "marathon", "salamis", "socrates", "plato", "aristotle", "alexander", "philosophy", "theater", "theatre", "olympic", "parthenon"),
                "The Greek city-states joined forces to defeat the Persian invasions, at Marathon in four hundred and ninety BC and at Salamis in four hundred and eighty BC.",
                "Greek thinkers such as Socrates, Plato, and Aristotle asked questions about nature, justice, and how to live. Greek builders raised temples such as the Parthenon, and Greek writers created theater.",
                "Alexander the Great, a king from Macedon in northern Greece, conquered the Persian Empire. By his death in three hundred and twenty-three BC, his empire reached as far as India, and Greek culture had spread across a huge area."),
            section("s5", "Key takeaway", takeawayWords,
                "Ancient Greece was a world of independent city-states that shared a language and religion.",
                "Athens developed democracy, and Sparta was a military society.",
                "Greek ideas in politics, philosophy, art, and sport still shape our world.")
        )
    )

    val greeceQuiz = QuizSet(
        id = "quiz_ancient_greece",
        title = "Ancient Greece",
        category = Curriculum.categoryFor("History", 7),
        subject = "History",
        grade = 7,
        questions = listOf(
            q("ag_q1", "What does the word democracy mean?", 2,
                "Democracy comes from the Greek words for people and power. It means rule by the people.",
                "Rule by one king", "Rule by the army", "Rule by the people", "Rule by the rich"),
            q("ag_q2", "Where were the first Olympic Games held?", 0,
                "The Olympic Games were held at Olympia, which gave them their name.",
                "Olympia", "Athens", "Sparta", "Corinth"),
            q("ag_q3", "Which Greek city-state trained its boys from a young age to be soldiers?", 3,
                "Sparta was a military society, and boys began their training at the age of seven.",
                "Athens", "Olympia", "Delphi", "Sparta"),
            q("ag_q4", "Which philosopher was the teacher of Alexander the Great?", 1,
                "Aristotle was Alexander's teacher when Alexander was a young prince.",
                "Plato", "Aristotle", "Socrates", "Pythagoras")
        )
    )

    // ------------------------------------------------------------------ History, grade 8: Skanderbeg

    val skanderbegLesson = Lesson(
        id = "lesson_skanderbeg",
        title = "Skanderbeg and the Albanian Resistance",
        subject = "History",
        grade = 8,
        sections = listOf(
            section("s1", "A boy at the Ottoman court", introWords + listOf("skanderbeg", "gjergj", "kastrioti", "iskander", "ottoman", "ottomans", "hostage", "childhood"),
                "Gjergj Kastrioti was born around fourteen oh five, into a noble Albanian family.",
                "As a boy, he was taken to the Ottoman court, where he was educated and trained as a soldier. He became a skilled officer.",
                "The Ottomans called him Iskander Bey, after Alexander the Great. In Albanian, the name became Skanderbeg."),
            section("s2", "Return to Krujë",
                listOf("kruje", "return", "flag", "eagle", "banner", "rebellion", "revolt", "fourteen", "forty-three"),
                "In fourteen forty-three, Skanderbeg left the Ottoman army during a campaign and returned to Krujë.",
                "He took control of the city and raised the Albanian flag, a red banner with a black double-headed eagle.",
                "This flag is still the flag of Albania today."),
            section("s3", "The League of Lezhë",
                listOf("lezhe", "league", "princes", "alliance", "unite", "united", "leader", "nobles", "fourteen", "forty-four"),
                "In fourteen forty-four, Albanian princes met at Lezhë and formed an alliance, known as the League of Lezhë.",
                "They chose Skanderbeg as their leader. For the first time in a long while, the Albanian lords acted together.",
                "Skanderbeg also sought help from Venice, Naples, and other European states."),
            section("s4", "Twenty-five years of resistance",
                listOf("resistance", "siege", "sieges", "battle", "battles", "defend", "defense", "defence", "death", "died", "legacy", "hero"),
                "For about twenty-five years, Skanderbeg defeated much larger Ottoman armies. He used mountain terrain, surprise attacks, and quick movement.",
                "Ottoman sieges of Krujë failed in fourteen fifty, fourteen sixty-six, and fourteen sixty-seven.",
                "Skanderbeg died in Lezhë in January fourteen sixty-eight. Without him, the resistance weakened, and Krujë fell to the Ottomans in fourteen seventy-eight.",
                "Today he is remembered as Albania's national hero, and his statue stands in the main square of Tirana."),
            section("s5", "Key takeaway", takeawayWords,
                "Skanderbeg, born Gjergj Kastrioti, returned to Albania in fourteen forty-three and raised the flag at Krujë.",
                "The League of Lezhë in fourteen forty-four united Albanian princes under his leadership.",
                "He resisted the Ottomans for about twenty-five years and is Albania's national hero.")
        )
    )

    val skanderbegQuiz = QuizSet(
        id = "quiz_skanderbeg",
        title = "Skanderbeg and the Albanian resistance",
        category = Curriculum.categoryFor("History", 8),
        subject = "History",
        grade = 8,
        questions = listOf(
            q("sk_q1", "In which year did Albanian princes form the League of Lezhë?", 0,
                "The League of Lezhë was formed in fourteen forty-four, and Skanderbeg was chosen as its leader.",
                "Fourteen forty-four", "Fourteen fifty-three", "Fifteen twelve", "Fourteen sixty-eight"),
            q("sk_q2", "The name Skanderbeg recalls which famous ruler?", 2,
                "Iskander is the Turkish form of Alexander. The Ottomans named him after Alexander the Great.",
                "Julius Caesar", "Genghis Khan", "Alexander the Great", "Napoleon"),
            q("sk_q3", "What color is the background of the flag Skanderbeg raised at Krujë?", 1,
                "The flag is red with a black double-headed eagle.",
                "Blue", "Red", "Green", "White"),
            q("sk_q4", "For about how many years did Skanderbeg lead the resistance against the Ottomans?", 3,
                "He led the resistance from fourteen forty-three until his death in fourteen sixty-eight, about twenty-five years.",
                "Five", "Ten", "Fifty", "Twenty-five")
        )
    )

    // ------------------------------------------------------------------ History, grade 9: Industrial Revolution

    val industrialLesson = Lesson(
        id = "lesson_industrial_revolution",
        title = "The Industrial Revolution",
        subject = "History",
        grade = 9,
        sections = listOf(
            section("s1", "A new way of making things", introWords + listOf("industrial", "revolution", "industry", "factory", "factories", "machines", "britain", "england"),
                "The Industrial Revolution began in Britain in the late eighteenth century.",
                "Before it, most goods were made by hand, at home or in small workshops, and most people lived and worked in the countryside.",
                "During the Industrial Revolution, machines driven by new sources of power began to make goods in large quantities, in factories."),
            section("s2", "Power and inventions",
                listOf("steam", "engine", "engines", "watt", "coal", "iron", "textile", "textiles", "cotton", "spinning", "weaving", "inventions"),
                "The steam engine, greatly improved by James Watt in the seventeen sixties and seventies, burned coal to produce power.",
                "Machines for spinning and weaving cotton made cloth far faster than hand workers could.",
                "Cheap iron and coal supplied the factories, the machines, and later the railways."),
            section("s3", "Railways and cities",
                listOf("railway", "railways", "railroad", "train", "trains", "stephenson", "cities", "urbanization", "urbanisation", "transport", "canal"),
                "In eighteen twenty-five, the first public railway to use steam locomotives opened in England. Trains soon carried goods and people quickly and cheaply.",
                "Factory towns grew into large cities, as people moved from the countryside to find work. This movement is called urbanization.",
                "Industry spread from Britain to Belgium, France, Germany, the United States, and many other countries."),
            section("s4", "Good and bad effects",
                listOf("effects", "child", "labor", "labour", "working", "conditions", "pollution", "union", "unions", "reform", "wages", "living"),
                "Industry produced more goods at lower prices, created new jobs, and, in time, raised living standards.",
                "But early factory towns were crowded and polluted. Workers, including children, often worked long hours for low pay in dangerous conditions.",
                "Over time, workers formed trade unions, and governments passed laws limiting child labor and improving working conditions."),
            section("s5", "Key takeaway", takeawayWords,
                "The Industrial Revolution began in Britain and moved production from homes to factories.",
                "Steam power, coal, iron, and railways drove the change, and cities grew quickly.",
                "It brought wealth and new goods, but also hard conditions that led to reforms.")
        )
    )

    val industrialQuiz = QuizSet(
        id = "quiz_industrial_revolution",
        title = "The Industrial Revolution",
        category = Curriculum.categoryFor("History", 9),
        subject = "History",
        grade = 9,
        questions = listOf(
            q("ir_q1", "In which country did the Industrial Revolution begin?", 3,
                "The Industrial Revolution began in Britain in the late eighteenth century.",
                "France", "Russia", "Italy", "Britain"),
            q("ir_q2", "What powered many early factories and railways?", 1,
                "Steam engines burned coal to produce power for factories and locomotives.",
                "Wind turbines", "Steam engines", "Solar panels", "Electric batteries"),
            q("ir_q3", "What does urbanization mean?", 2,
                "Urbanization is the movement of people from the countryside to live in towns and cities.",
                "People moving to the countryside", "Building more farms", "People moving to live in cities", "Making goods by hand"),
            q("ir_q4", "Which of these was a problem in early factory towns?", 0,
                "Many workers, including children, worked long hours in dangerous conditions, and the towns were crowded and polluted.",
                "Child labor and crowded housing", "Free university for all", "Clean air everywhere", "Very short working days")
        )
    )

    // ------------------------------------------------------------------ Geography, grade 7: maps

    val mapsLesson = Lesson(
        id = "lesson_maps",
        title = "Maps and Coordinates",
        subject = "Geography",
        grade = 7,
        sections = listOf(
            section("s1", "Reading a map", introWords + listOf("map", "maps", "legend", "key", "symbols", "title", "atlas"),
                "A map is a drawing of an area as seen from above. It shows where places are and how they relate to each other.",
                "Most maps have a title, a scale, a compass direction, and a legend. The legend, also called the key, explains what the symbols and colors on the map mean.",
                "To read a map well, look at the title first, then the legend, and then the scale."),
            section("s2", "Directions",
                listOf("direction", "directions", "compass", "north", "south", "east", "west", "northeast", "southwest", "rose"),
                "The four main directions are north, south, east, and west. They are shown on a compass rose.",
                "Between them are the in-between directions: northeast, southeast, southwest, and northwest.",
                "On most maps, north is at the top."),
            section("s3", "Scale",
                listOf("scale", "distance", "measure", "ruler", "centimeter", "centimetre", "kilometer", "kilometre", "real", "life"),
                "The scale tells you how a distance on the map relates to the real distance on the ground.",
                "If the scale says one centimeter stands for one kilometer, then two towns five centimeters apart on the map are five kilometers apart in real life.",
                "A map with a large scale shows a small area in detail. A map with a small scale shows a large area with less detail."),
            section("s4", "Latitude and longitude",
                listOf("latitude", "longitude", "equator", "meridian", "prime", "greenwich", "coordinates", "degrees", "hemisphere", "grid", "globe"),
                "We can describe any place on Earth with two numbers, called coordinates. They are measured in degrees.",
                "Latitude measures how far north or south of the equator a place is. The equator is zero degrees latitude, and the North Pole is ninety degrees north.",
                "Longitude measures how far east or west of the prime meridian a place is. The prime meridian is zero degrees longitude, and it passes through Greenwich, in London.",
                "Albania lies at about forty-one degrees north and twenty degrees east."),
            section("s5", "Key takeaway", takeawayWords,
                "A map shows an area from above. Use the legend, the compass, and the scale to read it.",
                "The scale links map distance to real distance.",
                "Latitude and longitude give the exact position of any place on Earth.")
        )
    )

    val mapsQuiz = QuizSet(
        id = "quiz_maps",
        title = "Maps and coordinates",
        category = Curriculum.categoryFor("Geography", 7),
        subject = "Geography",
        grade = 7,
        questions = listOf(
            q("mp_q1", "What does a map legend explain?", 1,
                "The legend, or key, explains the meaning of the symbols and colors on a map.",
                "The scale only", "The meaning of the symbols", "The weather", "The date of the map"),
            q("mp_q2", "The equator is the line of how many degrees latitude?", 0,
                "The equator is zero degrees latitude. It divides the Earth into northern and southern halves.",
                "Zero", "Ninety", "One hundred and eighty", "Forty-five"),
            q("mp_q3", "In which direction do lines of longitude run?", 2,
                "Lines of longitude run from the North Pole to the South Pole, which means north to south.",
                "East to west", "Round and round", "North to south", "Diagonally"),
            q("mp_q4", "On a map, one centimeter stands for one kilometer. Two towns are five centimeters apart. How far apart are they in real life?", 3,
                "Five centimeters at one kilometer per centimeter is five kilometers.",
                "Fifty kilometers", "Five hundred meters", "Fifty meters", "Five kilometers")
        )
    )

    // ------------------------------------------------------------------ Geography, grade 7: Albania

    val albaniaLandLesson = Lesson(
        id = "lesson_albania_land",
        title = "The Land and Waters of Albania",
        subject = "Geography",
        grade = 7,
        sections = listOf(
            section("s1", "Where Albania is", introWords + listOf("albania", "location", "balkans", "border", "borders", "tirana", "neighbours", "neighbors", "coast", "adriatic", "ionian"),
                "Albania lies on the Balkan Peninsula, in southeastern Europe. Its capital is Tirana.",
                "It borders Montenegro, Kosovo, North Macedonia, and Greece.",
                "In the west, Albania has a coast on two seas. The Adriatic Sea lies along the northern part, and the Ionian Sea along the south. Across the Adriatic is Italy."),
            section("s2", "Mountains and lowlands",
                listOf("mountain", "mountains", "hills", "korab", "alps", "peak", "highest", "lowland", "lowlands", "plain", "plains", "relief"),
                "Most of Albania is hilly or mountainous. In the north are the Albanian Alps, also called the Accursed Mountains.",
                "The highest peak in Albania is Mount Korab, on the border with North Macedonia. It rises to just over two thousand seven hundred meters.",
                "Along the western coast lies a wide lowland. This is the most fertile land in the country, and many people live and farm there."),
            section("s3", "Rivers",
                listOf("river", "rivers", "drin", "vjosa", "shkumbin", "mat", "seman", "dam", "dams", "wild"),
                "Albania has many rivers that flow from the mountains to the sea. The main ones include the Drin, the Mat, the Shkumbin, the Seman, and the Vjosa.",
                "Dams on the Drin supply much of the country's electricity.",
                "The Vjosa is known as one of the last big wild rivers in Europe, because most of it still flows free, without dams. In twenty twenty-three, part of it was declared a national park."),
            section("s4", "Lakes and climate",
                listOf("lake", "lakes", "shkoder", "ohrid", "prespa", "climate", "mediterranean", "summer", "winter", "weather"),
                "Lake Shkodër, shared with Montenegro, is the largest lake in southern Europe. Lake Ohrid and Lake Prespa are shared with North Macedonia.",
                "Lake Ohrid is one of the oldest and deepest lakes in Europe, and it is a World Heritage Site.",
                "Along the coast, the climate is Mediterranean, with hot, dry summers and mild, rainy winters. In the mountains, winters are cold, and snow can lie for months."),
            section("s5", "Key takeaway", takeawayWords,
                "Albania is on the Balkan Peninsula, with coasts on the Adriatic and Ionian seas.",
                "Most of the country is mountainous. Mount Korab is the highest peak, and a fertile lowland lies along the coast.",
                "Its rivers and lakes include the Drin, the Vjosa, and Lake Shkodër, and its coastal climate is Mediterranean.")
        )
    )

    val albaniaLandQuiz = QuizSet(
        id = "quiz_albania_land",
        title = "The land and waters of Albania",
        category = Curriculum.categoryFor("Geography", 7),
        subject = "Geography",
        grade = 7,
        questions = listOf(
            q("al_q1", "Which two seas does Albania have a coast on?", 2,
                "Albania has a coast on the Adriatic Sea in the north and the Ionian Sea in the south.",
                "The Black Sea and the Aegean Sea", "The Red Sea and the Adriatic Sea", "The Adriatic Sea and the Ionian Sea", "The Baltic Sea and the Ionian Sea"),
            q("al_q2", "Which lake is shared by Albania and Montenegro?", 3,
                "Lake Shkodër is shared by the two countries and is the largest lake in southern Europe.",
                "Lake Ohrid", "Lake Prespa", "Lake Geneva", "Lake Shkodër"),
            q("al_q3", "What is the name of the highest mountain in Albania?", 0,
                "Mount Korab, on the border with North Macedonia, is the highest peak in Albania.",
                "Mount Korab", "Mount Olympus", "Mount Everest", "Mount Etna"),
            q("al_q4", "Which Albanian river is known as one of the last wild rivers in Europe?", 1,
                "The Vjosa still flows free for most of its length, without dams.",
                "The Drin", "The Vjosa", "The Danube", "The Seine")
        )
    )

    // ------------------------------------------------------------------ Geography, grade 8: resources and energy

    val resourcesLesson = Lesson(
        id = "lesson_resources_energy",
        title = "Natural Resources and Energy",
        subject = "Geography",
        grade = 8,
        sections = listOf(
            section("s1", "Natural resources", introWords + listOf("natural", "resources", "resource", "renewable", "nonrenewable", "materials", "nature"),
                "Natural resources are materials from nature that people use, such as water, soil, wood, minerals, and energy sources.",
                "Some resources are renewable. They are replaced by nature in a short time, or they do not run out. Sunlight, wind, and flowing water are examples.",
                "Others are non-renewable. Once they are used up, they are gone for a very long time. Coal, oil, and natural gas are examples."),
            section("s2", "Fossil fuels",
                listOf("fossil", "fuels", "fuel", "coal", "oil", "gas", "petroleum", "carbon", "dioxide", "pollution", "climate", "warming"),
                "Coal, oil, and natural gas are called fossil fuels. They formed over millions of years from the remains of dead plants and animals.",
                "Burning fossil fuels provides most of the world's energy, but it releases carbon dioxide. This gas traps heat in the atmosphere and adds to global warming.",
                "Burning them also pollutes the air."),
            section("s3", "Renewable energy",
                listOf("renewable", "solar", "wind", "hydropower", "hydroelectric", "water", "geothermal", "biomass", "electricity", "dam", "turbine"),
                "Renewable energy comes from sources that do not run out. These include the sun, wind, flowing water, and heat from inside the Earth.",
                "Hydropower uses moving water to turn turbines that make electricity. Almost all of Albania's electricity comes from hydropower, mostly from dams on the Drin river.",
                "Solar panels turn sunlight into electricity, and Albania gets a lot of sunshine. Wind turbines use moving air."),
            section("s4", "Using resources wisely",
                listOf("sustainable", "sustainability", "save", "saving", "waste", "reduce", "reuse", "recycle", "recycling", "conservation", "efficient"),
                "Resources are limited, so we must use them wisely. Using resources in a way that leaves enough for the future is called sustainable use.",
                "We can reduce what we use, reuse things, and recycle materials such as paper, glass, and metal.",
                "Saving energy and water at home, turning off lights, and choosing public transport all help."),
            section("s5", "Key takeaway", takeawayWords,
                "Renewable resources are replaced by nature. Non-renewable resources, such as fossil fuels, are limited.",
                "Burning fossil fuels releases carbon dioxide and adds to global warming.",
                "Hydropower, solar, and wind provide renewable energy, and everyone can help by reducing, reusing, and recycling.")
        )
    )

    val resourcesQuiz = QuizSet(
        id = "quiz_resources_energy",
        title = "Natural resources and energy",
        category = Curriculum.categoryFor("Geography", 8),
        subject = "Geography",
        grade = 8,
        questions = listOf(
            q("re_q1", "Which of these is a non-renewable resource?", 0,
                "Coal is a fossil fuel. It took millions of years to form and cannot be replaced quickly.",
                "Coal", "Wind", "Sunlight", "Flowing water"),
            q("re_q2", "What does hydropower use to make electricity?", 1,
                "Hydropower uses moving water to turn turbines.",
                "Burning coal", "Moving water", "Wind", "The heat of the Earth"),
            q("re_q3", "Which gas, released when fossil fuels burn, adds to global warming?", 3,
                "Burning fossil fuels releases carbon dioxide, which traps heat in the atmosphere.",
                "Oxygen", "Nitrogen", "Helium", "Carbon dioxide"),
            q("re_q4", "What does renewable mean?", 2,
                "A renewable resource is replaced by nature in a short time, or does not run out.",
                "Made in a factory", "Impossible to use", "Replaced by nature in a short time", "Found only underground")
        )
    )

    // ------------------------------------------------------------------ Geography, grade 9: population and migration

    val populationLesson = Lesson(
        id = "lesson_population",
        title = "Population and Migration",
        subject = "Geography",
        grade = 9,
        sections = listOf(
            section("s1", "Population and density", introWords + listOf("population", "people", "density", "populated", "crowded", "square", "kilometer", "kilometre"),
                "Population is the number of people living in a place. The world's population passed eight billion people in twenty twenty-two, according to the United Nations.",
                "Population density is the number of people per square kilometer. It is found by dividing the population by the area.",
                "People are not spread evenly. Cities, river valleys, and coasts are densely populated, while deserts, high mountains, and polar regions have very few people."),
            section("s2", "Why populations change",
                listOf("birth", "rate", "death", "growth", "natural", "increase", "decrease", "health", "healthcare", "medicine", "fertility"),
                "A population changes through births, deaths, and migration.",
                "The birth rate is the number of births per thousand people in a year, and the death rate is the number of deaths. When births are more than deaths, there is a natural increase.",
                "Better medicine, food, and clean water lowered death rates around the world, and this made populations grow quickly. In many countries, families are now smaller, and growth is slowing."),
            section("s3", "Cities grow",
                listOf("city", "cities", "urban", "urbanization", "urbanisation", "rural", "countryside", "village", "towns", "megacity"),
                "Urbanization is the growth of towns and cities, as more people move from the countryside to live in them.",
                "In two thousand and seven, for the first time, more than half of the world's people lived in cities.",
                "People move to cities for jobs, schools, and hospitals. But fast-growing cities can face crowded housing, traffic, and pollution."),
            section("s4", "Migration",
                listOf("migration", "migrate", "migrant", "migrants", "emigration", "immigration", "push", "pull", "factors", "refugee", "refugees", "abroad", "move"),
                "Migration is the movement of people from one place to another to live. Emigration means leaving a country, and immigration means arriving in a new one.",
                "Push factors drive people away from a place, such as war, poverty, or a lack of jobs. Pull factors attract people to a place, such as jobs, safety, and good schools.",
                "Many Albanians have moved abroad, especially since the nineteen nineties. Money they send home, called remittances, is an important part of the Albanian economy."),
            section("s5", "Key takeaway", takeawayWords,
                "Population density is people divided by area, and people live unevenly across the world.",
                "Populations change through births, deaths, and migration.",
                "Push and pull factors explain why people move, and urbanization is the growth of cities.")
        )
    )

    val populationQuiz = QuizSet(
        id = "quiz_population",
        title = "Population and migration",
        category = Curriculum.categoryFor("Geography", 9),
        subject = "Geography",
        grade = 9,
        questions = listOf(
            q("po_q1", "How do you calculate population density?", 3,
                "Population density is the number of people divided by the area they live in.",
                "Births minus deaths", "Area divided by people", "Total area only", "People divided by area"),
            q("po_q2", "Which of these is a push factor for migration?", 2,
                "A push factor drives people away from a place. War is a strong push factor.",
                "A good school abroad", "A well-paid job abroad", "War at home", "Safe cities abroad"),
            q("po_q3", "What does emigration mean?", 1,
                "Emigration means leaving your own country to live somewhere else.",
                "Moving into a country", "Leaving your country to live elsewhere", "Visiting for a day", "Being born abroad"),
            q("po_q4", "When is there a natural increase in a population?", 0,
                "A natural increase happens when births are more than deaths.",
                "When births are more than deaths", "When people leave", "When deaths are more than births", "When cities grow")
        )
    )

    // ------------------------------------------------------------------ the lists

    /** In display order: area and subject, then grade ([Curriculum.sortKey]). */
    val all: List<Lesson> = listOf(
        illyriansLesson, greeceLesson, skanderbegLesson, industrialLesson,
        mapsLesson, albaniaLandLesson, resourcesLesson, populationLesson
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }

    val allQuizzes: List<QuizSet> = listOf(
        illyriansQuiz, greeceQuiz, skanderbegQuiz, industrialQuiz,
        mapsQuiz, albaniaLandQuiz, resourcesQuiz, populationQuiz
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }
}
