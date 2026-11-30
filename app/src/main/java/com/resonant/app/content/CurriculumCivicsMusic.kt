package com.resonant.app.content

/**
 * Fifth wave of lessons grouped by subject and grade (see [Curriculum]): four more lessons each for Civics and
 * Music, grades 7 to 9, with a quiz for each. Same shape as [CurriculumMore]: five sections, the last one
 * "Key takeaway", short sentences, no symbols, numbers and dates written as words. With this wave every subject
 * has five lessons.
 *
 * These are original summaries of common topics, NOT text from an Albanian textbook. The topics and the grade
 * given to each are provisional. The Civics lesson on how Albania is governed states facts about the current
 * constitution (the number of deputies, terms of office), and the Music lessons name dates and composers: a
 * teacher must check them, and all of it against the current program for that grade, before anything is called
 * curriculum-aligned.
 *
 * Section keywords follow the rule in [LessonSection]: extra words a person might use when asking, never
 * question words (what, how, why, when, where, who, which).
 */
object CurriculumCivicsMusic {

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

    // ------------------------------------------------------------------ Civics, grade 7: rules and laws

    val rulesLawsLesson = Lesson(
        id = "lesson_rules_laws",
        title = "Rules and Laws",
        subject = "Civics",
        grade = 7,
        sections = listOf(
            section("s1", "Why we need rules", introWords + listOf("rules", "rule", "order", "fair", "fairness", "safe", "safety", "community", "society"),
                "Every group of people has rules, whether it is a family, a class, a sports team, or a whole country.",
                "Rules keep people safe, make things fair, and help us live and work together.",
                "Without rules, people would often disagree about who may do what, and the stronger would take advantage of the weaker."),
            section("s2", "Rules and laws",
                listOf("law", "laws", "legal", "illegal", "crime", "punishment", "consequences", "obey", "state", "country"),
                "A rule applies to a particular group, such as a school or a club. A law is a rule made by the state, and it applies to everyone in the country.",
                "Laws are written down, so that people can find out what they say.",
                "Breaking a law has consequences, such as a fine or another punishment decided by a court."),
            section("s3", "Making, enforcing, and judging laws",
                listOf("parliament", "police", "court", "courts", "judge", "judges", "trial", "innocent", "guilty", "enforce", "government"),
                "In a democracy, laws are made by the parliament, whose members are elected by the people.",
                "The government and the police make sure the laws are followed. Courts decide whether someone has broken a law, and a judge decides the punishment.",
                "Everyone accused of a crime has the right to a fair trial. A person is treated as innocent until a court proves that they are guilty."),
            section("s4", "What makes a good law",
                listOf("good", "equal", "everyone", "clear", "change", "reform", "rights", "duty", "duties", "responsibility"),
                "A good law is clear, so people can understand it. It is fair, and it applies to everyone in the same way, including those in power.",
                "Laws should protect people's rights. They can also be changed, through the proper democratic process, when society changes.",
                "Good citizens obey the law, and they use their voice to improve it when they think it is unfair."),
            section("s5", "Key takeaway", takeawayWords,
                "Rules and laws keep people safe and treat them fairly.",
                "Parliament makes laws, the government and police enforce them, and courts judge those accused of breaking them.",
                "Everyone is equal before the law, and a person is innocent until proven guilty.")
        )
    )

    val rulesLawsQuiz = QuizSet(
        id = "quiz_rules_laws",
        title = "Rules and laws",
        category = Curriculum.categoryFor("Civics", 7),
        subject = "Civics",
        grade = 7,
        questions = listOf(
            q("ru_q1", "Why do communities need rules?", 1,
                "Rules keep people safe and make sure they are treated fairly.",
                "To make life harder", "To keep people safe and treat them fairly", "To stop people from talking", "To give everyone the same job"),
            q("ru_q2", "Which body in a democracy usually makes the laws?", 3,
                "The parliament, whose members are elected by the people, makes the laws.",
                "The police", "A court", "A school", "The parliament"),
            q("ru_q3", "What does it mean to be innocent until proven guilty?", 0,
                "A person is treated as innocent until a court shows that they have broken the law.",
                "Treated as innocent until a court proves guilt", "Guilty as soon as accused", "Required to prove innocence", "Never punished at all"),
            q("ru_q4", "Who decides in a court whether someone has broken the law?", 2,
                "Courts decide whether someone has broken a law, and a judge decides the punishment.",
                "The police", "The newspaper", "A judge", "The neighbors")
        )
    )

