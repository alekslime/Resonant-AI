package com.resonant.app.content

import com.resonant.app.i18n.UiLanguage
import com.resonant.app.i18n.UiNames

/**
 * Albanian lessons, each with a quiz. Same shape as [CurriculumExtra]: five sections, the last one "Përmbledhje",
 * short sentences, no symbols, numbers written as words. The subject stays the English id (see [Curriculum]) so the
 * lists sort the same way; the screens translate its name.
 *
 * A first draft: a native speaker and a teacher must check the wording and the facts before anything is called
 * curriculum-aligned. Shown only while the app language is Albanian, and then only these, because the voice
 * follows the app language.
 */
object CurriculumSq {

    private const val LANGUAGE = "sq"

    private fun section(id: String, title: String, keywords: List<String>, vararg sentences: String) =
        LessonSection(
            id = id,
            title = title,
            units = sentences.mapIndexed { i, text -> SemanticUnit("${id}u${i + 1}", text) },
            keywords = keywords
        )

    private val takeawayWords =
        listOf("përmbledhje", "përmbledh", "rezyme", "përfundim", "rëndësishme", "kryesore", "kujto")

    private val introWords = listOf("përkufizim", "kuptimi", "bazat", "fillestarë", "njohje")

    private fun category(subject: String, grade: Int) =
        "${UiNames.subject(UiLanguage.SQ, subject)}, klasa $grade"

    private fun q(id: String, prompt: String, correct: Int, explanation: String, vararg options: String) = QuizQuestion(
        id = id,
        prompt = SemanticUnit("${id}_prompt", prompt),
        options = options.mapIndexed { i, text -> QuizOption('A' + i, text) },
        correctIndex = correct,
        explanation = explanation
    )

    val statisticsLesson = Lesson(
        id = "lesson_sq_statistics",
        title = "Mesatarja, mediana dhe moda",
        subject = "Math",
        grade = 8,
        language = LANGUAGE,
        sections = listOf(
            section("s1", "Pse përmbledhim të dhënat", introWords + listOf("të dhëna", "mesatare", "mesatarja", "statistikë", "tipike", "listë", "sondazh"),
                "Të dhënat janë një koleksion faktesh ose numrash, si notat e një klase ose temperaturat ditore gjatë një jave.",
                "Një listë me shumë numra është e vështirë të kuptohet me një shikim, ndaj e përshkruajmë me një vlerë tipike, të quajtur mesatare.",
                "Ka tri mesatare të zakonshme: mesatarja aritmetike, mediana dhe moda. Secila na tregon diçka të ndryshme."),
            section("s2", "Mesatarja aritmetike",
                listOf("mesatare", "mesatarja", "aritmetike", "mbledh", "pjesëto", "shuma", "total", "barabartë", "njësoj"),
                "Për të gjetur mesataren aritmetike, mblidh të gjitha vlerat dhe pjesëto shumën me numrin e vlerave.",
                "Merr numrat dy, tre, tre, pesë dhe shtatë. Shuma e tyre është njëzet. Janë pesë numra, ndaj mesatarja është njëzet pjesëtuar me pesë, që është katër.",
                "Mesatarja është si të ndash totalin në mënyrë të barabartë, që secili të marrë të njëjtën sasi."),
            section("s3", "Mediana dhe moda",
                listOf("mediana", "medianën", "moda", "modën", "mes", "rend", "shpesh", "shpeshtë", "popullore"),
                "Mediana është vlera e mesit kur numrat vendosen në rend nga më i vogli te më i madhi.",
                "Për dy, tre, tre, pesë dhe shtatë, numri i mesit është tre, ndaj mediana është tre.",
                "Nëse ka dy numra në mes, mediana është mu në mes të tyre. Për dy, katër, gjashtë dhe tetë, mediana është pesë.",
                "Moda është vlera që shfaqet më shpesh. Në listën e parë moda është tre, sepse shfaqet dy herë.",
                "Një listë mund të ketë më shumë se një modë, ose asnjë modë fare nëse çdo vlerë shfaqet vetëm një herë."),
            section("s4", "Amplituda dhe zgjedhja e mesatares",
                listOf("amplituda", "amplitudën", "shpërndarje", "shpërndarja", "skajore", "skajorë", "jashtëzakonshme", "zgjedh", "zgjedhja"),
                "Amplituda na tregon sa e shpërndarë është e dhëna. Është vlera më e madhe minus vlera më e vogël.",
                "Në listën e parë amplituda është shtatë minus dy, që është pesë.",
                "Një vlerë shumë e madhe ose shumë e vogël, e quajtur vlerë skajore, e tërheq mesataren aritmetike drejt vetes, por mezi e ndryshon medianën.",
                "Prandaj për çmimet e shtëpive ose pagat, ku disa vlera janë shumë të mëdha, mediana shpesh është një vlerë tipike më e drejtë se mesatarja aritmetike."),
            section("s5", "Përmbledhje", takeawayWords,
                "Mesatarja aritmetike është totali pjesëtuar me numrin e vlerave.",
                "Mediana është vlera e mesit në rend, dhe moda është vlera më e shpeshtë.",
                "Amplituda tregon shpërndarjen, dhe një vlerë skajore mund ta ndryshojë shumë mesataren aritmetike.")
        )
    )

