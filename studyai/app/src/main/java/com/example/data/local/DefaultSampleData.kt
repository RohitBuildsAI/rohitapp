package com.example.data.local

import com.example.data.model.*

object DefaultSampleData {

    val scienceDocId = "doc_science_light_101"
    val mathDocId = "doc_math_quadratic_102"
    val socialDocId = "doc_social_climate_103"

    val initialProfile = StudentProfileEntity(
        id = 1,
        name = "Aarav Sharma",
        classLevel = "Class 10",
        board = "Karnataka SSLC",
        medium = "English",
        targetPercentage = 95,
        dailyStudyGoalMinutes = 60,
        studyStreakDays = 7,
        lastActiveTimestamp = System.currentTimeMillis()
    )

    val sampleDocuments = listOf(
        DocumentEntity(
            id = scienceDocId,
            title = "Light: Reflection and Refraction",
            sourceType = SourceType.PDF,
            sourceUrlOrFileName = "NCERT_Class10_Physics_Ch10.pdf",
            rawContent = """Light is a form of energy that enables us to see objects. Reflection of light is the phenomenon of bouncing back of light rays into the same medium when they fall on a surface. 
Laws of Reflection: 
1. The angle of incidence is equal to the angle of reflection (i = r). 
2. The incident ray, the reflected ray and the normal to the mirror at the point of incidence, all lie in the same plane.
Spherical Mirrors: Concave mirror (converging) and Convex mirror (diverging).
Mirror Formula: 1/f = 1/v + 1/u.
Magnification: m = -v/u = h'/h.
Refraction of light: Bending of light as it passes obliquely from one transparent medium to another.
Snell's Law: sin i / sin r = constant = n2/n1 (refractive index).
Lens Formula: 1/f = 1/v - 1/u. Power of lens: P = 1/f (in metres), unit is Dioptre (D).""",
            subject = "Science",
            chapter = "Chapter 10: Light",
            classLevel = "Class 10",
            board = "CBSE & Karnataka SSLC",
            isBookmarked = true,
            estimatedReadMinutes = 8
        ),
        DocumentEntity(
            id = mathDocId,
            title = "Quadratic Equations",
            sourceType = SourceType.YOUTUBE,
            sourceUrlOrFileName = "https://www.youtube.com/watch?v=kY3n_2k41xU",
            rawContent = """A quadratic equation in the variable x is an equation of the form ax^2 + bx + c = 0, where a, b, c are real numbers and a != 0.
Methods of solving quadratic equations:
1. Factorisation (splitting the middle term).
2. Completing the square.
3. Quadratic Formula (Sridharacharya's rule): x = (-b ± √(b^2 - 4ac)) / (2a).
Nature of Roots (Discriminant D = b^2 - 4ac):
- If D > 0: Two distinct real roots.
- If D = 0: Two equal real roots (x = -b / 2a).
- If D < 0: No real roots (roots are imaginary).""",
            subject = "Mathematics",
            chapter = "Chapter 4: Quadratic Equations",
            classLevel = "Class 10",
            board = "Karnataka SSLC",
            isBookmarked = false,
            estimatedReadMinutes = 6
        ),
        DocumentEntity(
            id = socialDocId,
            title = "Indian Climate & Monsoons",
            sourceType = SourceType.PDF,
            sourceUrlOrFileName = "SSLC_SocialScience_Geography_Ch4.pdf",
            rawContent = """India has a 'Tropical Monsoon' type of climate. The climate of India is influenced by latitude, altitude, distance from the sea, relief, and monsoon winds.
Four Seasons in India:
1. Winter Season (December to February): Coldest month is January. Mawsynram receives highest rainfall in the world.
2. Summer Season (March to May): High temperature, local convectional rain like Kalbaisakhi (West Bengal), Mango Showers (Kerala), Coffee Blossom (Karnataka).
3. South-West Monsoon Season (June to September): Also called Rainy Season. Arabian Sea branch and Bay of Bengal branch.
4. Retreating Monsoon Season (October to November): North-East winds cause rainfall on the Coromandel coast (Tamil Nadu).""",
            subject = "Social Science",
            chapter = "Geography: Indian Climate",
            classLevel = "Class 10",
            board = "Karnataka SSLC",
            isBookmarked = false,
            estimatedReadMinutes = 7
        )
    )

