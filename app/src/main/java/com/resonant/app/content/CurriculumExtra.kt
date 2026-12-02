package com.resonant.app.content

/**
 * Sixth wave of lessons grouped by subject and grade (see [Curriculum]): eight lessons with a quiz for each,
 * for English, Math, Biology and the first graded Computer science lessons. Same shape as [CurriculumMore]:
 * five sections, the last one "Key takeaway", short sentences, no symbols, numbers written as words.
 *
 * These are original summaries of common topics, NOT text from an Albanian textbook. The topics and the grade
 * given to each are provisional: a teacher must check them against the current program for that grade before
 * anything is called curriculum-aligned.
 */
object CurriculumExtra {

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

    val persuasiveLesson = Lesson(
        id = "lesson_persuasive_writing",
        title = "Persuasive Writing",
        subject = "English",
        grade = 9,
        sections = listOf(
            section("s1", "What persuasive writing does", introWords + listOf("persuade", "persuasive", "argument", "opinion", "convince", "audience", "purpose", "speech", "essay", "editorial"),
                "Persuasive writing tries to convince the reader to agree with an opinion or to take an action.",
                "Speeches, advertisements, letters to a newspaper, and opinion articles are all persuasive.",
                "Good persuasion is not just strong feeling. It gives reasons and evidence that the reader can check.",
                "Before you write, decide who your audience is and what you want them to think or do."),
            section("s2", "Building the argument",
                listOf("claim", "reason", "reasons", "evidence", "example", "examples", "fact", "facts", "expert", "structure", "introduction", "conclusion"),
                "Start with a clear claim, which is the main point you want the reader to accept.",
                "Give two or three reasons. In each paragraph, state one reason and support it with evidence, such as a fact, an example, or the words of an expert.",
                "Explain how the evidence supports the claim, instead of just listing it.",
                "End with a conclusion that repeats the claim in fresh words and tells the reader what to do next."),
            section("s3", "Persuasive techniques",
                listOf("technique", "techniques", "rhetorical", "question", "rule", "three", "emotive", "emotional", "language", "tone", "appeal", "direct", "address"),
                "Writers use techniques to make an argument stronger.",
                "A rhetorical question is asked for effect, not for an answer. For example, who wants to study in a cold, dark classroom?",
                "The rule of three groups three words or ideas together, because three feels complete and easy to remember.",
                "Emotive language uses strong words to stir feelings, and direct address, such as the word you, makes the reader feel involved.",
                "Use these tools with care. Too many can sound false and weaken your argument."),
            section("s4", "Considering the other side",
                listOf("counterargument", "opposing", "opposite", "other", "side", "view", "rebuttal", "fair", "respect", "bias", "balanced", "respond"),
                "A strong writer thinks about what people who disagree might say. This is called a counterargument.",
                "State the opposing view fairly, and then answer it with a better reason or better evidence. This is called a rebuttal.",
                "Doing this shows the reader that you have thought about the question, and it makes you more believable.",
                "Avoid insults and exaggeration. They weaken the argument and lose the reader's trust."),
            section("s5", "Key takeaway", takeawayWords,
                "Persuasive writing uses a clear claim, reasons, and evidence to convince a reader.",
                "Techniques such as rhetorical questions and the rule of three add force when used with care.",
                "Answering the other side fairly makes the argument stronger.")
        )
    )

    val persuasiveQuiz = QuizSet(
        id = "quiz_persuasive_writing",
        title = "Persuasive writing",
        category = Curriculum.categoryFor("English", 9),
        subject = "English",
        grade = 9,
        questions = listOf(
            q("pw_q1", "What is a claim in persuasive writing?", 0,
                "A claim is the main point you want the reader to accept. Reasons and evidence then support it.",
                "The main point you want the reader to accept", "A list of insults", "The last word of a speech", "A rhetorical question"),
            q("pw_q2", "What should each paragraph of the argument contain?", 2,
                "Each paragraph states one reason and supports it with evidence such as a fact, an example, or the words of an expert.",
                "Only strong feelings", "A random fact", "One reason supported with evidence", "A rebuttal and nothing else"),
            q("pw_q3", "What is a rhetorical question?", 3,
                "A rhetorical question is asked for effect, not for an answer.",
                "A question that must be answered in writing", "A question for a teacher only", "A question with a hidden answer", "A question asked for effect, not for an answer"),
            q("pw_q4", "What is a rebuttal?", 1,
                "A rebuttal answers an opposing view with a better reason or better evidence.",
                "A word that stirs feelings", "An answer to an opposing view", "The introduction of an essay", "A group of three ideas")
        )
    )