    val statisticsQuiz = QuizSet(
        id = "quiz_sq_statistics",
        title = "Mesatarja, mediana dhe moda",
        category = category("Math", 8),
        subject = "Math",
        grade = 8,
        language = LANGUAGE,
        questions = listOf(
            q("sst_q1", "Sa është mesatarja aritmetike e dy, katër dhe gjashtë?", 1,
                "Mblidh dy, katër dhe gjashtë dhe merr dymbëdhjetë, pastaj pjesëto me tre dhe merr katër.",
                "Dy", "Katër", "Gjashtë", "Dymbëdhjetë"),
            q("sst_q2", "Sa është mediana e një, tre, pesë, shtatë dhe nëntë?", 3,
                "Mediana është vlera e mesit në rend. Këtu numri i mesit është pesë.",
                "Tre", "Shtatë", "Nëntë", "Pesë"),
            q("sst_q3", "Cila mesatare është vlera që shfaqet më shpesh?", 0,
                "Moda është vlera që shfaqet më shpesh.",
                "Moda", "Mediana", "Mesatarja aritmetike", "Amplituda"),
            q("sst_q4", "Sa është amplituda e katër, nëntë dhe katërmbëdhjetë?", 2,
                "Amplituda është vlera më e madhe minus vlera më e vogël. Katërmbëdhjetë minus katër është dhjetë.",
                "Pesë", "Nëntë", "Dhjetë", "Katërmbëdhjetë")
        )
    )