    // ------------------------------------------------------------------ Civics, grade 8: how Albania is governed

    val albaniaGovernmentLesson = Lesson(
        id = "lesson_albania_government",
        title = "How Albania Is Governed",
        subject = "Civics",
        grade = 8,
        sections = listOf(
            section("s1", "A parliamentary republic", introWords + listOf("albania", "republic", "constitution", "state", "citizens", "vote", "voting", "referendum"),
                "Albania is a parliamentary republic. This means that the people elect a parliament, and the parliament plays the central role in government.",
                "The highest law is the Constitution. It was approved by the people in a referendum in nineteen ninety-eight.",
                "Citizens who are eighteen years old or older have the right to vote."),
            section("s2", "Three branches of power",
                listOf("branches", "legislative", "executive", "judicial", "separation", "powers", "balance", "courts", "abuse"),
                "State power is divided into three branches. The legislative branch makes the laws. The executive branch carries them out. The judicial branch, the courts, applies the laws and settles disputes.",
                "Dividing power in this way is called the separation of powers. It stops any one person or group from having too much power, and it allows each branch to check the others.",
                "To work well, the courts must be independent, which means that no politician may tell a judge how to decide a case."),
            section("s3", "The Parliament",
                listOf("parliament", "kuvendi", "assembly", "deputies", "members", "deputy", "elections", "budget", "laws"),
                "The Parliament of Albania is called the Kuvendi, or the Assembly. It has one chamber, with one hundred and forty members, who are called deputies.",
                "Deputies are elected by the citizens for a term of four years.",
                "The Parliament passes laws, approves the state budget, and oversees the work of the government."),
            section("s4", "The President, the government, and local government",
                listOf("president", "prime", "minister", "ministers", "government", "council", "mayor", "mayors", "municipality", "municipalities", "local"),
                "The President is the head of state. The President is elected by the Parliament for a term of five years, and represents the unity of the nation.",
                "The Prime Minister leads the government, which is also called the Council of Ministers. The Prime Minister is usually the leader of the party or the group of parties that won the elections.",
                "Each minister runs a part of the government, such as education, health, or finance.",
                "Local government is run by municipalities. Each has a mayor and a council, who are elected by local voters."),
            section("s5", "Key takeaway", takeawayWords,
                "Albania is a parliamentary republic with a Constitution approved in nineteen ninety-eight.",
                "Power is divided between the Parliament, the government, and the courts.",
                "Citizens take part by voting for deputies and for local leaders.")
        )
    )

    val albaniaGovernmentQuiz = QuizSet(
        id = "quiz_albania_government",
        title = "How Albania is governed",
        category = Curriculum.categoryFor("Civics", 8),
        subject = "Civics",
        grade = 8,
        questions = listOf(
            q("ag2_q1", "How many members does the Albanian Parliament have?", 2,
                "The Parliament has one hundred and forty members, called deputies.",
                "Sixty", "One hundred", "One hundred and forty", "Two hundred"),
            q("ag2_q2", "Which branch of government makes the laws?", 0,
                "The legislative branch, which is the Parliament, makes the laws.",
                "The legislative branch", "The executive branch", "The judicial branch", "The army"),
            q("ag2_q3", "Who elects the President of Albania?", 3,
                "The President is elected by the Parliament for a term of five years.",
                "The Prime Minister", "The army", "The mayors", "The Parliament"),
            q("ag2_q4", "What is the highest law in Albania?", 1,
                "The Constitution is the highest law, and all other laws must follow it.",
                "A school rule", "The Constitution", "A mayor's decision", "A newspaper")
        )
    )