    val statisticsLesson = Lesson(
        id = "lesson_statistics",
        title = "Mean, Median, and Mode",
        subject = "Math",
        grade = 8,
        sections = listOf(
            section("s1", "Why we summarize data", introWords + listOf("data", "average", "averages", "statistics", "typical", "set", "list", "survey"),
                "Data is a collection of facts or numbers, such as the marks of a class or the daily temperatures in a week.",
                "A list of many numbers is hard to understand at a glance, so we describe it with one typical value, called an average.",
                "There are three common averages: the mean, the median, and the mode. Each one tells us something different."),
            section("s2", "The mean",
                listOf("mean", "add", "divide", "total", "sum", "equal", "share", "evenly"),
                "To find the mean, add all the values and divide the total by how many values there are.",
                "Take the numbers two, three, three, five, and seven. They add up to twenty. There are five numbers, so the mean is twenty divided by five, which is four.",
                "The mean is like sharing the total out equally, so that everyone gets the same amount."),
            section("s3", "The median and the mode",
                listOf("median", "mode", "middle", "order", "ordered", "common", "frequent", "often", "popular"),
                "The median is the middle value when the numbers are put in order from smallest to largest.",
                "For two, three, three, five, and seven, the middle number is three, so the median is three.",
                "If there are two middle numbers, the median is halfway between them. For two, four, six, and eight, the median is five.",
                "The mode is the value that appears most often. In the first list the mode is three, because it appears twice.",
                "A list can have more than one mode, or no mode at all if every value appears once."),
            section("s4", "The range and choosing an average",
                listOf("range", "spread", "largest", "smallest", "outlier", "outliers", "unusual", "extreme", "best", "choose"),
                "The range tells us how spread out the data is. It is the largest value minus the smallest value.",
                "In the first list the range is seven minus two, which is five.",
                "One very large or very small value, called an outlier, pulls the mean toward it, but it hardly changes the median.",
                "So for house prices or salaries, where a few values are huge, the median is often a fairer typical value than the mean."),
            section("s5", "Key takeaway", takeawayWords,
                "The mean is the total divided by the number of values.",
                "The median is the middle value in order, and the mode is the most common value.",
                "The range shows the spread, and an outlier can change the mean a lot.")
        )
    )

    val statisticsQuiz = QuizSet(
        id = "quiz_statistics",
        title = "Mean, median, and mode",
        category = Curriculum.categoryFor("Math", 8),
        subject = "Math",
        grade = 8,
        questions = listOf(
            q("st_q1", "What is the mean of two, four, and six?", 1,
                "Add two, four, and six to get twelve, then divide by three to get four.",
                "Two", "Four", "Six", "Twelve"),
            q("st_q2", "What is the median of one, three, five, seven, and nine?", 3,
                "The median is the middle value in order. Here the middle number is five.",
                "Three", "Seven", "Nine", "Five"),
            q("st_q3", "Which average is the value that appears most often?", 0,
                "The mode is the value that appears most often.",
                "The mode", "The median", "The mean", "The range"),
            q("st_q4", "What is the range of four, nine, and fourteen?", 2,
                "The range is the largest value minus the smallest value. Fourteen minus four is ten.",
                "Five", "Nine", "Ten", "Fourteen")
        )
    )