    val nervousSystemLesson = Lesson(
        id = "lesson_sq_nervous_system",
        title = "Sistemi nervor dhe shqisat",
        subject = "Biology",
        grade = 8,
        language = LANGUAGE,
        sections = listOf(
            section("s1", "Sistemi nervor", introWords + listOf("nervor", "tru", "truri", "trurit", "palca", "kurrizore", "nerv", "nervat", "neuron", "neuronet", "sinjal", "sinjale", "kontroll", "mesazhe"),
                "Sistemi nervor dërgon mesazhe nëpër trup dhe kontrollon atë që bëjmë, ndiejmë dhe mendojmë.",
                "Ka dy pjesë kryesore. Truri dhe palca kurrizore formojnë sistemin nervor qendror. Nervat që arrijnë në çdo pjesë të trupit formojnë sistemin nervor periferik.",
                "Nervat janë bërë nga qeliza nervore të quajtura neurone. Ato bartin sinjale të vogla elektrike shumë shpejt.",
                "Truri mbrohet nga kafka, dhe palca kurrizore mbrohet nga kockat e shtyllës kurrizore."),
            section("s2", "Truri",
                listOf("cerebrum", "cerebeli", "cerebel", "trungu", "mendim", "ekuilibër", "ekuilibri", "koordinim", "koordinimi", "hemisferë", "automatike"),
                "Truri i madh është pjesa më e madhe e trurit. Ai merret me të menduarit, kujtesën, gjuhën dhe shqisat.",
                "Cerebeli ndodhet në pjesën e pasme. Ai kontrollon ekuilibrin dhe koordinimin.",
                "Trungu i trurit lidh trurin me palcën kurrizore. Ai kontrollon veprime automatike si rrahjet e zemrës dhe frymëmarrja.",
                "Truri përbëhet nga dy gjysma, dhe secila gjysmë kontrollon kryesisht anën e kundërt të trupit."),
            section("s3", "Shqisat",
                listOf("shqisa", "shqisat", "shikim", "shikimi", "sy", "sytë", "dëgjim", "dëgjimi", "vesh", "veshët", "nuhatje", "hundë", "shije", "gjuhë", "prekje", "lëkurë", "receptor", "receptorët"),
                "Kemi pesë shqisa kryesore: shikimin, dëgjimin, nuhatjen, shijen dhe prekjen.",
                "Çdo shqisë ka qeliza të veçanta të quajtura receptorë që zbulojnë një ndryshim, ose stimul, dhe e kthejnë në sinjal nervor.",
                "Sytë zbulojnë dritën, veshët zbulojnë zërin, hunda zbulon substanca kimike në ajër, gjuha zbulon substanca kimike në ushqim, dhe lëkura zbulon prekjen, presionin, ngrohtësinë dhe dhimbjen.",
                "Sinjalet udhëtojnë përgjatë neuroneve shqisore drejt trurit, i cili kupton se çfarë do të thonë."),
            section("s4", "Refleksi",
                listOf("refleks", "refleksi", "reflekset", "refleksat", "reagim", "reagoj", "shpejt", "stimul", "përgjigje", "nxehtë", "dhimbje", "motor", "efektor"),
                "Refleksi është një përgjigje e shpejtë dhe automatike që nuk pret që të mendosh.",
                "Nëse prek diçka të nxehtë, receptorët në lëkurën tënde dërgojnë një sinjal përgjatë një neuroni shqisor te palca kurrizore.",
                "Palca kurrizore e kalon mesazhin drejt e te një neuron motor, dhe muskuli e tërheq dorën tënde para se truri të ketë ndier edhe dhimbjen.",
                "Refleksat na mbrojnë nga dëmi sepse janë më të shpejta se një vendim i marrë nga truri."),
            section("s5", "Përmbledhje", takeawayWords,
                "Truri dhe palca kurrizore e kontrollojnë trupin, dhe nervat bartin sinjale për në to dhe nga to.",
                "Receptorët në shqisat zbulojnë ndryshime dhe dërgojnë sinjale te truri.",
                "Refleksat janë veprime të shpejta dhe automatike që na mbrojnë.")
        )
    )

    val nervousSystemQuiz = QuizSet(
        id = "quiz_sq_nervous_system",
        title = "Sistemi nervor dhe shqisat",
        category = category("Biology", 8),
        subject = "Biology",
        grade = 8,
        language = LANGUAGE,
        questions = listOf(
            q("snv_q1", "Cilat dy pjesë formojnë sistemin nervor qendror?", 3,
                "Truri dhe palca kurrizore formojnë sistemin nervor qendror. Nervat formojnë sistemin nervor periferik.",
                "Nervat dhe muskujt", "Sytë dhe veshët", "Zemra dhe mushkëritë", "Truri dhe palca kurrizore"),
            q("snv_q2", "Cila pjesë e trurit kontrollon ekuilibrin dhe koordinimin?", 0,
                "Cerebeli ndodhet në pjesën e pasme të trurit dhe kontrollon ekuilibrin dhe koordinimin.",
                "Cerebeli", "Truri i madh", "Kafka", "Palca kurrizore"),
            q("snv_q3", "Çfarë bëjnë receptorët?", 2,
                "Receptorët zbulojnë një ndryshim, ose stimul, dhe e kthejnë në sinjal nervor.",
                "Lëvizin muskujt", "Mbrojnë trurin", "Zbulojnë ndryshime dhe i kthejnë në sinjale nervore", "E lidhin trurin me palcën kurrizore"),
            q("snv_q4", "Pse është refleksi kaq i shpejtë?", 1,
                "Në një refleks palca kurrizore e kalon mesazhin drejt e te një neuron motor, pa pritur që truri të vendosë.",
                "Përdor vetëm sytë", "Mesazhi kalon nga palca kurrizore pa pritur që truri të vendosë", "Nuk përdor fare nerva", "Muskujt vendosin vetë")
        )
    )

