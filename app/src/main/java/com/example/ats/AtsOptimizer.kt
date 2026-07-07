package com.example.ats

import com.example.data.ResumeEntity
import java.util.Locale

object AtsOptimizer {

    // Common English stop words to filter out during keyword extraction
    private val STOP_WORDS = setOf(
        "a", "about", "above", "after", "again", "against", "all", "am", "an", "and", "any", "are", "aren't", "as", "at",
        "be", "because", "been", "before", "being", "below", "between", "both", "but", "by", "can", "can't", "cannot",
        "could", "couldn't", "did", "didn't", "do", "does", "doesn't", "doing", "don't", "down", "during", "each", "few",
        "for", "from", "further", "had", "hadn't", "has", "hasn't", "have", "haven't", "having", "he", "he'd", "he'll",
        "he's", "her", "here", "here's", "hers", "herself", "him", "himself", "his", "how", "how's", "i", "i'd", "i'll",
        "i'm", "i've", "if", "in", "into", "is", "isn't", "it", "it's", "its", "itself", "let's", "me", "more", "most",
        "mustn't", "my", "myself", "no", "nor", "not", "of", "off", "on", "once", "only", "or", "other", "ought", "our",
        "ours", "ourselves", "out", "over", "own", "same", "shan't", "she", "she'd", "she'll", "she's", "should",
        "shouldn't", "so", "some", "such", "than", "that", "that's", "the", "their", "theirs", "them", "themselves",
        "then", "there", "there's", "these", "they", "they'd", "they'll", "they're", "they've", "this", "those", "through",
        "to", "too", "under", "until", "up", "very", "was", "wasn't", "we", "we'd", "we'll", "we're", "we've", "were",
        "weren't", "what", "what's", "when", "when's", "where", "where's", "which", "while", "who", "who's", "whom",
        "why", "why's", "with", "won't", "would", "wouldn't", "you", "you'd", "you'll", "you're", "you've", "your",
        "yours", "yourself", "yourselves", "required", "preferred", "experience", "work", "job", "candidate", "role",
        "skills", "ability", "years", "knowledge", "working", "strong", "written", "verbal", "support", "etc", "using",
        "systems", "requirements", "needs", "ideal", "successful", "must", "needs"
    )

    // Standard list of strong ATS action verbs grouped by category
    val ACTION_VERBS_CATEGORIES = mapOf(
        "Leadership & Management" to listOf("Led", "Spearheaded", "Directed", "Chaired", "Guided", "Managed", "Supervised", "Coordinated", "Headed", "Overseen", "Orchestrated", "Fostered"),
        "Technical & Development" to listOf("Engineered", "Developed", "Programmed", "Architected", "Coded", "Built", "Designed", "Formulated", "Automated", "Optimized", "Integrated", "Debugged"),
        "Innovation & Creation" to listOf("Created", "Designed", "Initiated", "Launched", "Formulated", "Established", "Devised", "Pioneered", "Authored", "Conceptualized", "Drafted"),
        "Execution & Optimization" to listOf("Optimized", "Improved", "Maximized", "Accelerated", "Enhanced", "Streamlined", "Revamped", "Restructured", "Expanded", "Reduced", "Minimized"),
        "Communication & Sales" to listOf("Collaborated", "Negotiated", "Presented", "Persuaded", "Influenced", "Secured", "Advised", "Consulted", "Authored", "Publicized", "Promoted", "Generated")
    )

    val ALL_ACTION_VERBS = ACTION_VERBS_CATEGORIES.values.flatten().toSet()

    // Key business, technical, healthcare, and creative skills keywords to force matching if present
    private val SKILL_DICTIONARY = setOf(
        "kotlin", "java", "android", "compose", "room", "sqlite", "coroutine", "swift", "ios", "flutter", "react", "angular", "vue",
        "javascript", "typescript", "python", "aws", "gcp", "azure", "docker", "kubernetes", "ci/cd", "git", "github", "sql", "nosql",
        "mongodb", "postgresql", "rest", "api", "graphql", "agile", "scrum", "product", "project", "marketing", "seo", "sales", "budget",
        "financial", "accounting", "roi", "strategy", "compliance", "stakeholder", "analytics", "data", "tableau", "powerbi", "figma",
        "adobe", "photoshop", "illustrator", "ui/ux", "wireframe", "patient", "clinical", "nursing", "medical", "treatment", "ehr", "hipaa"
    )