    val sampleSummaries = listOf(
        StudySummaryEntity(
            documentId = scienceDocId,
            mainIdea = "Light is an electromagnetic wave that undergoes reflection and refraction following well-defined laws, enabling image formation by mirrors and lenses.",
            importantConcepts = listOf(
                "Laws of Reflection and Refraction",
                "Concave and Convex Mirrors ray diagrams",
                "Sign Convention (Cartesian Coordinate System)",
                "Snell's Law and Absolute Refractive Index",
                "Lens Formula and Power of Lens (Dioptre)"
            ),
            definitions = listOf(
                DefinitionItem("Reflection", "The bouncing back of light rays into the same medium upon hitting a reflective surface."),
                DefinitionItem("Refraction", "The phenomenon of bending of light rays as they travel from one optical medium to another of different optical density."),
                DefinitionItem("Power of Lens", "The reciprocal of its focal length in metres (P = 1/f), representing its degree of convergence or divergence. Unit is Dioptre (D)."),
                DefinitionItem("Refractive Index", "Ratio of speed of light in vacuum (c) to speed of light in medium (v): n = c / v.")
            ),
            formulas = listOf(
                FormulaItem("Mirror Formula", "1/f = 1/v + 1/u", "Relates focal length (f), image distance (v), and object distance (u) for spherical mirrors."),
                FormulaItem("Lens Formula", "1/f = 1/v - 1/u", "Relates focal length (f), image distance (v), and object distance (u) for thin lenses."),
                FormulaItem("Linear Magnification", "m = h' / h = -v / u (Mirrors) | m = +v / u (Lenses)", "Ratio of height of image to height of object."),
                FormulaItem("Snell's Law", "n1 * sin(i) = n2 * sin(r)", "Governs the angle of refraction across two medium boundaries.")
            ),
            examples = listOf(
                ExampleItem("Dentist's Mirror", "Dentists use concave mirrors to see enlarged virtual images of teeth when placed within focal length."),
                ExampleItem("Rear-view Mirror", "Convex mirrors are used in vehicles because they always give an erect, diminished image and a wider field of view.")
            ),
            keyPoints = listOf(
                "A concave mirror forms real & inverted images for all positions except when the object is between pole and focus (where it forms virtual & erect).",
                "Convex mirror and concave lens always form virtual, erect, and diminished images.",
                "Focal length of concave mirror/lens is negative (-), convex mirror/lens is positive (+).",
                "Speed of light in vacuum is 3 × 10^8 m/s."
            ),
            quickRevisionNotes = listOf(
                "Mirror Formula: 1/f = 1/v + 1/u",
                "Lens Formula: 1/f = 1/v - 1/u",
                "P = 1/f (in metres) [Dioptre 'D']",
                "1 D is the power of a lens of focal length 1 metre",
                "Sign convention: u is always negative (-)",
                "Convex mirror: f is positive (+), Concave mirror: f is negative (-)"
            )
        ),
        StudySummaryEntity(
            documentId = mathDocId,
            mainIdea = "Quadratic equations are 2nd-degree polynomials of the form ax² + bx + c = 0, solvable by factoring or the quadratic formula, with roots determined by the discriminant.",
            importantConcepts = listOf(
                "Standard quadratic form: ax² + bx + c = 0 (a ≠ 0)",
                "Discriminant D = b² - 4ac",
                "Nature of roots based on D",
                "Sridharacharya quadratic formula"
            ),
            definitions = listOf(
                DefinitionItem("Quadratic Equation", "An algebraic equation of second degree having highest power of variable as 2."),
                DefinitionItem("Discriminant", "The term D = b² - 4ac which determines whether roots are real, equal, or non-real.")
            ),
            formulas = listOf(
                FormulaItem("Quadratic Formula", "x = (-b ± √(b² - 4ac)) / (2a)", "Gives the two roots for any quadratic equation ax² + bx + c = 0."),
                FormulaItem("Discriminant", "D = b² - 4ac", "D > 0 (2 distinct real roots), D = 0 (2 equal real roots), D < 0 (no real roots).")
            ),
            examples = listOf(
                ExampleItem("Factorisation Example", "x² - 5x + 6 = 0 -> (x - 2)(x - 3) = 0 -> x = 2, 3.")
            ),
            keyPoints = listOf(
                "Every quadratic equation has exactly two roots (real or complex).",
                "If D = 0, the equal roots are given by x = -b / (2a).",
                "Sum of roots = -b/a, Product of roots = c/a."
            ),
            quickRevisionNotes = listOf(
                "ax² + bx + c = 0 (a ≠ 0)",
                "Roots: x = (-b ± √D) / (2a)",
                "D = b² - 4ac",
                "D > 0: Real & Distinct",
                "D = 0: Real & Equal",
                "D < 0: No real roots"
            )
        )
    )