    // ------------------------------------------------------------------ Civics, grade 9: democracy and elections

    val democracyLesson = Lesson(
        id = "lesson_democracy_elections",
        title = "Democracy and Elections",
        subject = "Civics",
        grade = 9,
        sections = listOf(
            section("s1", "What is democracy?", introWords + listOf("democracy", "democratic", "people", "representative", "direct", "rights", "freedom", "rule", "law"),
                "Democracy means rule by the people. In a representative democracy, citizens elect representatives to make decisions for them.",
                "A democracy needs more than elections. It needs the rule of law, which means that everyone, including leaders, must obey the law.",
                "It must also protect human rights, such as freedom of speech and the right to a fair trial."),
            section("s2", "Free and fair elections",
                listOf("election", "elections", "vote", "voting", "ballot", "secret", "suffrage", "observers", "candidates", "polling", "turnout"),
                "In a free and fair election, every adult citizen has the right to vote, and every vote counts equally.",
                "The ballot is secret, which means that nobody can see how you voted, so nobody can pressure you.",
                "Elections are held regularly. The counting is open to observers, and the results are made public, so that people can trust them."),
            section("s3", "Parties, majority, and opposition",
                listOf("party", "parties", "majority", "minority", "opposition", "coalition", "government", "majorities", "compromise"),
                "In most democracies, political parties compete for votes, and each offers a different plan for the country.",
                "The party or parties with the most support form the government. If no party wins a majority of seats, parties may join together in a coalition.",
                "The parties that lose form the opposition. They question the government, criticize its decisions, and offer other ideas. In a democracy, the majority rules, but the rights of the minority must also be protected."),
            section("s4", "A free press and active citizens",
                listOf("press", "media", "news", "journalists", "journalism", "speech", "protest", "civil", "society", "misinformation", "sources", "informed"),
                "A free press informs citizens and holds the powerful to account. Journalists must be able to report without fear.",
                "Citizens can also take part between elections, by joining organizations, writing to representatives, volunteering, and taking part in peaceful protests.",
                "To take part well, citizens must be informed. This means checking where news comes from, and comparing several sources before believing or sharing a claim."),
            section("s5", "Key takeaway", takeawayWords,
                "Democracy is rule by the people, with the rule of law and respect for human rights.",
                "Free elections use a secret ballot, equal votes, and open counting.",
                "The majority governs, the opposition checks the government, and a free press and active citizens keep democracy healthy.")
        )
    )

    val democracyQuiz = QuizSet(
        id = "quiz_democracy_elections",
        title = "Democracy and elections",
        category = Curriculum.categoryFor("Civics", 9),
        subject = "Civics",
        grade = 9,
        questions = listOf(
            q("de_q1", "What does a secret ballot mean?", 0,
                "A secret ballot means nobody can see how you voted, so nobody can pressure you.",
                "Nobody can see how you voted", "Results are kept secret", "Only some people may vote", "You must tell a friend"),
            q("de_q2", "What is the role of the opposition in a democracy?", 2,
                "The opposition questions the government and offers other ideas.",
                "To stop all laws", "To rule alone", "To question the government and offer other ideas", "To count the votes"),
            q("de_q3", "What is a coalition government?", 1,
                "A coalition is a government formed by two or more parties that join together.",
                "A government run by one person", "A government of two or more parties together", "A government chosen by the army", "A government with no parliament"),
            q("de_q4", "Why is a free press important in a democracy?", 3,
                "A free press informs citizens and holds leaders to account.",
                "It chooses the winners", "It tells people how to vote", "It keeps the news secret", "It informs citizens and holds leaders to account")
        )
    )

    // ------------------------------------------------------------------ Civics, grade 9: human rights and the UN

