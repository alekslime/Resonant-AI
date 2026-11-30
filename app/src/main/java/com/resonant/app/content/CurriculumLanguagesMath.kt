package com.resonant.app.content

/**
 * Third wave of lessons grouped by subject and grade (see [Curriculum]): four more lessons each for English
 * (reading and writing skills) and Math, grades 7 to 9, with a quiz for each. Same shape as [CurriculumMore]:
 * five sections, the last one "Key takeaway", short sentences, no symbols, numbers written as words. Maths is
 * written out in words ("negative three times four") because nothing in the app turns symbols into speech yet.
 *
 * These are original summaries of common topics, NOT text from an Albanian textbook. The topics and the grade
 * given to each are provisional: a teacher must check them against the current program for that grade before
 * anything is called curriculum-aligned.
 *
 * Section keywords follow the rule in [LessonSection]: extra words a person might use when asking, never
 * question words (what, how, why, when, where, who, which).
 */
object CurriculumLanguagesMath {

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

    // ------------------------------------------------------------------ English, grade 7: main idea

    val mainIdeaLesson = Lesson(
        id = "lesson_main_idea",
        title = "Finding the Main Idea",
        subject = "English",
        grade = 7,
        sections = listOf(
            section("s1", "Main idea and details", introWords + listOf("idea", "topic", "details", "text", "reading", "paragraph", "about"),
                "The main idea of a text is the most important point. It tells you what the text is mostly about.",
                "The details are the smaller pieces of information that support the main idea.",
                "Think of a table. The main idea is the table top, and the details are the legs that hold it up."),
            section("s2", "Finding the main idea",
                listOf("find", "finding", "title", "heading", "headings", "topic", "sentence", "first", "last", "clue", "clues"),
                "Start by reading the title and any headings. They often point to the main idea.",
                "Then look at the first and the last sentence of a paragraph. The first sentence is often the topic sentence, which states the main idea.",
                "Finally, ask yourself one question: what is the whole paragraph about? Your answer should fit every sentence in it."),
            section("s3", "Supporting details",
                listOf("support", "supporting", "detail", "fact", "facts", "example", "examples", "reason", "reasons", "evidence"),
                "Supporting details can be facts, examples, or reasons.",
                "A good test is to ask whether a detail helps to explain the main idea. If it does, it is a supporting detail.",
                "Some sentences are only extra information. They are interesting, but they do not support the main idea."),
            section("s4", "Summarizing",
                listOf("summary", "summarize", "summarise", "retell", "short", "own", "words", "paraphrase"),
                "A summary is a short retelling of a text. It gives the main idea and only the most important details.",
                "Write a summary in your own words. Do not copy whole sentences from the text.",
                "A good summary leaves out small details and keeps the meaning of the original."),
            section("s5", "Key takeaway", takeawayWords,
                "The main idea is what a text is mostly about, and the details support it.",
                "Look at titles, headings, and topic sentences to find the main idea.",
                "A summary retells the main idea and key details in your own words.")
        )
    )

    val mainIdeaQuiz = QuizSet(
        id = "quiz_main_idea",
        title = "Finding the main idea",
        category = Curriculum.categoryFor("English", 7),
        subject = "English",
        grade = 7,
        questions = listOf(
            q("mn_q1", "What is the main idea of a text?", 1,
                "The main idea is the most important point. It tells you what the text is mostly about.",
                "The longest sentence", "What the text is mostly about", "The first word of the text", "The name of the writer"),
            q("mn_q2", "Which sentence of a paragraph often states the main idea?", 3,
                "The topic sentence states the main idea, and it often comes first in the paragraph.",
                "A sentence about the writer", "A sentence of three words", "A sentence with a number", "The topic sentence"),
            q("mn_q3", "What do supporting details do?", 0,
                "Supporting details are facts, examples, or reasons that explain the main idea.",
                "Explain the main idea", "Replace the main idea", "Hide the main idea", "Change the topic"),
            q("mn_q4", "What makes a good summary?", 2,
                "A good summary is short, gives the main idea and key details, and is written in your own words.",
                "A copy of the whole text", "A list of every detail", "A short retelling in your own words", "A guess about the ending")
        )
    )