    data class AnalysisResult(
        val matchScore: Int,
        val foundKeywords: List<String>,
        val missingKeywords: List<String>,
        val checklist: List<ChecklistItem>,
        val verbCount: Int,
        val recommendedVerbs: List<String>
    )

    data class ChecklistItem(
        val title: String,
        val description: String,
        val isPassed: Boolean,
        val scoreImpact: Int,
        val suggestions: String
    )

    /**
     * Extracts meaningful keywords from a job description text offline
     */
    fun extractKeywords(jobDescription: String): List<String> {
        if (jobDescription.isBlank()) return emptyList()

        val cleanText = jobDescription.lowercase(Locale.ROOT)
            .replace(Regex("[^a-zA-Z\\s+#\\.]"), " ") // Keep symbols like C++, C# and .net
            .trim()

        val tokens = cleanText.split(Regex("\\s+"))
        val wordFrequency = mutableMapOf<String, Int>()

        tokens.forEach { word ->
            if (word.length >= 2 && !STOP_WORDS.contains(word)) {
                // If the word matches our pre-defined professional skill dictionary, boost its frequency or ensure it is selected
                val countBoost = if (SKILL_DICTIONARY.contains(word)) 5 else 1
                wordFrequency[word] = (wordFrequency[word] ?: 0) + countBoost
            }
        }

        // Return top 15 most frequent/significant keywords, sorted by frequency
        return wordFrequency.entries
            .sortedByDescending { it.value }
            .take(15)
            .map { it.key }
    }