    val hardwareSoftwareLesson = Lesson(
        id = "lesson_sq_hardware_software",
        title = "Hardueri dhe softueri",
        subject = "Computer science",
        grade = 7,
        language = LANGUAGE,
        sections = listOf(
            section("s1", "Hardueri dhe softueri", introWords + listOf("hardueri", "hardueret", "softueri", "fizik", "fizike", "program", "programe", "pjesë"),
                "Hardueri janë pjesët fizike të një kompjuteri që mund t'i prekësh, si ekrani, tastiera dhe çipat brenda tij.",
                "Softueri është bashkësia e udhëzimeve, ose programeve, që i thotë harduerit çfarë të bëjë. Softuerin nuk mund ta prekësh.",
                "Një kompjuter ka nevojë për të dyja. Hardueri pa softuer nuk bën asgjë, dhe softueri nuk mund të punojë pa harduer."),
            section("s2", "Hyrja, përpunimi dhe dalja",
                listOf("hyrje", "hyrja", "dalje", "dalja", "përpunim", "përpunimi", "tastierë", "tastiera", "maus", "miu", "mikrofon", "mikrofoni", "ekran", "ekrani", "altoparlant", "printer", "printeri", "pajisje"),
                "Një kompjuter merr të dhëna, i përpunon dhe jep një rezultat. Këto tri hapa quhen hyrje, përpunim dhe dalje.",
                "Pajisjet e hyrjes dërgojnë të dhëna brenda. Shembuj janë tastiera, miu, mikrofoni dhe ekrani me prekje.",
                "Pajisjet e daljes japin rezultatet jashtë. Shembuj janë ekrani, altoparlantët dhe printeri.",
                "Disa pajisje bëjnë të dyja punët. Një ekran me prekje shfaq pamje dhe gjithashtu merr prekjen tënde."),
            section("s3", "Procesori, memoria dhe ruajtja",
                listOf("procesor", "procesori", "cpu", "çip", "ram", "memorie", "memoria", "ruajtje", "ruajtja", "disk", "flash", "përkohshme", "përhershme", "ruaj"),
                "Procesori, i quajtur edhe njësia qendrore e përpunimit ose CPU, zbaton udhëzimet. Ai është si truri i kompjuterit.",
                "Memoria, shpesh e quajtur RAM, mban të dhënat dhe programet që janë në përdorim tani. Është e shpejtë, por zbrazet kur fiket rryma.",
                "Ruajtja, si një disk i ngurtë, një disk me gjendje të ngurtë ose një USB, i mban skedarët për një kohë të gjatë, edhe kur kompjuteri është i fikur.",
                "Kur ruan një skedar, ai kopjohet nga memoria në ruajtje."),
            section("s4", "Softueri i sistemit dhe aplikacionet",
                listOf("sistem", "sistemi", "operativ", "windows", "android", "linux", "ios", "aplikacion", "aplikacione", "aplikacionet", "shfletues"),
                "Softueri i sistemit kontrollon vetë kompjuterin. Lloji më i rëndësishëm është sistemi operativ.",
                "Një sistem operativ, si Windows, Android, Linux ose iOS, menaxhon harduerin, ekzekuton programet e tjera dhe të jep një mënyrë për ta përdorur pajisjen.",
                "Softueri aplikativ, ose aplikacionet, të ndihmon të kryesh një detyrë. Një shfletues uebi, një lojë dhe një program shkrimi janë aplikacione.",
                "Pa një sistem operativ, aplikacionet nuk do të kishin si t'i flasin harduerit."),
            section("s5", "Përmbledhje", takeawayWords,
                "Hardueri janë pjesët fizike dhe softueri janë programet.",
                "Një kompjuter merr hyrje, e përpunon dhe jep dalje. Procesori bën punën, memoria mban atë që është në përdorim, dhe ruajtja mban skedarët.",
                "Sistemi operativ e drejton pajisjen, dhe aplikacionet na ndihmojnë të kryejmë detyra.")
        )
    )