    // ------------------------------------------------------------------ English, grade 7: punctuation

    val punctuationLesson = Lesson(
        id = "lesson_punctuation",
        title = "Punctuation That Helps Readers",
        subject = "English",
        grade = 7,
        sections = listOf(
            section("s1", "Ending a sentence", introWords + listOf("punctuation", "full", "stop", "period", "question", "exclamation", "mark", "marks", "end"),
                "Punctuation marks tell the reader where to pause, stop, or change tone.",
                "A full stop ends a statement. Americans call it a period.",
                "A question mark ends a question, and an exclamation mark ends a sentence that shows strong feeling or surprise."),
            section("s2", "Commas",
                listOf("comma", "commas", "list", "lists", "pause", "separate", "introductory", "conjunction"),
                "A comma separates the items in a list. For example: I bought apples, pears, and grapes.",
                "A comma also follows an opening phrase. For example: After school, we played football.",
                "Use a comma before words like and or but when they join two complete sentences. For example: I wanted to go out, but it was raining."),
            section("s3", "Apostrophes",
                listOf("apostrophe", "apostrophes", "contraction", "contractions", "possession", "owns", "belongs", "its", "dont", "cant"),
                "An apostrophe shows that letters are missing. Do not becomes don't, and it is becomes it's.",
                "An apostrophe also shows who something belongs to. The girl's book is the book that belongs to the girl.",
                "Be careful with its. When it means belonging to it, there is no apostrophe, as in: the dog wagged its tail."),
            section("s4", "Capital letters and quotation marks",
                listOf("capital", "capitals", "letters", "quotation", "quotes", "speech", "dialogue", "names", "months", "days"),
                "Use a capital letter at the start of a sentence, for the word I, and for the names of people, places, days, and months.",
                "Quotation marks go around the exact words that someone says. For example: Elira said, I am ready.",
                "A new speaker usually gets a new line, so the reader can follow who is talking."),
            section("s5", "Key takeaway", takeawayWords,
                "Full stops, question marks, and exclamation marks end sentences.",
                "Commas separate list items and join sentences. Apostrophes show missing letters or belonging.",
                "Capital letters begin sentences and names, and quotation marks surround spoken words.")
        )
    )

    val punctuationQuiz = QuizSet(
        id = "quiz_punctuation",
        title = "Punctuation that helps readers",
        category = Curriculum.categoryFor("English", 7),
        subject = "English",
        grade = 7,
        questions = listOf(
            q("pu_q1", "What does it's, with an apostrophe, mean?", 2,
                "It's is short for it is, or it has. Its without an apostrophe shows belonging.",
                "Belonging to it", "It was", "It is", "It will"),
            q("pu_q2", "Which sentence uses commas correctly in a list?", 0,
                "Commas separate the items in a list, with one after each item except the last.",
                "I bought apples, pears, and grapes.", "I bought, apples pears and, grapes.", "I, bought apples pears, and grapes.", "I bought apples, pears and, grapes."),
            q("pu_q3", "Which sentence has the correct capital letters?", 3,
                "A sentence begins with a capital letter, and the names of people and places also start with one.",
                "my friend elira lives in tirana.", "My friend elira lives in Tirana.", "my Friend Elira lives in tirana.", "My friend Elira lives in Tirana."),
            q("pu_q4", "What are quotation marks used for?", 1,
                "Quotation marks go around the exact words that someone says.",
                "Showing the end of a question", "Showing the exact words someone says", "Joining two sentences", "Making a word plural")
        )
    )

    // ------------------------------------------------------------------ English, grade 8: paragraphs