    val humanRightsLesson = Lesson(
        id = "lesson_human_rights_un",
        title = "Human Rights and the United Nations",
        subject = "Civics",
        grade = 9,
        sections = listOf(
            section("s1", "What are human rights?", introWords + listOf("human", "rights", "universal", "equal", "dignity", "freedom", "slavery", "torture", "speech"),
                "Human rights are the rights that every person has simply because they are human.",
                "They are universal, which means they belong to everyone in the world. They are equal, and they cannot be taken away.",
                "Examples include the right to life, the right to education, the right to a fair trial, and freedom of speech. No one may be held as a slave or tortured."),
            section("s2", "The United Nations",
                listOf("united", "nations", "peace", "assembly", "security", "council", "york", "war", "founded", "member"),
                "The United Nations was founded in nineteen forty-five, after the Second World War. Its main aims are to keep peace, protect human rights, and help countries to develop.",
                "Almost every country in the world is a member. The General Assembly, where all members meet, and the Security Council deal with world affairs.",
                "The headquarters of the United Nations is in New York."),
            section("s3", "The Universal Declaration of Human Rights",
                listOf("declaration", "universal", "udhr", "adopted", "article", "articles", "december", "day", "nineteen", "forty-eight"),
                "On the tenth of December nineteen forty-eight, the United Nations General Assembly adopted the Universal Declaration of Human Rights.",
                "It has thirty articles. It was the first time that the world's governments agreed on a list of rights for all people.",
                "Human Rights Day is marked every year on the tenth of December. The Declaration is not itself a treaty, but it inspired many later treaties and national constitutions."),
            section("s4", "The rights of the child",
                listOf("child", "children", "convention", "childhood", "education", "protection", "health", "views", "young", "minors"),
                "In nineteen eighty-nine, the United Nations adopted the Convention on the Rights of the Child. It is one of the most widely accepted human rights treaties in the world.",
                "It says that every child has the right to education, to health care, to protection from harm, and to be heard on matters that affect them.",
                "Rights come with respect. Using your own rights must never mean ignoring the rights of other people."),
            section("s5", "Key takeaway", takeawayWords,
                "Human rights belong to every person, and they are universal and equal.",
                "The United Nations was founded in nineteen forty-five, and it adopted the Universal Declaration of Human Rights in nineteen forty-eight.",
                "The Convention on the Rights of the Child, from nineteen eighty-nine, protects the rights of children.")
        )
    )

    val humanRightsQuiz = QuizSet(
        id = "quiz_human_rights_un",
        title = "Human rights and the United Nations",
        category = Curriculum.categoryFor("Civics", 9),
        subject = "Civics",
        grade = 9,
        questions = listOf(
            q("hr_q1", "In which year was the Universal Declaration of Human Rights adopted?", 3,
                "The General Assembly adopted it on the tenth of December nineteen forty-eight.",
                "Nineteen forty-five", "Nineteen eighty-nine", "Two thousand", "Nineteen forty-eight"),
            q("hr_q2", "On which date is Human Rights Day marked each year?", 1,
                "Human Rights Day is marked on the tenth of December, the day the Declaration was adopted.",
                "First of January", "Tenth of December", "Fourth of July", "Twenty-fifth of March"),
            q("hr_q3", "After which war was the United Nations founded?", 2,
                "The United Nations was founded in nineteen forty-five, after the Second World War.",
                "The Crimean War", "The First World War", "The Second World War", "The Cold War"),
            q("hr_q4", "What is the Convention on the Rights of the Child about?", 0,
                "It says that every child has rights, such as education, health care, and protection.",
                "The rights of every child, such as education and protection", "Rules for school uniforms", "Taxes paid by families", "Rules for adult workers")
        )
    )

    // ------------------------------------------------------------------ Music, grade 7: notes and the staff