    val probabilityLesson = Lesson(
        id = "lesson_probability",
        title = "Probability",
        subject = "Math",
        grade = 9,
        sections = listOf(
            section("s1", "Measuring chance", introWords + listOf("probability", "chance", "likely", "unlikely", "certain", "impossible", "event", "outcome", "outcomes", "fair", "scale"),
                "Probability measures how likely it is that an event will happen.",
                "It is written as a number from zero to one. Zero means the event is impossible, and one means it is certain.",
                "An event that is just as likely to happen as not has a probability of one half. This is called an even chance.",
                "A fair coin, die, or spinner has outcomes that are all equally likely."),
            section("s2", "Calculating probability",
                listOf("calculate", "formula", "favourable", "favorable", "fraction", "coin", "die", "dice", "spinner", "cards", "marbles", "bag"),
                "When all outcomes are equally likely, the probability of an event is the number of ways it can happen divided by the total number of outcomes.",
                "A fair die has six faces. The probability of rolling a four is one sixth, because there is one four among six equally likely faces.",
                "The probability of rolling an even number is three sixths, which simplifies to one half, because two, four, and six are even.",
                "A bag has three red marbles and one blue marble. The probability of picking blue is one quarter."),
            section("s3", "Events that do not happen",
                listOf("complement", "not", "opposite", "sum", "add", "adds", "rain", "tails", "heads"),
                "The probabilities of all the possible outcomes add up to one.",
                "So the probability that an event does not happen is one minus the probability that it does.",
                "If the probability of rain is one quarter, the probability of no rain is three quarters.",
                "For a fair coin, the probability of heads is one half, and the probability of tails is also one half. Together they make one."),
            section("s4", "Experiments and many trials",
                listOf("experiment", "experiments", "trial", "trials", "frequency", "relative", "repeat", "results", "predict", "prediction", "random"),
                "We can also find probability by experiment. We repeat a trial many times and count how often the event happens.",
                "The relative frequency is the number of times the event happened divided by the number of trials.",
                "If you toss a coin ten times, you may not get exactly five heads. That is normal, because chance is random.",
                "The more trials you do, the closer the relative frequency usually gets to the true probability.",
                "Probability cannot tell us what will happen next time. It tells us what to expect over many trials."),
            section("s5", "Key takeaway", takeawayWords,
                "Probability goes from zero, which is impossible, to one, which is certain.",
                "For equally likely outcomes, it is the favourable outcomes divided by all the outcomes.",
                "The probabilities of all outcomes add up to one, and many trials get close to the true value.")
        )
    )

    val probabilityQuiz = QuizSet(
        id = "quiz_probability",
        title = "Probability",
        category = Curriculum.categoryFor("Math", 9),
        subject = "Math",
        grade = 9,
        questions = listOf(
            q("pr_q1", "What does a probability of one mean?", 2,
                "A probability of one means the event is certain. Zero means it is impossible.",
                "The event is impossible", "The event is unlikely", "The event is certain", "The event has an even chance"),
            q("pr_q2", "What is the probability of rolling a six with a fair die?", 0,
                "A fair die has six equally likely faces, and only one of them is a six.",
                "One sixth", "One half", "Five sixths", "One quarter"),
            q("pr_q3", "The probability of rain is one third. What is the probability of no rain?", 3,
                "The two probabilities add up to one, so no rain is one minus one third, which is two thirds.",
                "One third", "One half", "One", "Two thirds"),
            q("pr_q4", "A bag has two red marbles and three blue marbles. What is the probability of picking red?", 1,
                "There are five marbles in all, and two of them are red, so the probability is two fifths.",
                "Two thirds", "Two fifths", "Three fifths", "One half")
        )
    )

    val nervousSystemLesson = Lesson(
        id = "lesson_nervous_system",
        title = "The Nervous System and the Senses",
        subject = "Biology",
        grade = 8,
        sections = listOf(
            section("s1", "The nervous system", introWords + listOf("nervous", "brain", "spinal", "cord", "nerve", "nerves", "neuron", "neurons", "signal", "signals", "control", "messages"),
                "The nervous system sends messages around the body and controls what we do, feel, and think.",
                "It has two main parts. The brain and the spinal cord make up the central nervous system. The nerves that reach every part of the body make up the peripheral nervous system.",
                "Nerves are made of nerve cells called neurons. They carry tiny electrical signals very quickly.",
                "The brain is protected by the skull, and the spinal cord is protected by the bones of the backbone."),
            section("s2", "The brain",
                listOf("cerebrum", "cerebellum", "stem", "thinking", "balance", "coordination", "hemisphere", "automatic"),
                "The cerebrum is the largest part of the brain. It handles thinking, memory, language, and the senses.",
                "The cerebellum sits at the back. It controls balance and coordination.",
                "The brain stem joins the brain to the spinal cord. It controls automatic actions such as the heartbeat and breathing.",
                "The brain is made of two halves, and each half mostly controls the opposite side of the body."),
            section("s3", "The senses",
                listOf("sense", "senses", "sight", "eye", "eyes", "hearing", "ear", "ears", "smell", "nose", "taste", "tongue", "touch", "skin", "receptor", "receptors"),
                "We have five main senses: sight, hearing, smell, taste, and touch.",
                "Each sense has special cells called receptors that detect a change, or stimulus, and turn it into a nerve signal.",
                "The eyes detect light, the ears detect sound, the nose detects chemicals in the air, the tongue detects chemicals in food, and the skin detects touch, pressure, heat, and pain.",
                "The signals travel along sensory neurons to the brain, which works out what they mean."),
            section("s4", "Reflexes",
                listOf("reflex", "reflexes", "reaction", "react", "fast", "stimulus", "response", "hot", "pain", "withdraw", "motor", "effector"),
                "A reflex is a fast, automatic response that does not wait for you to think.",
                "If you touch something hot, receptors in your skin send a signal along a sensory neuron to the spinal cord.",
                "The spinal cord passes the message straight to a motor neuron, and the muscle pulls your hand away before the brain has even felt the pain.",
                "Reflexes protect us from harm because they are faster than a decision made by the brain."),
            section("s5", "Key takeaway", takeawayWords,
                "The brain and spinal cord control the body, and nerves carry signals to and from them.",
                "Receptors in the senses detect changes and send signals to the brain.",
                "Reflexes are fast, automatic actions that protect us.")
        )
    )