    val hardwareSoftwareQuiz = QuizSet(
        id = "quiz_sq_hardware_software",
        title = "Hardueri dhe softueri",
        category = category("Computer science", 7),
        subject = "Computer science",
        grade = 7,
        language = LANGUAGE,
        questions = listOf(
            q("shw_q1", "Cila nga këto është softuer?", 3,
                "Një shfletues uebi është program, pra softuer. Tre të tjerat janë pjesë fizike.",
                "Tastiera", "Ekrani", "Procesori", "Një shfletues uebi"),
            q("shw_q2", "Cila pjesë e kompjuterit zbaton udhëzimet?", 1,
                "Procesori, ose CPU, zbaton udhëzimet.",
                "Altoparlanti", "Procesori", "Printeri", "Tastiera"),
            q("shw_q3", "Çfarë ndodh me të dhënat në memorie kur fiket rryma?", 0,
                "Memoria mban të dhënat në përdorim dhe zbrazet kur fiket rryma. Ruajtja i mban skedarët për një kohë të gjatë.",
                "Zbrazen", "Ruhen përgjithmonë", "Kalojnë në ekran", "Kopjohen te tastiera"),
            q("shw_q4", "Cila nga këto është pajisje dalëse?", 2,
                "Printeri jep rezultate jashtë, pra është pajisje dalëse.",
                "Miu", "Mikrofoni", "Printeri", "Tastiera")
        )
    )