    val notesStaffLesson = Lesson(
        id = "lesson_notes_staff",
        title = "Notes and the Staff",
        subject = "Music",
        grade = 7,
        sections = listOf(
            section("s1", "The staff and the clef", introWords + listOf("staff", "stave", "lines", "spaces", "clef", "treble", "notation", "pitch", "written", "sheet"),
                "Music is written on a staff, which is a set of five lines with four spaces between them.",
                "A note is placed on a line or in a space. The higher a note is on the staff, the higher its pitch sounds.",
                "At the beginning of the staff is a clef. The treble clef is used for higher notes, such as those of a violin, a flute, or the right hand on a piano."),
            section("s2", "Note names",
                listOf("note", "notes", "names", "letters", "scale", "octave", "middle", "alphabet"),
                "Notes are named with the first seven letters of the alphabet: A, B, C, D, E, F, and G.",
                "After G, the names start again at A, but at a higher pitch. The distance from one note to the next note with the same name is called an octave.",
                "Middle C is the note near the middle of the piano keyboard."),
            section("s3", "Note values",
                listOf("value", "values", "beat", "beats", "whole", "half", "quarter", "eighth", "rest", "rests", "silence", "duration", "length"),
                "The shape of a note shows how long it lasts. A whole note lasts four beats. A half note lasts two beats. A quarter note lasts one beat, and an eighth note lasts half a beat.",
                "A rest is a sign for silence. There is a rest to match each note value, so a quarter rest is one beat of silence.",
                "Rests are as important as notes, because silence is part of the rhythm."),
            section("s4", "Bars and time signatures",
                listOf("bar", "bars", "measure", "measures", "time", "signature", "meter", "metre", "beats", "waltz", "march"),
                "Music is divided into short sections called bars, or measures, by vertical bar lines. Every bar has the same number of beats.",
                "At the start of a piece is the time signature, written as two numbers. The top number tells you how many beats are in each bar. The bottom number tells you which kind of note gets one beat.",
                "In four four time, there are four quarter-note beats in each bar. A waltz is in three four time, with three beats in each bar."),
            section("s5", "Key takeaway", takeawayWords,
                "Music is written on a staff of five lines, and higher notes sound higher.",
                "Notes are named from A to G, and their shapes show how long they last.",
                "Bars group the beats, and the time signature tells you how many beats are in each bar.")
        )
    )

    val notesStaffQuiz = QuizSet(
        id = "quiz_notes_staff",
        title = "Notes and the staff",
        category = Curriculum.categoryFor("Music", 7),
        subject = "Music",
        grade = 7,
        questions = listOf(
            q("ns_q1", "How many lines does a music staff have?", 1,
                "A staff has five lines, with four spaces between them.",
                "Four", "Five", "Six", "Seven"),
            q("ns_q2", "How many beats does a half note last?", 0,
                "A half note lasts two beats. A whole note lasts four.",
                "Two", "One", "Four", "Half a beat"),
            q("ns_q3", "What does a rest in music mean?", 2,
                "A rest is a sign for a moment of silence.",
                "Play louder", "Play faster", "A moment of silence", "Repeat the bar"),
            q("ns_q4", "In four four time, how many beats are in each bar?", 3,
                "The top number of the time signature tells you the number of beats in each bar, so four four has four beats.",
                "Two", "Three", "Eight", "Four")
        )
    )

    // ------------------------------------------------------------------ Music, grade 7: the orchestra