    val nervousSystemQuiz = QuizSet(
        id = "quiz_nervous_system",
        title = "The nervous system and the senses",
        category = Curriculum.categoryFor("Biology", 8),
        subject = "Biology",
        grade = 8,
        questions = listOf(
            q("nvs_q1", "Which two parts make up the central nervous system?", 3,
                "The brain and the spinal cord make up the central nervous system. The nerves make up the peripheral nervous system.",
                "The nerves and the muscles", "The eyes and the ears", "The heart and the lungs", "The brain and the spinal cord"),
            q("nvs_q2", "Which part of the brain controls balance and coordination?", 0,
                "The cerebellum sits at the back of the brain and controls balance and coordination.",
                "The cerebellum", "The cerebrum", "The skull", "The spinal cord"),
            q("nvs_q3", "What do receptors do?", 2,
                "Receptors detect a change, or stimulus, and turn it into a nerve signal.",
                "They make muscles move", "They protect the brain", "They detect changes and turn them into nerve signals", "They join the brain to the spinal cord"),
            q("nvs_q4", "Why is a reflex so fast?", 1,
                "In a reflex the spinal cord passes the message straight to a motor neuron, without waiting for the brain to decide.",
                "It uses the eyes only", "The message goes through the spinal cord without waiting for the brain", "It uses no nerves at all", "The muscles decide for themselves")
        )
    )

    val algorithmsLesson = Lesson(
        id = "lesson_algorithms",
        title = "Algorithms and Flowcharts",
        subject = "Computer science",
        grade = 7,
        sections = listOf(
            section("s1", "What is an algorithm", introWords + listOf("algorithm", "algorithms", "instructions", "steps", "recipe", "program", "computer", "problem"),
                "An algorithm is a set of clear steps for solving a problem or doing a task.",
                "A recipe is a good everyday example. It lists the steps in the order you must follow them.",
                "Computers follow algorithms exactly, so every step must be clear and in the right order.",
                "A computer program is an algorithm written in a language that a computer can understand."),
            section("s2", "Sequence, choice, and repetition",
                listOf("sequence", "selection", "choice", "decision", "condition", "repetition", "repeat", "loop", "loops", "if"),
                "Most algorithms are built from three ideas.",
                "Sequence means doing the steps one after another, in order.",
                "Choice means checking a condition and taking one path or another. For example, if it is raining, take an umbrella. Otherwise, wear sunglasses.",
                "Repetition, also called a loop, means doing the same steps again until a condition is met. For example, keep stirring until the sugar has dissolved."),
            section("s3", "Flowcharts",
                listOf("flowchart", "flowcharts", "diagram", "symbol", "shape", "oval", "rectangle", "diamond", "arrow", "arrows", "chart"),
                "A flowchart is a diagram that shows an algorithm with shapes and arrows.",
                "An oval marks the start and the end. A rectangle shows an action or a step.",
                "A diamond shows a decision, and it has two ways out, usually yes and no.",
                "Arrows show which step comes next. A loop is drawn as an arrow that goes back to an earlier step."),
            section("s4", "Finding and fixing mistakes",
                listOf("bug", "bugs", "debug", "debugging", "error", "errors", "test", "testing", "wrong", "fix", "trace"),
                "A mistake in an algorithm or a program is called a bug. Finding and fixing bugs is called debugging.",
                "One way to find a bug is to trace the algorithm, which means following it step by step with a simple example.",
                "Test an algorithm with usual cases and with odd cases, such as an empty list or the number zero.",
                "Writing the steps clearly and checking each one makes bugs less likely."),
            section("s5", "Key takeaway", takeawayWords,
                "An algorithm is a clear set of steps in the right order.",
                "It is built from sequence, choice, and repetition, and a flowchart can show it.",
                "Testing and debugging help us find and fix mistakes.")
        )
    )