    val paragraphLesson = Lesson(
        id = "lesson_paragraph",
        title = "Writing a Paragraph",
        subject = "English",
        grade = 8,
        sections = listOf(
            section("s1", "What is a paragraph?", introWords + listOf("paragraph", "paragraphs", "writing", "sentences", "idea", "indent"),
                "A paragraph is a group of sentences about one idea.",
                "When you start a new idea, you start a new paragraph on a new line.",
                "Paragraphs make writing easier to read, because they break it into small, clear pieces."),
            section("s2", "The structure of a paragraph",
                listOf("structure", "topic", "sentence", "supporting", "concluding", "conclusion", "beginning", "middle", "end"),
                "A good paragraph usually has three parts.",
                "It begins with a topic sentence that states the main idea.",
                "Next come two or three supporting sentences. They give facts, examples, or reasons.",
                "It ends with a concluding sentence that sums up the idea or links to the next paragraph."),
            section("s3", "Linking words",
                listOf("linking", "transition", "transitions", "connectives", "first", "then", "however", "because", "finally", "example"),
                "Linking words connect your sentences and show how the ideas fit together.",
                "To add an idea, use also or in addition. To give an example, use for example.",
                "To show a contrast, use however or but. To show a reason, use because. To show order, use first, then, and finally."),
            section("s4", "Planning and checking",
                listOf("plan", "planning", "draft", "drafting", "revise", "revising", "proofread", "proofreading", "edit", "editing", "check"),
                "Good writers do not just start writing. They plan first, by listing their ideas.",
                "Then they write a first draft. After that, they revise it, which means improving the ideas and the order.",
                "The last step is proofreading, which means checking spelling, punctuation, and grammar. Reading your work aloud helps you hear mistakes."),
            section("s5", "Key takeaway", takeawayWords,
                "A paragraph is a group of sentences about one idea.",
                "It has a topic sentence, supporting sentences, and a concluding sentence.",
                "Use linking words, and always plan, draft, revise, and proofread.")
        )
    )

    val paragraphQuiz = QuizSet(
        id = "quiz_paragraph",
        title = "Writing a paragraph",
        category = Curriculum.categoryFor("English", 8),
        subject = "English",
        grade = 8,
        questions = listOf(
            q("wp_q1", "What does the topic sentence of a paragraph do?", 0,
                "The topic sentence states the main idea of the paragraph, usually at the start.",
                "States the main idea", "Ends the paragraph", "Lists the spelling mistakes", "Repeats the title"),
            q("wp_q2", "Which linking words introduce an example?", 2,
                "For example introduces an example. However shows a contrast, and finally shows order.",
                "However", "Finally", "For example", "In contrast"),
            q("wp_q3", "Which step of writing is for checking spelling and punctuation?", 1,
                "Proofreading is the last step. It is where you check spelling, punctuation, and grammar.",
                "Planning", "Proofreading", "Drafting", "Brainstorming"),
            q("wp_q4", "What does a concluding sentence do?", 3,
                "The concluding sentence sums up the idea of the paragraph.",
                "Starts a new topic", "Adds a new fact", "Asks a question", "Sums up the paragraph")
        )
    )

    // ------------------------------------------------------------------ English, grade 9: formal and informal

    val formalInformalLesson = Lesson(
        id = "lesson_formal_informal",
        title = "Formal and Informal English",
        subject = "English",
        grade = 9,
        sections = listOf(
            section("s1", "Choosing the right style", introWords + listOf("formal", "informal", "register", "style", "tone", "audience", "polite"),
                "We do not write to everyone in the same way. The style we choose depends on who will read it and why we are writing.",
                "Informal English is for friends and family. Formal English is for teachers, officials, and employers.",
                "Choosing the right style is a sign of respect, and it helps your message to be taken seriously."),
            section("s2", "Informal English",
                listOf("informal", "slang", "contractions", "casual", "friend", "friends", "text", "message", "short"),
                "Informal English is relaxed. It uses short sentences, contractions such as I'm and don't, and sometimes slang.",
                "It is fine in a message to a friend. For example: Hey, are you coming tonight?",
                "It is not suitable for a job application or a letter to a headmaster."),
            section("s3", "Formal English",
                listOf("formal", "letter", "letters", "polite", "request", "greeting", "ending", "sincerely", "faithfully", "dear"),
                "Formal English is polite and careful. It avoids slang and usually writes words in full, such as I would like instead of I'd like.",
                "A formal request sounds like this: I would be grateful if you could send me the form.",
                "In British English, a formal letter that begins with Dear Sir or Madam ends with Yours faithfully. A letter that begins with a name, such as Dear Mr Hoxha, ends with Yours sincerely."),
            section("s4", "Writing a short formal email",
                listOf("email", "emails", "subject", "line", "purpose", "close", "closing", "clear", "thanks"),
                "Start with a clear subject line, so the reader knows what the email is about.",
                "Begin with a polite greeting, state your purpose in the first sentence, and give the details in short paragraphs.",
                "Thank the reader and end with a polite closing and your full name. Read it through before you send it."),
            section("s5", "Key takeaway", takeawayWords,
                "Choose your style to suit your reader: informal for friends, formal for teachers and employers.",
                "Formal English is polite, uses full forms, and avoids slang.",
                "A formal email has a subject line, a greeting, a clear purpose, and a polite closing.")
        )
    )