    val sampleFlashcards = listOf(
        FlashcardEntity(
            id = "fc_sci_1",
            documentId = scienceDocId,
            question = "What is the SI unit of power of a lens?",
            answer = "Dioptre (D). One dioptre is the power of a lens whose focal length is 1 metre (1 D = 1 m⁻¹).",
            topic = "Lens Power",
            difficulty = DifficultyLevel.EASY
        ),
        FlashcardEntity(
            id = "fc_sci_2",
            documentId = scienceDocId,
            question = "Why are convex mirrors preferred as rear-view mirrors in vehicles?",
            answer = "1. They always give an erect, though diminished image.\n2. They have a wider field of view as they are curved outwards.",
            topic = "Spherical Mirrors",
            difficulty = DifficultyLevel.MEDIUM
        ),
        FlashcardEntity(
            id = "fc_sci_3",
            documentId = scienceDocId,
            question = "State Snell's law of refraction.",
            answer = "The ratio of sine of angle of incidence to the sine of angle of refraction is a constant, for the light of a given colour and for the given pair of media: sin(i) / sin(r) = constant (n₂₁).",
            topic = "Refraction",
            difficulty = DifficultyLevel.MEDIUM
        ),
        FlashcardEntity(
            id = "fc_sci_4",
            documentId = scienceDocId,
            question = "What is the relation between radius of curvature (R) and focal length (f) of a spherical mirror?",
            answer = "R = 2f (or f = R / 2).",
            topic = "Mirror Formulas",
            difficulty = DifficultyLevel.EASY
        ),
        FlashcardEntity(
            id = "fc_math_1",
            documentId = mathDocId,
            question = "What is the discriminant formula for ax² + bx + c = 0?",
            answer = "D = b² - 4ac.",
            topic = "Quadratic Equations",
            difficulty = DifficultyLevel.EASY
        ),
        FlashcardEntity(
            id = "fc_math_2",
            documentId = mathDocId,
            question = "What is the nature of roots if D = 0?",
            answer = "The quadratic equation has two equal real roots: x = -b / (2a).",
            topic = "Nature of Roots",
            difficulty = DifficultyLevel.EASY
        )
    )