    val algorithmsQuiz = QuizSet(
        id = "quiz_algorithms",
        title = "Algorithms and flowcharts",
        category = Curriculum.categoryFor("Computer science", 7),
        subject = "Computer science",
        grade = 7,
        questions = listOf(
            q("alg_q1", "Which flowchart shape shows a decision?", 2,
                "A diamond shows a decision, and it has two ways out, usually yes and no.",
                "An oval", "A rectangle", "A diamond", "An arrow"),
            q("alg_q2", "What is it called when steps are repeated until a condition is met?", 0,
                "Repetition, also called a loop, repeats steps until a condition is met.",
                "A loop", "A sequence", "A bug", "A decision"),
            q("alg_q3", "What is debugging?", 3,
                "A mistake is called a bug, and finding and fixing bugs is called debugging.",
                "Writing a program for the first time", "Drawing a flowchart", "Turning off a computer", "Finding and fixing mistakes"),
            q("alg_q4", "Why must the steps of an algorithm be in the right order?", 1,
                "Computers follow algorithms exactly, so the order and the clarity of the steps matter.",
                "So that it looks neat", "Because a computer follows the steps exactly as written", "So that it uses more memory", "So that it runs without a screen")
        )
    )

    val hardwareSoftwareLesson = Lesson(
        id = "lesson_hardware_software",
        title = "Hardware and Software",
        subject = "Computer science",
        grade = 7,
        sections = listOf(
            section("s1", "Hardware and software", introWords + listOf("hardware", "software", "physical", "program", "programs", "parts"),
                "Hardware is the physical parts of a computer that you can touch, such as the screen, the keyboard, and the chips inside.",
                "Software is the set of instructions, or programs, that tells the hardware what to do. You cannot touch software.",
                "A computer needs both. Hardware without software does nothing, and software cannot run without hardware."),
            section("s2", "Input, processing, and output",
                listOf("input", "output", "process", "processing", "keyboard", "mouse", "microphone", "screen", "speaker", "printer", "device", "devices"),
                "A computer takes in data, works on it, and gives a result. These three stages are input, processing, and output.",
                "Input devices send data in. Examples are the keyboard, the mouse, the microphone, and the touchscreen.",
                "Output devices give results out. Examples are the screen, the speakers, and the printer.",
                "Some devices do both jobs. A touchscreen shows pictures and also receives your touch."),
            section("s3", "The processor, memory, and storage",
                listOf("cpu", "processor", "chip", "ram", "memory", "storage", "drive", "disk", "flash", "temporary", "permanent", "save"),
                "The processor, also called the central processing unit or CPU, carries out instructions. It is like the brain of the computer.",
                "Memory, often called RAM, holds the data and programs that are in use right now. It is fast, but it is emptied when the power goes off.",
                "Storage, such as a hard drive, a solid state drive, or a flash drive, keeps your files for a long time, even when the computer is switched off.",
                "When you save a file, it is copied from memory to storage."),
            section("s4", "System software and applications",
                listOf("operating", "system", "windows", "android", "linux", "ios", "application", "applications", "app", "apps", "utility", "browser"),
                "System software controls the computer itself. The most important kind is the operating system.",
                "An operating system, such as Windows, Android, Linux, or iOS, manages the hardware, runs other programs, and gives you a way to use the device.",
                "Application software, or apps, helps you do a task. A web browser, a game, and a word processor are applications.",
                "Without an operating system, the apps would have no way to talk to the hardware."),
            section("s5", "Key takeaway", takeawayWords,
                "Hardware is the physical parts, and software is the programs.",
                "A computer takes input, processes it, and gives output. The processor does the work, memory holds what is in use, and storage keeps files.",
                "The operating system runs the device, and apps help us do tasks.")
        )
    )