    val orchestraLesson = Lesson(
        id = "lesson_orchestra",
        title = "Instruments of the Orchestra",
        subject = "Music",
        grade = 7,
        sections = listOf(
            section("s1", "The orchestra", introWords + listOf("orchestra", "symphony", "conductor", "musicians", "families", "sections", "instruments", "concert"),
                "An orchestra is a large group of musicians who play together. A full symphony orchestra often has between seventy and one hundred players.",
                "The instruments are grouped into four families: strings, woodwinds, brass, and percussion.",
                "A conductor stands in front of the players and leads them."),
            section("s2", "The strings",
                listOf("strings", "violin", "viola", "cello", "bass", "harp", "bow", "bowed", "plucked", "pluck"),
                "The string family includes the violin, the viola, the cello, and the double bass. The harp is often counted with them too.",
                "Their sound is made by strings that vibrate. Players draw a bow across the strings, or pluck them with their fingers.",
                "The strings are the largest section of the orchestra. The smaller the instrument, the higher it sounds, so the violin is high and the double bass is low."),
            section("s3", "Woodwinds and brass",
                listOf("woodwind", "woodwinds", "flute", "oboe", "clarinet", "bassoon", "brass", "trumpet", "trombone", "horn", "tuba", "reed", "blow"),
                "The woodwinds include the flute, the oboe, the clarinet, and the bassoon. The player blows across a hole or through a thin piece of wood called a reed. Many flutes are made of metal today, but they are still counted as woodwinds.",
                "The brass family includes the trumpet, the French horn, the trombone, and the tuba. The player makes the sound by buzzing the lips into a metal mouthpiece.",
                "Brass instruments are usually the loudest in the orchestra."),
            section("s4", "Percussion and the conductor",
                listOf("percussion", "drum", "drums", "timpani", "cymbals", "xylophone", "triangle", "conductor", "baton", "tempo", "beat"),
                "Percussion instruments are struck, shaken, or scraped. The timpani, the snare drum, the cymbals, the triangle, and the xylophone are all percussion.",
                "The conductor does not make a sound, but is essential. The conductor keeps everyone in time, shows how loudly or softly to play, and signals when each section should come in.",
                "Many conductors use a thin stick called a baton, and some use only their hands."),
            section("s5", "Key takeaway", takeawayWords,
                "An orchestra has four families: strings, woodwinds, brass, and percussion.",
                "Strings are bowed or plucked, woodwinds are blown, brass players buzz their lips, and percussion is struck.",
                "The conductor leads the orchestra and keeps the beat.")
        )
    )

    val orchestraQuiz = QuizSet(
        id = "quiz_orchestra",
        title = "Instruments of the orchestra",
        category = Curriculum.categoryFor("Music", 7),
        subject = "Music",
        grade = 7,
        questions = listOf(
            q("oc_q1", "Which family of instruments does the violin belong to?", 2,
                "The violin is a string instrument, played with a bow.",
                "Brass", "Percussion", "Strings", "Woodwinds"),
            q("oc_q2", "Which family does the trumpet belong to?", 3,
                "The trumpet is a brass instrument. The player buzzes the lips into a metal mouthpiece.",
                "Strings", "Woodwinds", "Percussion", "Brass"),
            q("oc_q3", "What does the conductor of an orchestra do?", 0,
                "The conductor leads the musicians, keeps the beat, and signals the entries.",
                "Leads the musicians and keeps the beat", "Plays every instrument", "Tunes the instruments only", "Sells the tickets"),
            q("oc_q4", "Which of these is a percussion instrument?", 1,
                "The timpani are large drums, struck with sticks, so they are percussion.",
                "The flute", "The timpani", "The cello", "The oboe")
        )
    )

    // ------------------------------------------------------------------ Music, grade 8: Albanian folk music