    val onlineSafetyLesson = Lesson(
        id = "lesson_sq_online_safety",
        title = "Siguria në internet",
        subject = "Computer science",
        grade = 8,
        language = LANGUAGE,
        sections = listOf(
            section("s1", "Mbrojtja e të dhënave personale", introWords + listOf("privatësi", "privatësia", "privat", "personale", "informacion", "ndaj", "ndarje", "foto", "fotografi", "profil", "cilësime"),
                "Të dhënat personale përfshijnë emrin tënd të plotë, adresën e shtëpisë, numrin e telefonit, shkollën dhe fjalëkalimet.",
                "Mendohu përpara se t'i ndash. Çdo gjë e postuar në internet mund të kopjohet dhe mund të jetë e vështirë të hiqet.",
                "Përdor cilësimet e privatësisë që postimet dhe fotot t'i shohin vetëm njerëzit që i njeh.",
                "Mos u jep detaje personale njerëzve që i njeh vetëm në internet."),
            section("s2", "Fjalëkalime të forta",
                listOf("fjalëkalim", "fjalëkalimi", "fjalëkalime", "fjalëkalimet", "hyrje", "llogari", "llogaria", "fortë", "verifikim", "verifikimi", "hapa", "kod"),
                "Një fjalëkalim i fortë është i gjatë dhe përzien shkronja, numra dhe simbole, ose përbëhet nga disa fjalë që nuk kanë lidhje mes tyre.",
                "Mos përdor kurrë emrin tënd, ditëlindjen ose një fjalë të thjeshtë si fjalëkalim.",
                "Përdor një fjalëkalim të ndryshëm për çdo llogari, që një fjalëkalim i vjedhur të mos i hapë të gjitha.",
                "Verifikimi në dy hapa shton një kontroll të dytë, si një kod i dërguar në telefonin tënd, dhe e mbron llogarinë edhe nëse fjalëkalimi vidhet.",
                "Mbaji fjalëkalimet sekrete, edhe nga miqtë."),
            section("s3", "Mashtrimet dhe phishing",
                listOf("phishing", "mashtrim", "mashtrimi", "mashtrime", "rremë", "spam", "dyshimtë", "bashkëngjitje", "virus", "malware", "shkarko", "përditësime"),
                "Phishing është një dredhi ku një kriminel shtiret si bankë, dyqan ose shok për të vjedhur informacionin tënd.",
                "Shenjat e rrezikut janë kërcënimet e ngutshme, gabimet e shkrimit, një dërgues i panjohur dhe oferta që duken tepër të mira për të qenë të vërteta.",
                "Mos kliko lidhje të dyshimta dhe mos hap skedarë bashkëngjitur që nuk i priste. Ata mund të instalojnë malware, që është softuer i dëmshëm.",
                "Nëse një mesazh të shqetëson, mos përgjigju. Trego atë te një i rritur i besuar, ose kontakto kompaninë e vërtetë në një mënyrë tjetër.",
                "Mbaji pajisjet të përditësuara dhe përdor softuer sigurie, sepse përditësimet mbyllin boshllëqet që përdorin kriminelët."),
            section("s4", "Respekti dhe kërkimi i ndihmës",
                listOf("ngacmim", "ngacmimi", "dashamirësi", "respekt", "respekti", "raporto", "blloko", "rritur", "besuar", "mërzitur", "huaj"),
                "Ji po aq i respektueshëm në internet sa do të ishe ballë për ballë. Fjalët e pahijshme mund të lëndojnë po aq edhe në ekran.",
                "Ngacmimi në internet është përdorimi i teknologjisë për të lënduar, frikësuar ose poshtëruar dikë.",
                "Nëse e sheh ose të ndodh ty, mos përgjigju. Ruaj provat, blloko personin, raporto në platformë dhe thuaji një të rrituri të besuar.",
                "Mos u takoj kurrë me dikë që e njeh vetëm në internet pa një të rritur të besuar."),
            section("s5", "Përmbledhje", takeawayWords,
                "Mbaji të dhënat personale private dhe përdor fjalëkalime të forta e të ndryshme.",
                "Ji i kujdesshëm me mesazhet dhe lidhjet e papritura, sepse mund të jenë phishing.",
                "Trego respekt për të tjerët dhe thuaji një të rrituri të besuar nëse diçka në internet të mërzit.")
        )
    )

    val onlineSafetyQuiz = QuizSet(
        id = "quiz_sq_online_safety",
        title = "Siguria në internet",
        category = category("Computer science", 8),
        subject = "Computer science",
        grade = 8,
        language = LANGUAGE,
        questions = listOf(
            q("sos_q1", "Cili nga këta është fjalëkalimi më i fortë?", 2,
                "Një përzierje e gjatë fjalësh pa lidhje, shkronjash dhe numrash është e vështirë për t'u hamendësuar. Emrat, ditëlindjet dhe fjalët e thjeshta hamendësohen lehtë.",
                "Ditëlindja jote", "Fjala fjalëkalim", "Një përzierje e gjatë fjalësh pa lidhje, shkronjash dhe numrash", "Emri yt"),
            q("sos_q2", "Çfarë është phishing?", 0,
                "Phishing është një dredhi ku një kriminel shtiret si dikush që i beson për të vjedhur informacionin tënd.",
                "Një dredhi që shtiret si dikush i besuar për të vjedhur informacion", "Një mënyrë për ta bërë internetin më të shpejtë", "Një lloj cilësimi privatësie", "Një mënyrë për të ruajtur kopje të skedarëve"),
            q("sos_q3", "Çfarë duhet të bësh me një mesazh të papritur me një lidhje të ngutshme?", 3,
                "Mos kliko lidhje të dyshimta. Trego mesazhin te një i rritur i besuar.",
                "Ta klikosh shpejt", "Ta dërgosh te të gjithë", "Të përgjigjesh me fjalëkalimin", "Të mos e klikosh dhe t'ia tregosh një të rrituri të besuar"),
            q("sos_q4", "Çfarë shton verifikimi në dy hapa?", 1,
                "Verifikimi në dy hapa shton një kontroll të dytë, si një kod i dërguar në telefonin tënd.",
                "Një lidhje më të shpejtë", "Një kontroll të dytë, si një kod i dërguar në telefon", "Një fjalëkalim më të gjatë", "Një ekran më të madh")
        )
    )