    val formalInformalQuiz = QuizSet(
        id = "quiz_formal_informal",
        title = "Formal and informal English",
        category = Curriculum.categoryFor("English", 9),
        subject = "English",
        grade = 9,
        questions = listOf(
            q("fi_q1", "Which sentence is the most formal?", 3,
                "A formal sentence is polite and has no slang or shortened forms.",
                "Hey, can you send me that form?", "Send me the form, okay?", "Got the form for me, mate?", "I would be grateful if you could send me the form."),
            q("fi_q2", "When do you end a formal British letter with Yours faithfully?", 1,
                "Yours faithfully goes with Dear Sir or Madam. Yours sincerely goes with a name.",
                "When you know the person well", "When it began with Dear Sir or Madam", "When you write to a close friend", "When you send a text message"),
            q("fi_q3", "Where is slang most suitable?", 2,
                "Slang is fine in a message to a friend, but not in formal writing.",
                "A job application", "A letter to the headmaster", "A message to a friend", "A school report"),
            q("fi_q4", "What is the subject line of an email for?", 0,
                "The subject line tells the reader briefly what the email is about.",
                "Telling the reader what it is about", "Saying goodbye politely", "Giving the sender's address", "Showing the date only")
        )
    )

    // ------------------------------------------------------------------ Math, grade 7: negative numbers

    val negativeNumbersLesson = Lesson(
        id = "lesson_negative_numbers",
        title = "Negative Numbers",
        subject = "Math",
        grade = 7,
        sections = listOf(
            section("s1", "What are negative numbers?", introWords + listOf("negative", "positive", "integer", "integers", "zero", "below", "temperature", "debt"),
                "A negative number is a number less than zero.",
                "We use them for things like a temperature below freezing, a height below sea level, or money that you owe.",
                "On a number line, zero is in the middle. Positive numbers are to the right of zero, and negative numbers are to the left."),
            section("s2", "Comparing negative numbers",
                listOf("compare", "comparing", "order", "ordering", "smaller", "larger", "bigger", "greater", "less", "number", "line"),
                "On a number line, numbers get larger as you move to the right and smaller as you move to the left.",
                "So negative two is greater than negative seven, because it is further to the right.",
                "Every negative number is less than zero, and every positive number is greater than zero."),
            section("s3", "Adding and subtracting",
                listOf("add", "adding", "addition", "subtract", "subtracting", "subtraction", "plus", "minus", "left", "right"),
                "Adding a positive number moves you to the right on the number line. Subtracting a positive number moves you to the left.",
                "For example, three minus five is negative two, and negative two plus five is three.",
                "Subtracting a negative number is the same as adding. For example, ten minus negative four is fourteen."),
            section("s4", "Multiplying and dividing",
                listOf("multiply", "multiplying", "multiplication", "divide", "dividing", "division", "times", "sign", "signs", "rule", "rules"),
                "When you multiply or divide two numbers with the same sign, the answer is positive.",
                "When the signs are different, the answer is negative.",
                "For example, negative three times four is negative twelve. Negative three times negative four is twelve. Negative twelve divided by three is negative four."),
            section("s5", "Key takeaway", takeawayWords,
                "Negative numbers are less than zero and lie to the left of zero on the number line.",
                "Subtracting a negative number is the same as adding.",
                "Same signs give a positive answer when multiplying or dividing. Different signs give a negative answer.")
        )
    )