    /**
     * Analyzes the resume against standard ATS rules and a job description (if provided)
     */
    fun analyzeResume(resume: ResumeEntity, jobDescription: String = ""): AnalysisResult {
        val experiences = resume.getExperiences()
        val educations = resume.getEducations()
        val skills = resume.getSkills()
        val projects = resume.getProjects()
        val certifications = resume.getCertificationsList()
        val languages = resume.getLanguagesList()

        // Combine all resume text for searching
        val resumeBuilder = StringBuilder().apply {
            append(resume.fullName).append(" ")
            append(resume.email).append(" ")
            append(resume.phone).append(" ")
            append(resume.location).append(" ")
            append(resume.linkedin).append(" ")
            append(resume.website).append(" ")
            append(resume.summary).append(" ")
            experiences.forEach {
                append(it.jobTitle).append(" ")
                append(it.company).append(" ")
                append(it.description).append(" ")
            }
            educations.forEach {
                append(it.degree).append(" ")
                append(it.school).append(" ")
                append(it.description).append(" ")
            }
            skills.forEach { append(it.name).append(" ") }
            projects.forEach {
                append(it.title).append(" ")
                append(it.role).append(" ")
                append(it.description).append(" ")
            }
            certifications.forEach { append(it).append(" ") }
            languages.forEach { append(it).append(" ") }
        }
        val resumeText = resumeBuilder.toString().lowercase(Locale.ROOT)

        // Count action verbs in the resume
        var verbCount = 0
        val foundVerbs = mutableListOf<String>()
        val resumeWords = resumeText.split(Regex("\\s+")).map { it.trim().replace(Regex("[.,;]"), "") }
        ALL_ACTION_VERBS.forEach { verb ->
            val vLower = verb.lowercase(Locale.ROOT)
            if (resumeWords.contains(vLower)) {
                verbCount++
                foundVerbs.add(verb)
            }
        }

        // 1. Keyword Scan (against job description if present)
        val jdKeywords = extractKeywords(jobDescription)
        val foundKeywords = mutableListOf<String>()
        val missingKeywords = mutableListOf<String>()

        if (jdKeywords.isNotEmpty()) {
            jdKeywords.forEach { keyword ->
                if (resumeText.contains(keyword.lowercase(Locale.ROOT))) {
                    foundKeywords.add(keyword)
                } else {
                    missingKeywords.add(keyword)
                }
            }
        }

        // 2. Build Checklist Items & Calculate Score
        val checklist = mutableListOf<ChecklistItem>()

        // Check 1: Contact Info (Full name, Email, Phone, Location)
        val hasName = resume.fullName.isNotBlank() && resume.fullName != "John Doe"
        val hasEmail = resume.email.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(resume.email).matches()
        val hasPhone = resume.phone.isNotBlank() && resume.phone.length > 5
        val hasLocation = resume.location.isNotBlank()
        val contactScore = listOf(hasName, hasEmail, hasPhone, hasLocation).count { it }
        val contactPassed = contactScore == 4
        checklist.add(ChecklistItem(
            title = "Contact Information Completeness",
            description = "Ensure Full Name, valid Email, Phone, and Location are filled.",
            isPassed = contactPassed,
            scoreImpact = 15,
            suggestions = if (contactPassed) "Perfect! Contact info is complete and ATS-friendly." 
                          else "Add your ${if(!hasName) "Full Name, " else ""}${if(!hasEmail) "valid Email, " else ""}${if(!hasPhone) "Phone Number, " else ""}${if(!hasLocation) "Location" else ""} for recruiters."
        ))

        // Check 2: Professional Summary Quality
        val summaryWordCount = resume.summary.split(Regex("\\s+")).filter { it.isNotBlank() }.size
        val summaryPassed = summaryWordCount in 40..200
        checklist.add(ChecklistItem(
            title = "Professional Summary Length",
            description = "A standard professional summary should be 40 to 200 words.",
            isPassed = summaryPassed,
            scoreImpact = 15,
            suggestions = when {
                resume.summary.isBlank() -> "Add a professional summary summarizing your career."
                summaryWordCount < 40 -> "Expand your summary. Introduce yourself, highlight 2-3 key achievements. Current count: $summaryWordCount words."
                summaryWordCount > 200 -> "Shorten your summary. Keep it brief and high-impact. Current count: $summaryWordCount words."
                else -> "Excellent! Summary length is perfect ($summaryWordCount words) for ATS parsers."
            }
        ))

        // Check 3: Experience Bullet Points Detail
        val hasExperience = experiences.isNotEmpty()
        val expDescPassed = hasExperience && experiences.all { it.description.split(Regex("\\s+")).filter { w -> w.isNotBlank() }.size >= 15 }
        checklist.add(ChecklistItem(
            title = "Experience bullet-point detail",
            description = "Each job role description should have detailed bullet points (at least 15 words) describing achievements.",
            isPassed = expDescPassed,
            scoreImpact = 20,
            suggestions = when {
                !hasExperience -> "Add at least one relevant work experience with detailed accomplishments."
                !expDescPassed -> "Expand your job descriptions. Use the CAR method (Context, Action, Result) to explain what you did and the outcomes."
                else -> "Superb! Your work experience items are highly descriptive and informative."
            }
        ))

        // Check 4: Action Verbs Density
        val verbsPassed = verbCount >= 4
        checklist.add(ChecklistItem(
            title = "ATS Action Verbs Presence",
            description = "Use strong action verbs (e.g. Led, Optimized, Spearheaded) instead of passive voice ('Responsible for').",
            isPassed = verbsPassed,
            scoreImpact = 20,
            suggestions = if (verbsPassed) "Excellent! You have used $verbCount active verbs."
                          else "Use at least 4 active verbs in your experience or project sections. Current count: $verbCount. Replace phrases like 'responsible for' with 'Delivered', 'Streamlined', or 'Spearheaded'."
        ))

        // Check 5: Skills Count
        val skillsPassed = skills.size >= 5
        checklist.add(ChecklistItem(
            title = "Skills Inventory Density",
            description = "List at least 5 technical or soft skills categorized cleanly.",
            isPassed = skillsPassed,
            scoreImpact = 15,
            suggestions = if (skillsPassed) "Perfect! You have a rich set of skills defined."
                          else "Add at least ${5 - skills.size} more key skills in your skills list to increase search match rates."
        ))

        // Check 6: Professional Link Presence
        val hasProfessionalLink = resume.linkedin.isNotBlank() || resume.website.isNotBlank()
        checklist.add(ChecklistItem(
            title = "Professional Profile Links",
            description = "Link your LinkedIn, GitHub, or Portfolio in the contact info.",
            isPassed = hasProfessionalLink,
            scoreImpact = 15,
            suggestions = if (hasProfessionalLink) "Perfect! Link is included." 
                          else "Add your LinkedIn URL, GitHub profile, or online portfolio to let recruiters see your live projects."
        ))

        // 3. Final Score Aggregation
        var scoreSum = 0
        var totalPossibleChecklistScore = 0
        checklist.forEach { item ->
            totalPossibleChecklistScore += item.scoreImpact
            if (item.isPassed) {
                scoreSum += item.scoreImpact
            }
        }

        // Base checklist score (out of 100)
        var finalScore = ((scoreSum.toFloat() / totalPossibleChecklistScore) * 100).toInt()

        // If job description is present, we adjust the score with Keyword Match Quality!
        // We make the score a blended average: 60% standard ATS formatting guidelines, 40% Keyword Match density.
        if (jdKeywords.isNotEmpty()) {
            val kwMatchRatio = if (jdKeywords.isNotEmpty()) foundKeywords.size.toFloat() / jdKeywords.size else 1f
            val kwMatchScore = (kwMatchRatio * 100).toInt()
            finalScore = (finalScore * 0.6 + kwMatchScore * 0.4).toInt()
        }

        // Caps
        finalScore = finalScore.coerceIn(5, 100)

        // Recommended Verbs: verbs not in resume that might fit
        val recommendedList = ALL_ACTION_VERBS.filter { !foundVerbs.contains(it) }.shuffled().take(6)

        return AnalysisResult(
            matchScore = finalScore,
            foundKeywords = foundKeywords,
            missingKeywords = missingKeywords,
            checklist = checklist,
            verbCount = verbCount,
            recommendedVerbs = recommendedList
        )
    }