    val sampleQuestions = listOf(
        PracticeQuestionEntity(
            id = "pq_sci_1",
            documentId = scienceDocId,
            question = "A convex lens of focal length 20 cm produces an image of an object placed 30 cm in front of it. Find the image distance.",
            answer = "v = +60 cm (Real and inverted image formed on the other side of lens).",
            explanation = "Using Lens formula: 1/f = 1/v - 1/u. Here f = +20 cm, u = -30 cm. 1/v = 1/20 + 1/(-30) = 1/20 - 1/30 = (3 - 2)/60 = 1/60. Hence v = +60 cm.",
            type = QuestionType.NUMERICAL,
            difficulty = DifficultyLevel.MEDIUM,
            marks = 3,
            topic = "Refraction & Lenses",
            isPYQ = true,
            pyqYear = "2023",
            pyqBoard = "CBSE",
            pyqVerified = true,
            importanceRank = ImportanceRank.HIGH_PRIORITY,
            whyImportant = "Lens formula numericals appear frequently in Section C of Board Examinations.",
            introduction = "Recall Cartesian Sign Convention: convex lens focal length is positive (+), object distance is negative (-).",
            mainPoints = listOf(
                "Given: f = +20 cm, u = -30 cm",
                "Apply formula: 1/f = 1/v - 1/u => 1/v = 1/f + 1/u",
                "Calculation: 1/v = 1/20 - 1/30 = 1/60",
                "Result: v = +60 cm"
            ),
            conclusion = "The positive sign indicates a real and inverted image formed 60 cm on the opposite side."
        ),
        PracticeQuestionEntity(
            id = "pq_sci_2",
            documentId = scienceDocId,
            question = "Which of the following materials cannot be used to make a lens?",
            answer = "Clay",
            explanation = "Clay is opaque and does not allow light to pass through, hence it cannot cause refraction.",
            type = QuestionType.MCQ,
            difficulty = DifficultyLevel.EASY,
            marks = 1,
            topic = "Lenses",
            options = listOf("Water", "Glass", "Plastic", "Clay"),
            correctOptionIndex = 3,
            isPYQ = true,
            pyqYear = "2022",
            pyqBoard = "Karnataka SSLC",
            pyqVerified = true,
            importanceRank = ImportanceRank.VERY_IMPORTANT,
            whyImportant = "Direct conceptual NCERT question asked repeatedly in Multiple Choice Questions."
        ),
        PracticeQuestionEntity(
            id = "pq_sci_3",
            documentId = scienceDocId,
            question = "State two laws of refraction of light and express Snell's law mathematically.",
            answer = "1. Incident ray, refracted ray, and normal at the point of incidence all lie in the same plane.\n2. sin(i)/sin(r) = n₂₁ (constant).",
            explanation = "Snell's law governs refraction between two transparent optical media.",
            type = QuestionType.SHORT_ANSWER,
            difficulty = DifficultyLevel.MEDIUM,
            marks = 2,
            topic = "Refraction",
            isPYQ = true,
            pyqYear = "2024",
            pyqBoard = "Karnataka SSLC",
            pyqVerified = true,
            importanceRank = ImportanceRank.HIGH_PRIORITY,
            whyImportant = "Fundamental theory question for 2-mark category in State and Central boards.",
            introduction = "Refraction occurs when light enters a medium with different optical speed.",
            mainPoints = listOf(
                "Law 1: All rays and normal lie in the same plane at the interface.",
                "Law 2: Ratio of sine of angle of incidence to sine of angle of refraction is constant."
            ),
            conclusion = "Mathematically expressed as n₁ * sin(i) = n₂ * sin(r)."
        ),
        PracticeQuestionEntity(
            id = "pq_sci_4",
            documentId = scienceDocId,
            question = "Explain with a neat ray diagram the image formation by a concave mirror when an object is placed between its pole (P) and principal focus (F).",
            answer = "A virtual, erect, and magnified image is formed behind the mirror.",
            explanation = "This is the unique case for a concave mirror where rays diverge after reflection and appear to meet behind the mirror.",
            type = QuestionType.LONG_ANSWER,
            difficulty = DifficultyLevel.HARD,
            marks = 5,
            topic = "Mirror Ray Diagrams",
            isPYQ = false,
            pyqBoard = "CBSE",
            pyqVerified = false,
            importanceRank = ImportanceRank.HIGH_PRIORITY,
            whyImportant = "High-priority revision question: 5-mark ray diagram questions test both geometric precision and conceptual grasp.",
            introduction = "When an object is placed very close to a concave mirror (between P and F), the reflected rays diverge.",
            mainPoints = listOf(
                "Ray 1: Parallel to principal axis reflects through Focus (F).",
                "Ray 2: Directed towards Center of Curvature reflects back along the same path.",
                "The two rays appear to intersect behind the mirror when extended backwards.",
                "Image properties: Behind mirror, Virtual & Erect, Magnified."
            ),
            conclusion = "This optical property makes concave mirrors ideal for shaving and dental examinations."
        ),
        PracticeQuestionEntity(
            id = "pq_math_1",
            documentId = mathDocId,
            question = "Find the discriminant of the quadratic equation 2x² - 4x + 3 = 0 and hence find the nature of its roots.",
            answer = "D = -8; No real roots exist (roots are non-real/imaginary).",
            explanation = "a = 2, b = -4, c = 3. D = b² - 4ac = (-4)² - 4(2)(3) = 16 - 24 = -8. Since D < 0, no real roots.",
            type = QuestionType.SHORT_ANSWER,
            difficulty = DifficultyLevel.MEDIUM,
            marks = 2,
            topic = "Nature of Roots",
            isPYQ = true,
            pyqYear = "2023",
            pyqBoard = "Karnataka SSLC",
            pyqVerified = true,
            importanceRank = ImportanceRank.VERY_IMPORTANT,
            whyImportant = "Standard 2-mark evaluation problem on Discriminant computation."
        )
    )

    val sampleWeakTopics = listOf(
        WeakTopicEntity(
            topic = "Lens Formula & Numericals",
            subject = "Science",
            totalAnswered = 10,
            correctCount = 5,
            accuracyPercentage = 50,
            recommendedAction = "Revise sign convention rules and practice 5 numerical problems."
        ),
        WeakTopicEntity(
            topic = "Quadratic Word Problems",
            subject = "Mathematics",
            totalAnswered = 8,
            correctCount = 4,
            accuracyPercentage = 50,
            recommendedAction = "Practice forming algebraic equations from speed-distance word problems."
        ),
        WeakTopicEntity(
            topic = "Monsoon Wind Branches",
            subject = "Social Science",
            totalAnswered = 12,
            correctCount = 10,
            accuracyPercentage = 83,
            recommendedAction = "Great grasp! Take a quick 5-minute refresher before exam."
        )
    )
}