    val negativeNumbersQuiz = QuizSet(
        id = "quiz_negative_numbers",
        title = "Negative numbers",
        category = Curriculum.categoryFor("Math", 7),
        subject = "Math",
        grade = 7,
        questions = listOf(
            q("ng_q1", "Which of these numbers is the smallest?", 1,
                "On the number line, negative seven is further to the left than the others, so it is the smallest.",
                "Negative two", "Negative seven", "Zero", "Three"),
            q("ng_q2", "What is three minus five?", 0,
                "Three minus five takes you two steps below zero, so the answer is negative two.",
                "Negative two", "Two", "Negative eight", "Eight"),
            q("ng_q3", "What is negative three times negative four?", 2,
                "Two negative signs make a positive, so the answer is twelve.",
                "Negative twelve", "Negative seven", "Twelve", "Seven"),
            q("ng_q4", "What is ten minus negative four?", 3,
                "Subtracting a negative number is the same as adding, so ten plus four is fourteen.",
                "Six", "Negative six", "Negative fourteen", "Fourteen")
        )
    )

    // ------------------------------------------------------------------ Math, grade 8: ratio and proportion

    val ratioLesson = Lesson(
        id = "lesson_ratio",
        title = "Ratio and Proportion",
        subject = "Math",
        grade = 8,
        sections = listOf(
            section("s1", "What is a ratio?", introWords + listOf("ratio", "ratios", "compare", "comparison", "quantities", "order"),
                "A ratio compares two or more quantities of the same kind.",
                "If a class has three boys and five girls, the ratio of boys to girls is three to five.",
                "The order matters. The ratio of girls to boys is five to three."),
            section("s2", "Simplifying a ratio",
                listOf("simplify", "simplifying", "simplest", "factor", "factors", "divide", "equivalent", "lowest", "terms"),
                "To simplify a ratio, divide both numbers by the same number, just like simplifying a fraction.",
                "The ratio twelve to eighteen simplifies to two to three, because both numbers divide by six.",
                "A ratio is in its simplest form when no number divides into both parts."),
            section("s3", "Sharing in a ratio",
                listOf("share", "sharing", "split", "parts", "total", "divide", "amount", "lek", "money"),
                "To share an amount in a ratio, first add the parts together. Then divide the amount by that total to find the size of one part. Finally, multiply to find each share.",
                "For example, share forty lek in the ratio three to five. The parts add up to eight, and one part is five lek.",
                "So the shares are fifteen lek and twenty-five lek, which add up to forty."),
            section("s4", "Proportion and scale",
                listOf("proportion", "proportional", "scale", "map", "recipe", "unit", "rate", "equal", "direct"),
                "Two quantities are in proportion when they change at the same rate. If one doubles, so does the other.",
                "If three pencils cost sixty lek, then one pencil costs twenty lek, and six pencils cost one hundred and twenty lek.",
                "A map scale of one to fifty thousand means one centimeter on the map is fifty thousand centimeters on the ground. That is five hundred meters."),
            section("s5", "Key takeaway", takeawayWords,
                "A ratio compares quantities, and the order of the numbers matters.",
                "Simplify a ratio by dividing both parts by the same number.",
                "To share in a ratio, add the parts, find one part, then multiply.")
        )
    )

    val ratioQuiz = QuizSet(
        id = "quiz_ratio",
        title = "Ratio and proportion",
        category = Curriculum.categoryFor("Math", 8),
        subject = "Math",
        grade = 8,
        questions = listOf(
            q("rp_q1", "What is the simplest form of the ratio twenty to thirty?", 2,
                "Divide both numbers by ten to get two to three.",
                "One to two", "Three to four", "Two to three", "Ten to fifteen"),
            q("rp_q2", "Forty lek is shared in the ratio three to five. How much is the larger share?", 3,
                "The parts add up to eight, so one part is five lek. The larger share is five parts, which is twenty-five lek.",
                "Fifteen lek", "Twenty lek", "Thirty lek", "Twenty-five lek"),
            q("rp_q3", "Three pencils cost sixty lek. How much do six pencils cost?", 0,
                "Six pencils is double three pencils, so the cost doubles to one hundred and twenty lek.",
                "One hundred and twenty lek", "One hundred lek", "Ninety lek", "Sixty lek"),
            q("rp_q4", "A map has a scale of one to fifty thousand. What does one centimeter on the map stand for?", 1,
                "Fifty thousand centimeters is five hundred meters.",
                "Fifty meters", "Five hundred meters", "Five kilometers", "Fifty kilometers")
        )
    )