    val folkMusicLesson = Lesson(
        id = "lesson_folk_music_albania",
        title = "Folk Music of Albania",
        subject = "Music",
        grade = 8,
        sections = listOf(
            section("s1", "What is folk music?", introWords + listOf("folk", "traditional", "tradition", "heritage", "culture", "songs", "village", "wedding", "festival"),
                "Folk music is traditional music that belongs to a community. It is usually passed on by ear, from one generation to the next, rather than written down.",
                "People sing and play it at weddings, at festivals, at work, and on family occasions.",
                "Albania has a rich folk tradition, with different styles in the north, the center, and the south."),
            section("s2", "The north: lahuta and ciftelia",
                listOf("north", "northern", "highlands", "lahuta", "lahute", "ciftelia", "cifteli", "epic", "heroes", "kreshnik", "kreshniket", "frontier", "warriors", "bow"),
                "In the northern highlands, singers tell long epic songs about heroes. A well-known cycle is the Frontier Warriors, called the Kreshnikët.",
                "The singer accompanies the song on the lahuta, an instrument with one string, which is played with a bow.",
                "Another northern instrument is the çiftelia. It has two strings, which are plucked, and it is often played for dancing and songs."),
            section("s3", "The south: iso-polyphony",
                listOf("south", "southern", "iso", "polyphony", "polyphonic", "drone", "unesco", "voices", "labëria", "laberia", "toskeria", "choir", "group"),
                "In southern Albania, a special kind of singing is found, called iso-polyphony. Several singers perform together, each with a different part.",
                "One group sings the iso, a long drone note that continues beneath the melody. Other singers sing the melody and weave around it.",
                "UNESCO has recognized Albanian folk iso-polyphony as part of the intangible cultural heritage of humanity."),
            section("s4", "Instruments and dance",
                listOf("instruments", "clarinet", "violin", "accordion", "defi", "tambourine", "tupan", "drum", "zurna", "dance", "dances", "valle", "gjirokaster", "folklore"),
                "Other instruments used in Albanian folk music include the clarinet, the violin, the accordion, the defi, which is a frame drum, and the tupan, a large double-headed drum. The zurna is a loud, piercing wind instrument.",
                "Folk dances are often performed in a circle or a line, with dancers holding hands.",
                "Folk traditions are celebrated at festivals, such as the National Folklore Festival in Gjirokastër, which is held every five years."),
            section("s5", "Key takeaway", takeawayWords,
                "Folk music is traditional music passed on by ear within a community.",
                "In the north, singers tell epic songs with the lahuta, and the çiftelia is a two-stringed instrument.",
                "In the south, iso-polyphony combines a drone with several voices, and UNESCO recognizes it as world heritage.")
        )
    )

    val folkMusicQuiz = QuizSet(
        id = "quiz_folk_music_albania",
        title = "Folk music of Albania",
        category = Curriculum.categoryFor("Music", 8),
        subject = "Music",
        grade = 8,
        questions = listOf(
            q("fm_q1", "What is the iso in Albanian iso-polyphony?", 0,
                "The iso is a long drone note, sung by a group beneath the melody.",
                "The held drone beneath the melody", "The solo singer", "A kind of drum", "A dance step"),
            q("fm_q2", "What is the lahuta?", 1,
                "The lahuta is a one-stringed instrument, played with a bow to accompany epic songs.",
                "A drum", "A one-stringed instrument played with a bow", "A kind of flute", "A two-stringed plucked instrument"),
            q("fm_q3", "Which part of Albania is especially known for iso-polyphony?", 3,
                "Iso-polyphony is found especially in southern Albania.",
                "The northern highlands", "Only the capital", "The central plains", "Southern Albania"),
            q("fm_q4", "How is folk music usually passed on?", 2,
                "Folk music is usually learned by ear, from person to person, over generations.",
                "Only by recordings", "Only in exams", "By ear, from person to person", "Only by computer")
        )
    )

    // ------------------------------------------------------------------ Music, grade 9: periods and composers