    val hardwareSoftwareQuiz = QuizSet(
        id = "quiz_hardware_software",
        title = "Hardware and software",
        category = Curriculum.categoryFor("Computer science", 7),
        subject = "Computer science",
        grade = 7,
        questions = listOf(
            q("hs_q1", "Which of these is software?", 3,
                "A web browser is a program, so it is software. The other three are physical parts.",
                "The keyboard", "The screen", "The processor", "A web browser"),
            q("hs_q2", "Which part of a computer carries out instructions?", 1,
                "The processor, or CPU, carries out instructions.",
                "The speaker", "The processor", "The printer", "The keyboard"),
            q("hs_q3", "What happens to the data in memory when the power goes off?", 0,
                "Memory holds data that is in use and is emptied when the power goes off. Storage keeps files for a long time.",
                "It is emptied", "It is saved forever", "It moves to the screen", "It is copied to the keyboard"),
            q("hs_q4", "Which of these is an output device?", 2,
                "A printer gives results out, so it is an output device.",
                "The mouse", "The microphone", "The printer", "The keyboard")
        )
    )

    val internetLesson = Lesson(
        id = "lesson_internet",
        title = "The Internet and the Web",
        subject = "Computer science",
        grade = 8,
        sections = listOf(
            section("s1", "A network of networks", introWords + listOf("internet", "network", "networks", "connected", "cables", "wireless", "wifi", "global", "worldwide"),
                "A network is a group of computers and devices that are connected so they can share data.",
                "The internet is a huge network of networks that links millions of devices around the world.",
                "The connections use cables under the ground and under the sea, radio links, and wireless signals such as Wi-Fi.",
                "The internet is the system that carries the data. It is not the same thing as the web."),
            section("s2", "Sending data in packets",
                listOf("packet", "packets", "address", "ip", "router", "routers", "route", "server", "servers", "client"),
                "Every device on the internet has an address, called an IP address, so that data can find it.",
                "Data is cut into small pieces called packets. Each packet carries the address of where it is going.",
                "Routers pass the packets along from network to network. The packets may take different paths, and they are put back together at the end.",
                "A server is a computer that stores websites or other services. Your device is the client that asks the server for them."),
            section("s3", "The web",
                listOf("web", "website", "websites", "webpage", "browser", "link", "links", "url", "https", "hyperlink", "search", "engine"),
                "The World Wide Web is a collection of web pages that are linked together and shared over the internet.",
                "It was invented by Tim Berners-Lee in the late nineteen eighties.",
                "You use a browser to visit web pages. Each page has a web address called a URL.",
                "Links, or hyperlinks, let you jump from one page to another. A search engine helps you find pages by keyword.",
                "Addresses that start with https use encryption, which keeps your data private on its way."),
            section("s4", "Other internet services",
                listOf("email", "message", "messaging", "video", "call", "streaming", "cloud", "game", "games", "services", "service", "protocol"),
                "The web is only one service that uses the internet. Email, video calls, online games, and streaming music use it too.",
                "Cloud storage keeps your files on servers far away, so you can reach them from any device.",
                "All of these services share the same network, but each uses its own rules, called protocols, to talk.",
                "A protocol is an agreed set of rules for sending and receiving data."),
            section("s5", "Key takeaway", takeawayWords,
                "The internet is a worldwide network of networks that carries data in packets.",
                "The web is a service on the internet made of linked pages that you view in a browser.",
                "Email, video calls, and streaming also use the internet.")
        )
    )

    val internetQuiz = QuizSet(
        id = "quiz_internet",
        title = "The internet and the web",
        category = Curriculum.categoryFor("Computer science", 8),
        subject = "Computer science",
        grade = 8,
        questions = listOf(
            q("net_q1", "What is the internet?", 1,
                "The internet is a huge network of networks that links devices around the world.",
                "A single very large computer", "A worldwide network of networks", "A web browser", "A search engine"),
            q("net_q2", "What are the small pieces that data is cut into called?", 3,
                "Data is cut into small pieces called packets, and each packet carries the address of where it is going.",
                "Links", "Servers", "Routers", "Packets"),
            q("net_q3", "What does a browser do?", 0,
                "A browser is the program you use to visit and view web pages.",
                "It lets you visit and view web pages", "It carries packets under the sea", "It stores every website", "It gives a device its address"),
            q("net_q4", "What is a server?", 2,
                "A server is a computer that stores websites or other services for other devices to ask for.",
                "A device that only plays games", "A program for drawing flowcharts", "A computer that stores websites and other services", "A cable under the sea")
        )
    )