    data class PastedAnalysisResult(
        val matchScore: Int,
        val foundKeywords: List<String>,
        val missingKeywords: List<String>,
        val checklist: List<ChecklistItem>,
        val verbCount: Int,
        val recommendedVerbs: List<String>,
        val detectedEmail: String?,
        val detectedPhone: String?,
        val detectedLinks: List<String>,
        val detectedSections: List<String>,
        val missingSections: List<String>
    )

    fun analyzePastedResume(cvText: String, jobDescription: String = ""): PastedAnalysisResult {
        val cvLower = cvText.lowercase(Locale.ROOT)
        
        // Find Email
        val emailRegex = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
        val email = emailRegex.find(cvText)?.value
        
        // Find Phone
        val phoneRegex = Regex("\\+?\\d{1,4}?[-.\\s]?\\(?\\d{1,3}?\\)?[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,9}")
        val phone = phoneRegex.find(cvText)?.value
        
        // Find Links
        val links = mutableListOf<String>()
        if (cvLower.contains("linkedin.com")) links.add("LinkedIn")
        if (cvLower.contains("github.com")) links.add("GitHub")
        
        // Check standard ATS headings
        val sectionsToCheck = mapOf(
            "Experience" to listOf("experience", "work history", "employment", "professional history"),
            "Education" to listOf("education", "academic", "university", "college"),
            "Skills" to listOf("skills", "core competencies", "technical skills", "expertise"),
            "Projects" to listOf("projects", "personal projects", "key projects")
        )
        val foundSections = mutableListOf<String>()
        val missingSections = mutableListOf<String>()
        sectionsToCheck.forEach { (section, synonyms) ->
            if (synonyms.any { cvLower.contains(it) }) {
                foundSections.add(section)
            } else {
                missingSections.add(section)
            }
        }
        
        // Count Action Verbs
        var verbCount = 0
        val foundVerbs = mutableListOf<String>()
        val cvWords = cvLower.split(Regex("\\s+")).map { it.trim().replace(Regex("[.,;]"), "") }
        ALL_ACTION_VERBS.forEach { verb ->
            val vLower = verb.lowercase(Locale.ROOT)
            if (cvWords.contains(vLower)) {
                verbCount++
                foundVerbs.add(verb)
            }
        }
        
        // Word count
        val wordCount = cvWords.filter { it.isNotBlank() }.size
        
        // Skills matching
        val foundSkills = mutableListOf<String>()
        SKILL_DICTIONARY.forEach { skill ->
            if (cvWords.contains(skill.lowercase(Locale.ROOT))) {
                foundSkills.add(skill)
            }
        }

        // Checklist for Pasted Resume
        val checklist = mutableListOf<ChecklistItem>()
        
        // 1. Contact details
        val hasEmail = email != null
        val hasPhone = phone != null
        val contactPassed = hasEmail && hasPhone
        checklist.add(ChecklistItem(
            title = "Contact Information Present",
            description = "Check if an email address and phone number are detected in your CV text.",
            isPassed = contactPassed,
            scoreImpact = 20,
            suggestions = if (contactPassed) "Both email ($email) and phone ($phone) were parsed successfully."
                          else "Ensure your email and phone number are clearly visible in the CV text."
        ))
        
        // 2. ATS Headings
        val headingsPassed = missingSections.isEmpty()
        checklist.add(ChecklistItem(
            title = "Standard ATS Section Headings",
            description = "ATS algorithms rely on standard headings (Experience, Education, Skills, Projects) to categorize your background.",
            isPassed = headingsPassed,
            scoreImpact = 25,
            suggestions = if (headingsPassed) "Perfect! Your CV contains all core standard ATS headings."
                          else "We couldn't detect: ${missingSections.joinToString(", ")}. Use standard heading terms to prevent parser errors."
        ))
        
        // 3. Action Verbs Presence
        val verbsPassed = verbCount >= 5
        checklist.add(ChecklistItem(
            title = "Action Verbs Count",
            description = "A strong CV uses action verbs to showcase results instead of passive lists.",
            isPassed = verbsPassed,
            scoreImpact = 20,
            suggestions = if (verbsPassed) "Excellent! Detected $verbCount strong action verbs."
                          else "Detected only $verbCount action verbs. Use at least 5 strong verbs like 'Spearheaded', 'Optimized', or 'Designed' to start bullet points."
        ))
        
        // 4. Word Count Check
        val lengthPassed = wordCount in 400..1500
        checklist.add(ChecklistItem(
            title = "CV Text Length",
            description = "An optimal CV has 400 to 1500 words (usually 1 or 2 pages). Too short looks empty, too long is ignored.",
            isPassed = lengthPassed,
            scoreImpact = 15,
            suggestions = if (lengthPassed) "Ideal length ($wordCount words) detected."
                          else "Your CV has $wordCount words. Aim for 400 to 1500 words for a concise 1-2 page layout."
        ))
        
        // 5. Skills presence
        val skillsPassed = foundSkills.size >= 5
        checklist.add(ChecklistItem(
            title = "Skills Density",
            description = "Verify that at least 5 technical or professional skills are highlighted in the text.",
            isPassed = skillsPassed,
            scoreImpact = 20,
            suggestions = if (skillsPassed) "Found ${foundSkills.size} relevant skill keywords."
                          else "Highlight more specific skills. Only found ${foundSkills.size} skills in the text."
        ))

        // Match Keywords with Job Description
        val jdKeywords = extractKeywords(jobDescription)
        val matchedKeywords = mutableListOf<String>()
        val missingKeywords = mutableListOf<String>()
        if (jdKeywords.isNotEmpty()) {
            jdKeywords.forEach { keyword ->
                if (cvLower.contains(keyword.lowercase(Locale.ROOT))) {
                    matchedKeywords.add(keyword)
                } else {
                    missingKeywords.add(keyword)
                }
            }
        }

        // Calculate Score
        var scoreSum = 0
        var totalPossibleChecklistScore = 0
        checklist.forEach { item ->
            totalPossibleChecklistScore += item.scoreImpact
            if (item.isPassed) {
                scoreSum += item.scoreImpact
            }
        }

        var finalScore = ((scoreSum.toFloat() / totalPossibleChecklistScore) * 100).toInt()

        if (jdKeywords.isNotEmpty()) {
            val kwMatchRatio = if (jdKeywords.isNotEmpty()) matchedKeywords.size.toFloat() / jdKeywords.size else 1f
            val kwMatchScore = (kwMatchRatio * 100).toInt()
            finalScore = (finalScore * 0.6 + kwMatchScore * 0.4).toInt()
        }

        finalScore = finalScore.coerceIn(5, 100)
        val recommendedList = ALL_ACTION_VERBS.filter { !foundVerbs.contains(it) }.shuffled().take(6)

        return PastedAnalysisResult(
            matchScore = finalScore,
            foundKeywords = matchedKeywords,
            missingKeywords = missingKeywords,
            checklist = checklist,
            verbCount = verbCount,
            recommendedVerbs = recommendedList,
            detectedEmail = email,
            detectedPhone = phone,
            detectedLinks = links,
            detectedSections = foundSections,
            missingSections = missingSections
        )
    }
}