    val musicPeriodsLesson = Lesson(
        id = "lesson_music_periods",
        title = "Musical Periods and Great Composers",
        subject = "Music",
        grade = 9,
        sections = listOf(
            section("s1", "Musical periods", introWords + listOf("period", "periods", "history", "classical", "composer", "composers", "style", "western", "era"),
                "Historians divide the history of Western classical music into periods, each with its own style.",
                "The main periods are the Baroque, the Classical, and the Romantic. After them comes the twentieth century, with many new styles.",
                "The dates are approximate, because styles changed slowly and overlapped."),
            section("s2", "The Baroque period",
                listOf("baroque", "bach", "vivaldi", "handel", "seasons", "ornate", "organ", "harpsichord", "counterpoint", "sixteen", "hundred"),
                "The Baroque period lasted from about sixteen hundred to seventeen fifty. The music is rich and ornate, with several melodies woven together.",
                "Johann Sebastian Bach, a German composer who lived from sixteen eighty-five to seventeen fifty, is the most famous Baroque composer.",
                "Antonio Vivaldi, from Italy, wrote The Four Seasons, a set of four violin concertos about the seasons of the year. George Frideric Handel wrote the oratorio Messiah."),
            section("s3", "The Classical period",
                listOf("classical", "mozart", "haydn", "beethoven", "symphony", "sonata", "vienna", "deaf", "balanced", "ode", "joy"),
                "The Classical period lasted from about seventeen fifty to eighteen twenty. The music is clear, balanced, and elegant. The symphony and the sonata took their standard forms.",
                "Joseph Haydn and Wolfgang Amadeus Mozart were the great Classical composers. Mozart was born in Salzburg in seventeen fifty-six and died in Vienna in seventeen ninety-one, at the age of thirty-five.",
                "Ludwig van Beethoven, born in Bonn in seventeen seventy, bridged the Classical and Romantic periods. He began to lose his hearing, yet he went on to compose masterpieces, including his Ninth Symphony, which includes the Ode to Joy."),
            section("s4", "The Romantic period and beyond",
                listOf("romantic", "chopin", "tchaikovsky", "brahms", "emotion", "piano", "ballet", "twentieth", "century", "jazz", "film", "electronic"),
                "The Romantic period lasted from about eighteen twenty to nineteen hundred. The music is full of strong emotion, stories, and nature.",
                "Frédéric Chopin, from Poland, wrote beautiful music for the piano. Pyotr Tchaikovsky, from Russia, wrote ballets such as Swan Lake.",
                "In the twentieth century, music split into many styles, including jazz, which grew in the United States, film music, and electronic music."),
            section("s5", "Key takeaway", takeawayWords,
                "Western classical music is divided into the Baroque, Classical, and Romantic periods.",
                "Bach and Vivaldi belong to the Baroque, Mozart and Haydn to the Classical, and Chopin and Tchaikovsky to the Romantic.",
                "Beethoven bridged the Classical and Romantic periods, and he kept composing after he lost his hearing.")
        )
    )

    val musicPeriodsQuiz = QuizSet(
        id = "quiz_music_periods",
        title = "Musical periods and great composers",
        category = Curriculum.categoryFor("Music", 9),
        subject = "Music",
        grade = 9,
        questions = listOf(
            q("mp2_q1", "To which musical period did Johann Sebastian Bach belong?", 3,
                "Bach lived from sixteen eighty-five to seventeen fifty, and he is the most famous Baroque composer.",
                "Romantic", "Classical", "Modern", "Baroque"),
            q("mp2_q2", "Who composed The Four Seasons?", 2,
                "Antonio Vivaldi wrote The Four Seasons, four violin concertos about the seasons of the year.",
                "Mozart", "Chopin", "Vivaldi", "Brahms"),
            q("mp2_q3", "Which composer kept writing music after he began to lose his hearing?", 1,
                "Beethoven began to lose his hearing, yet he went on to compose masterpieces such as his Ninth Symphony.",
                "Haydn", "Beethoven", "Handel", "Tchaikovsky"),
            q("mp2_q4", "Which period is known for strong emotion, stories, and nature in music?", 0,
                "The Romantic period, from about eighteen twenty to nineteen hundred, is known for strong emotion.",
                "Romantic", "Baroque", "Classical", "Medieval")
        )
    )

    // ------------------------------------------------------------------ the lists

    /** In display order: area and subject, then grade ([Curriculum.sortKey]). */
    val all: List<Lesson> = listOf(
        rulesLawsLesson, albaniaGovernmentLesson, democracyLesson, humanRightsLesson,
        notesStaffLesson, orchestraLesson, folkMusicLesson, musicPeriodsLesson
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }

    val allQuizzes: List<QuizSet> = listOf(
        rulesLawsQuiz, albaniaGovernmentQuiz, democracyQuiz, humanRightsQuiz,
        notesStaffQuiz, orchestraQuiz, folkMusicQuiz, musicPeriodsQuiz
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }
}