    val onlineSafetyLesson = Lesson(
        id = "lesson_online_safety",
        title = "Staying Safe Online",
        subject = "Computer science",
        grade = 8,
        sections = listOf(
            section("s1", "Protecting personal information", introWords + listOf("privacy", "private", "personal", "information", "share", "sharing", "photo", "photos", "data", "profile", "settings"),
                "Personal information includes your full name, your home address, your phone number, your school, and your passwords.",
                "Think before you share it. Anything posted online can be copied, and it may be hard to remove.",
                "Use privacy settings so that only people you know can see your posts and photos.",
                "Do not give personal details to people you only know online."),
            section("s2", "Strong passwords",
                listOf("password", "passwords", "login", "account", "accounts", "secure", "strong", "manager", "two-step", "authentication", "verification", "code"),
                "A strong password is long, and it mixes letters, numbers, and symbols, or it is made of several unrelated words.",
                "Never use your name, your birthday, or a simple word such as password.",
                "Use a different password for every account, so that one stolen password cannot open them all.",
                "Two-step verification adds a second check, such as a code sent to your phone, and it protects your account even if the password is stolen.",
                "Keep passwords secret, even from friends."),
            section("s3", "Scams and phishing",
                listOf("phishing", "scam", "scams", "fake", "spam", "suspicious", "attachment", "virus", "malware", "download", "updates"),
                "Phishing is a trick in which a criminal pretends to be a bank, a shop, or a friend to steal your information.",
                "Warning signs are urgent threats, spelling mistakes, an unknown sender, and offers that seem too good to be true.",
                "Do not click suspicious links or open attachments you did not expect. They can install malware, which is harmful software.",
                "If a message worries you, do not reply. Show it to a trusted adult, or contact the real company in another way.",
                "Keep your devices updated and use security software, because updates close the holes that criminals use."),
            section("s4", "Being kind and getting help",
                listOf("bully", "bullying", "cyberbullying", "kind", "respect", "report", "block", "trusted", "adult", "upset", "stranger", "strangers"),
                "Be as respectful online as you would be face to face. Unkind words can hurt just as much on a screen.",
                "Cyberbullying is using technology to hurt, scare, or embarrass someone.",
                "If you see it or it happens to you, do not reply. Save the evidence, block the person, report it on the platform, and tell a trusted adult.",
                "Never meet someone you only know online without a trusted adult."),
            section("s5", "Key takeaway", takeawayWords,
                "Keep personal information private and use strong, different passwords.",
                "Be careful with unexpected messages and links, because they may be phishing.",
                "Treat others with respect, and tell a trusted adult if something online upsets you.")
        )
    )

    val onlineSafetyQuiz = QuizSet(
        id = "quiz_online_safety",
        title = "Staying safe online",
        category = Curriculum.categoryFor("Computer science", 8),
        subject = "Computer science",
        grade = 8,
        questions = listOf(
            q("os_q1", "Which of these makes the strongest password?", 2,
                "A long mix of unrelated words, letters, and numbers is hard to guess. Names, birthdays, and simple words are easy to guess.",
                "Your birthday", "The word password", "A long mix of unrelated words, letters, and numbers", "Your own name"),
            q("os_q2", "What is phishing?", 0,
                "Phishing is a trick in which a criminal pretends to be someone you trust to steal your information.",
                "A trick that pretends to be someone trusted to steal information", "A way to speed up your internet", "A kind of privacy setting", "A way to back up files"),
            q("os_q3", "What should you do with an unexpected message that has an urgent link?", 3,
                "Do not click suspicious links. Show the message to a trusted adult instead.",
                "Click it quickly", "Forward it to everyone", "Reply with your password", "Do not click it, and show it to a trusted adult"),
            q("os_q4", "What does two-step verification add?", 1,
                "Two-step verification adds a second check, such as a code sent to your phone.",
                "A faster connection", "A second check, such as a code sent to your phone", "A longer password", "A bigger screen")
        )
    )

    /** In display order: area and subject, then grade ([Curriculum.sortKey]). */
    val all: List<Lesson> = listOf(
        persuasiveLesson, statisticsLesson, probabilityLesson, nervousSystemLesson,
        algorithmsLesson, hardwareSoftwareLesson, internetLesson, onlineSafetyLesson
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }

    val allQuizzes: List<QuizSet> = listOf(
        persuasiveQuiz, statisticsQuiz, probabilityQuiz, nervousSystemQuiz,
        algorithmsQuiz, hardwareSoftwareQuiz, internetQuiz, onlineSafetyQuiz
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }
}