    val albaniaGeographyLesson = Lesson(
        id = "lesson_sq_geography_albania",
        title = "Gjeografia e Shqipërisë",
        subject = "Geography",
        grade = 7,
        language = LANGUAGE,
        sections = listOf(
            section("s1", "Vendndodhja dhe kufijtë", introWords + listOf("vendndodhja", "ndodhet", "kufijtë", "kufizohet", "kufi", "ballkan", "detin", "adriatik", "jon", "bregdet", "kryeqyteti", "tirana", "qytete", "port", "durrës"),
                "Shqipëria ndodhet në Evropën juglindore, në Gadishullin Ballkanik.",
                "Kufizohet me Malin e Zi në veriperëndim, me Kosovën në verilindje, me Maqedoninë e Veriut në lindje dhe me Greqinë në jug.",
                "Në perëndim ka dalje në Detin Adriatik, dhe në jugperëndim në Detin Jon. Vija bregdetare është rreth treqind e gjashtëdhjetë kilometra e gjatë.",
                "Kryeqyteti është Tirana. Qytete të tjera të mëdha janë Durrësi, Shkodra, Vlora dhe Korça.",
                "Durrësi është porti kryesor i vendit."),
            section("s2", "Relievi",
                listOf("relievi", "reliev", "mal", "male", "malor", "kodra", "kodrinor", "ultësirë", "ultësira", "alpet", "korabi", "maja", "lartësi", "bujqësore", "bujqësi"),
                "Shqipëria është kryesisht vend kodrinor dhe malor. Ultësirat zënë një pjesë më të vogël të territorit.",
                "Në veri ngrihen Alpet Shqiptare, me maja të ashpra që mbulohen me dëborë gjatë dimrit.",
                "Maja më e lartë e vendit është Maja e Korabit, në kufi me Maqedoninë e Veriut. Ajo është dy mijë e shtatëqind e gjashtëdhjetë e katër metra e lartë.",
                "Në perëndim shtrihet Ultësira Perëndimore, buzë Adriatikut. Aty ka toka të mira bujqësore dhe jeton një pjesë e madhe e popullsisë."),
            section("s3", "Lumenjtë dhe liqenet",
                listOf("lumenjtë", "lumenj", "lumi", "drini", "vjosa", "semani", "shkumbini", "mati", "liqenet", "liqeni", "shkodrës", "ohrit", "prespës", "digë", "diga", "derdhet"),
                "Drini është lumi më i gjatë që kalon nëpër Shqipëri dhe derdhet në Detin Adriatik.",
                "Vjosa është një nga lumenjtë e fundit të egër në Evropë, sepse për një pjesë të madhe të rrugës rrjedh e lirë, pa diga.",
                "Lumenj të tjerë të rëndësishëm janë Semani, Shkumbini dhe Mati.",
                "Liqeni i Shkodrës është liqeni më i madh në Ballkan. Ai ndahet me Malin e Zi.",
                "Liqeni i Ohrit ndahet me Maqedoninë e Veriut dhe është një nga liqenet më të vjetër dhe më të thellë në Evropë.",
                "Liqeni i Prespës ndahet me Greqinë dhe Maqedoninë e Veriut."),
            section("s4", "Klima dhe energjia",
                listOf("klima", "klimë", "mesdhetare", "verë", "dimër", "shi", "dëborë", "temperatura", "energji", "energjia", "elektrike", "hidrocentral", "hidrocentralet", "ujë", "rrymë"),
                "Bregdeti dhe ultësirat kanë klimë mesdhetare. Vera është e nxehtë dhe e thatë, ndërsa dimri është i butë dhe me shumë shi.",
                "Në male klima është më e freskët. Gjatë dimrit atje bie shumë dëborë dhe temperaturat janë më të ulëta.",
                "Shqipëria ka shumë lumenj me rrjedhje të fortë, ndaj pjesa më e madhe e energjisë elektrike prodhohet nga hidrocentralet.",
                "Hidrocentralet përdorin forcën e ujit që rrjedh për të prodhuar rrymë."),
            section("s5", "Përmbledhje", takeawayWords + listOf("shqipëria", "gjeografia", "vendi"),
                "Shqipëria ndodhet në Ballkan, me dalje në Detin Adriatik dhe në Detin Jon.",
                "Vendi është kryesisht malor. Maja më e lartë është Maja e Korabit, dhe ultësira kryesore është ajo perëndimore.",
                "Lumi më i gjatë është Drini, dhe Liqeni i Shkodrës është liqeni më i madh në Ballkan.",
                "Klima është mesdhetare në bregdet dhe më e ftohtë në male, dhe shumica e energjisë vjen nga uji.")
        )
    )