    // ------------------------------------------------------------------ Math, grade 8: angles and triangles

    val anglesLesson = Lesson(
        id = "lesson_angles_triangles",
        title = "Angles and Triangles",
        subject = "Math",
        grade = 8,
        sections = listOf(
            section("s1", "Measuring angles", introWords + listOf("angle", "angles", "degrees", "protractor", "turn", "right", "acute", "obtuse", "straight"),
                "An angle measures a turn. We measure angles in degrees, using a protractor.",
                "A right angle is ninety degrees. An acute angle is less than ninety degrees.",
                "An obtuse angle is between ninety and one hundred and eighty degrees. A straight angle is exactly one hundred and eighty degrees, and a full turn is three hundred and sixty degrees."),
            section("s2", "Angle rules",
                listOf("rule", "rules", "straight", "line", "point", "vertically", "opposite", "sum", "add", "equal"),
                "Angles on a straight line add up to one hundred and eighty degrees.",
                "Angles around a point add up to three hundred and sixty degrees.",
                "When two straight lines cross, the angles opposite each other are equal. These are called vertically opposite angles."),
            section("s3", "Angles in a triangle",
                listOf("triangle", "triangles", "interior", "sum", "third", "equilateral", "isosceles", "scalene", "sides"),
                "The three angles inside any triangle always add up to one hundred and eighty degrees.",
                "If two angles are sixty and seventy degrees, the third angle is one hundred and eighty minus one hundred and thirty, which is fifty degrees.",
                "An equilateral triangle has three equal sides and three angles of sixty degrees. An isosceles triangle has two equal sides and two equal angles. A scalene triangle has no equal sides."),
            section("s4", "Using the rules",
                listOf("solve", "solving", "find", "missing", "unknown", "problem", "problems", "base", "apex", "working"),
                "To find a missing angle, decide which rule applies, then subtract the known angles from the total.",
                "Two angles on a straight line are one hundred and ten degrees and an unknown angle. The unknown angle is one hundred and eighty minus one hundred and ten, which is seventy degrees.",
                "An isosceles triangle has an angle of forty degrees at the top. The other two angles are equal and add up to one hundred and forty, so each is seventy degrees."),
            section("s5", "Key takeaway", takeawayWords,
                "Angles are measured in degrees. A right angle is ninety degrees and a straight line is one hundred and eighty.",
                "The angles inside a triangle add up to one hundred and eighty degrees.",
                "To find a missing angle, choose the rule and subtract the known angles from the total.")
        )
    )

    val anglesQuiz = QuizSet(
        id = "quiz_angles_triangles",
        title = "Angles and triangles",
        category = Curriculum.categoryFor("Math", 8),
        subject = "Math",
        grade = 8,
        questions = listOf(
            q("at_q1", "How many degrees do the three angles of a triangle add up to?", 0,
                "The angles inside any triangle add up to one hundred and eighty degrees.",
                "One hundred and eighty", "Ninety", "Three hundred and sixty", "Two hundred and seventy"),
            q("at_q2", "A triangle has angles of sixty and seventy degrees. How big is the third angle?", 1,
                "Sixty plus seventy is one hundred and thirty. One hundred and eighty minus one hundred and thirty is fifty.",
                "Forty", "Fifty", "Sixty", "One hundred and thirty"),
            q("at_q3", "Which of these is an obtuse angle?", 3,
                "An obtuse angle is between ninety and one hundred and eighty degrees, so one hundred and twenty degrees is obtuse.",
                "Thirty degrees", "Ninety degrees", "Seventy degrees", "One hundred and twenty degrees"),
            q("at_q4", "An isosceles triangle has an angle of forty degrees at the top. How big is each of the two equal angles at the base?", 2,
                "One hundred and eighty minus forty is one hundred and forty. Shared between two equal angles, each is seventy degrees.",
                "Forty degrees", "Sixty degrees", "Seventy degrees", "One hundred and forty degrees")
        )
    )

