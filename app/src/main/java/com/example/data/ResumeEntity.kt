package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resumes")
data class ResumeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val linkedin: String = "",
    val website: String = "",
    val summary: String = "",
    val industry: String = "Technology",
    val templateId: String = "modern_ats",
    val lastModified: Long = System.currentTimeMillis(),
    val experienceJson: String = "[]",
    val educationJson: String = "[]",
    val skillsJson: String = "[]",
    val projectsJson: String = "[]",
    val certificationsJson: String = "[]", // Stores as comma-separated or JSON list
    val languagesJson: String = "[]"       // Stores as comma-separated or JSON list
) {
    // Helper fields to easily retrieve parsed objects in the app
    fun getExperiences(): List<Experience> = Experience.fromJsonArray(experienceJson)
    fun getEducations(): List<Education> = Education.fromJsonArray(educationJson)
    fun getSkills(): List<Skill> = Skill.fromJsonArray(skillsJson)
    fun getProjects(): List<Project> = Project.fromJsonArray(projectsJson)

    // Helpers to easily handle certifications and languages as direct lists
    fun getCertificationsList(): List<String> {
        val list = mutableListOf<String>()
        if (certificationsJson.isEmpty() || certificationsJson == "[]") return list
        try {
            val arr = org.json.JSONArray(certificationsJson)
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
        } catch (e: Exception) {
            // fallback if it's stored as comma-separated
            return certificationsJson.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
        return list
    }

    fun getLanguagesList(): List<String> {
        val list = mutableListOf<String>()
        if (languagesJson.isEmpty() || languagesJson == "[]") return list
        try {
            val arr = org.json.JSONArray(languagesJson)
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
        } catch (e: Exception) {
            // fallback if it's stored as comma-separated
            return languagesJson.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
        return list
    }

    companion object {
        fun createDefault(title: String): ResumeEntity {
            return ResumeEntity(
                title = title,
                fullName = "",
                email = "",
                phone = "",
                location = "",
                linkedin = "",
                website = "",
                summary = "",
                industry = "",
                templateId = "modern_ats",
                experienceJson = "[]",
                educationJson = "[]",
                skillsJson = "[]",
                projectsJson = "[]",
                certificationsJson = "[]",
                languagesJson = "[]"
            )
        }
    }
}