    val albaniaGeographyQuiz = QuizSet(
        id = "quiz_sq_geography_albania",
        title = "Gjeografia e Shqipërisë",
        category = category("Geography", 7),
        subject = "Geography",
        grade = 7,
        language = LANGUAGE,
        questions = listOf(
            q("sga_q1", "Cili është kryeqyteti i Shqipërisë?", 2,
                "Kryeqyteti i Shqipërisë është Tirana.",
                "Durrësi", "Shkodra", "Tirana", "Vlora"),
            q("sga_q2", "Cila është maja më e lartë e Shqipërisë?", 0,
                "Maja e Korabit është maja më e lartë e vendit, në kufi me Maqedoninë e Veriut.",
                "Maja e Korabit", "Mali i Tomorrit", "Mali i Dajtit", "Mali i Çikës"),
            q("sga_q3", "Cili është lumi më i gjatë që kalon nëpër Shqipëri?", 3,
                "Drini është lumi më i gjatë që kalon nëpër Shqipëri dhe derdhet në Detin Adriatik.",
                "Mati", "Semani", "Shkumbini", "Drini"),
            q("sga_q4", "Cili liqen ndahet me Malin e Zi dhe është më i madhi në Ballkan?", 1,
                "Liqeni i Shkodrës është liqeni më i madh në Ballkan dhe ndahet me Malin e Zi.",
                "Liqeni i Ohrit", "Liqeni i Shkodrës", "Liqeni i Prespës", "Liqeni i Komanit"),
            q("sga_q5", "Çfarë klime ka bregdeti shqiptar?", 2,
                "Bregdeti ka klimë mesdhetare, me verë të nxehtë e të thatë dhe dimër të butë e me shi.",
                "Klimë polare", "Klimë shkretëtire", "Klimë mesdhetare", "Klimë e ftohtë malore")
        )
    )

    val all: List<Lesson> = listOf(
        statisticsLesson, nervousSystemLesson, hardwareSoftwareLesson, onlineSafetyLesson, albaniaGeographyLesson
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }

    val allQuizzes: List<QuizSet> = listOf(
        statisticsQuiz, nervousSystemQuiz, hardwareSoftwareQuiz, onlineSafetyQuiz, albaniaGeographyQuiz
    ).sortedBy { Curriculum.sortKey(it.subject, it.grade) }
}