    // ------------------------------------------------------------------ Math, grade 9: simple equations

    val equationsLesson = Lesson(
        id = "lesson_simple_equations",
        title = "Solving Simple Equations",
        subject = "Math",
        grade = 9,
        sections = listOf(
            section("s1", "What is an equation?", introWords + listOf("equation", "equations", "unknown", "letter", "variable", "solve", "solving", "equal", "equals"),
                "An equation says that two things are equal. It often has an unknown number, which we write as a letter such as x.",
                "To solve an equation means to find the value of the unknown that makes the equation true.",
                "For example, x plus five equals twelve. The value that makes this true is seven."),
            section("s2", "The balance idea",
                listOf("balance", "scales", "both", "sides", "inverse", "operation", "operations", "opposite", "undo"),
                "Think of an equation as a pair of scales that are balanced. Whatever you do to one side, you must do to the other, to keep the balance.",
                "To get the unknown on its own, use the opposite operation. The opposite of adding is subtracting, and the opposite of multiplying is dividing.",
                "Each step keeps the scales balanced, so the answer stays true."),
            section("s3", "One-step and two-step equations",
                listOf("step", "steps", "worked", "example", "examples", "solution", "answer"),
                "Take x plus five equals twelve. Subtract five from both sides, and x equals seven.",
                "Take three times x equals twenty-one. Divide both sides by three, and x equals seven.",
                "Some equations need two steps. Take two times x plus three equals eleven. First subtract three from both sides, which gives two times x equals eight. Then divide both sides by two, and x equals four."),
            section("s4", "Checking and word problems",
                listOf("check", "checking", "substitute", "substituting", "word", "problem", "problems", "number", "doubled", "increased"),
                "Always check your answer by putting it back into the original equation. If both sides are equal, the answer is right.",
                "For a word problem, first turn the words into an equation. A number is doubled, and then seven is added. The answer is twenty-one. This is two times x plus seven equals twenty-one.",
                "Subtract seven to get two times x equals fourteen, then divide by two. The number is seven."),
            section("s5", "Key takeaway", takeawayWords,
                "An equation says two things are equal, and solving it means finding the unknown.",
                "Do the same operation to both sides, using opposite operations to get the unknown on its own.",
                "Check the answer by putting it back into the equation.")
        )
    )

    val equationsQuiz = QuizSet(
        id = "quiz_simple_equations",
        title = "Solving simple equations",
        category = Curriculum.categoryFor("Math", 9),
        subject = "Math",
        grade = 9,
        questions = listOf(
            q("se_q1", "Solve: x minus four equals nine. What is x?", 3,
                "Add four to both sides. Nine plus four is thirteen.",
                "Five", "Nine", "Four", "Thirteen"),
            q("se_q2", "Solve: two times x plus three equals eleven. What is x?", 2,
                "Subtract three to get two times x equals eight, then divide by two to get four.",
                "Seven", "Five", "Four", "Fourteen"),
            q("se_q3", "Solve: x divided by five equals six. What is x?", 1,
                "Multiply both sides by five. Six times five is thirty.",
                "Eleven", "Thirty", "One", "Five"),
            q("se_q4", "A number is doubled, and then seven is added. The answer is twenty-one. What is the number?", 0,
                "Two times x plus seven equals twenty-one. Subtract seven to get fourteen, then divide by two to get seven.",
                "Seven", "Fourteen", "Twenty-one", "Twenty-eight")
        )
    )

    // ------------------------------------------------------------------ the lists

    /** In display order: area and subject, then grade ([Curriculum.sortKey]). */
    val all: List<Lesson> = listOf(
        mainIdeaLesson, punctuationLesson, paragraphLesson, formalInformalLesson,
        negativeNumbersLesson, ratioLesson, anglesLesson, equationsLesson
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }

    val allQuizzes: List<QuizSet> = listOf(
        mainIdeaQuiz, punctuationQuiz, paragraphQuiz, formalInformalQuiz,
        negativeNumbersQuiz, ratioQuiz, anglesQuiz, equationsQuiz
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }
}
