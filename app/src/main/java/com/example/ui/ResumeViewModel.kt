package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ats.AtsOptimizer
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray

class ResumeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ResumeRepository
    
    init {
        val db = AppDatabase.getDatabase(application)
        repository = ResumeRepository(db.resumeDao())
    }

    val resumes: StateFlow<List<ResumeEntity>> = repository.allResumes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentResume = MutableStateFlow<ResumeEntity?>(null)
    val currentResume: StateFlow<ResumeEntity?> = _currentResume.asStateFlow()

    private val _jobDescription = MutableStateFlow("")
    val jobDescription: StateFlow<String> = _jobDescription.asStateFlow()

    // Dynamically analyzed ATS result based on current resume and pasted job description
    val atsAnalysis: StateFlow<AtsOptimizer.AnalysisResult?> = combine(
        currentResume.filterNotNull(),
        jobDescription
    ) { resume, jd ->
        AtsOptimizer.analyzeResume(resume, jd)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun createNewResume(title: String, industry: String = "Technology") {
        viewModelScope.launch {
            val baseResume = ResumeEntity.createDefault(title).copy(
                industry = industry,
                templateId = when(industry) {
                    "Technology" -> "modern_ats"
                    "Business" -> "classic_executive"
                    "Creative" -> "creative_accent"
                    "Healthcare" -> "clinical_clean"
                    else -> "academic_serif"
                }
            )
            val newId = repository.insert(baseResume)
            // Retrieve and set as active
            val inserted = repository.getResumeByIdOneShot(newId.toInt())
            _currentResume.value = inserted
        }
    }

    fun loadResume(id: Int) {
        viewModelScope.launch {
            val found = repository.getResumeByIdOneShot(id)
            if (found != null) {
                _currentResume.value = found
            }
        }
    }

    fun selectResume(resume: ResumeEntity?) {
        _currentResume.value = resume
    }

    fun updateJobDescription(text: String) {
        _jobDescription.value = text
    }

    fun deleteResume(resume: ResumeEntity) {
        viewModelScope.launch {
            repository.delete(resume)
            if (_currentResume.value?.id == resume.id) {
                _currentResume.value = null
            }
        }
    }

    fun saveCurrentResume() {
        val current = _currentResume.value ?: return
        viewModelScope.launch {
            val updated = current.copy(lastModified = System.currentTimeMillis())
            repository.update(updated)
            _currentResume.value = updated
        }
    }

    fun updatePersonalInfo(
        fullName: String,
        email: String,
        phone: String,
        location: String,
        linkedin: String,
        website: String,
        summary: String
    ) {
        val current = _currentResume.value ?: return
        _currentResume.value = current.copy(
            fullName = fullName,
            email = email,
            phone = phone,
            location = location,
            linkedin = linkedin,
            website = website,
            summary = summary
        )
        saveCurrentResume()
    }

    fun updateTemplate(templateId: String) {
        val current = _currentResume.value ?: return
        _currentResume.value = current.copy(templateId = templateId)
        saveCurrentResume()
    }

    fun updateIndustry(industry: String) {
        val current = _currentResume.value ?: return
        _currentResume.value = current.copy(industry = industry)
        saveCurrentResume()
    }

    fun addExperience(exp: Experience) {
        val current = _currentResume.value ?: return
        val list = current.getExperiences().toMutableList()
        list.add(exp)
        _currentResume.value = current.copy(experienceJson = Experience.toJsonArray(list))
        saveCurrentResume()
    }

    fun updateExperience(updatedExp: Experience) {
        val current = _currentResume.value ?: return
        val list = current.getExperiences().map { if (it.id == updatedExp.id) updatedExp else it }
        _currentResume.value = current.copy(experienceJson = Experience.toJsonArray(list))
        saveCurrentResume()
    }

    fun removeExperience(expId: String) {
        val current = _currentResume.value ?: return
        val list = current.getExperiences().filter { it.id != expId }
        _currentResume.value = current.copy(experienceJson = Experience.toJsonArray(list))
        saveCurrentResume()
    }

    fun addEducation(edu: Education) {
        val current = _currentResume.value ?: return
        val list = current.getEducations().toMutableList()
        list.add(edu)
        _currentResume.value = current.copy(educationJson = Education.toJsonArray(list))
        saveCurrentResume()
    }

    fun updateEducation(updatedEdu: Education) {
        val current = _currentResume.value ?: return
        val list = current.getEducations().map { if (it.id == updatedEdu.id) updatedEdu else it }
        _currentResume.value = current.copy(educationJson = Education.toJsonArray(list))
        saveCurrentResume()
    }

    fun removeEducation(eduId: String) {
        val current = _currentResume.value ?: return
        val list = current.getEducations().filter { it.id != eduId }
        _currentResume.value = current.copy(educationJson = Education.toJsonArray(list))
        saveCurrentResume()
    }

    fun addSkill(skill: Skill) {
        val current = _currentResume.value ?: return
        val list = current.getSkills().toMutableList()
        // Prevent adding exact duplicates
        if (list.none { it.name.lowercase().trim() == skill.name.lowercase().trim() }) {
            list.add(skill)
            _currentResume.value = current.copy(skillsJson = Skill.toJsonArray(list))
            saveCurrentResume()
        }
    }

    fun removeSkill(skillId: String) {
        val current = _currentResume.value ?: return
        val list = current.getSkills().filter { it.id != skillId }
        _currentResume.value = current.copy(skillsJson = Skill.toJsonArray(list))
        saveCurrentResume()
    }

    fun addProject(proj: Project) {
        val current = _currentResume.value ?: return
        val list = current.getProjects().toMutableList()
        list.add(proj)
        _currentResume.value = current.copy(projectsJson = Project.toJsonArray(list))
        saveCurrentResume()
    }

    fun updateProject(updatedProj: Project) {
        val current = _currentResume.value ?: return
        val list = current.getProjects().map { if (it.id == updatedProj.id) updatedProj else it }
        _currentResume.value = current.copy(projectsJson = Project.toJsonArray(list))
        saveCurrentResume()
    }

    fun removeProject(projId: String) {
        val current = _currentResume.value ?: return
        val list = current.getProjects().filter { it.id != projId }
        _currentResume.value = current.copy(projectsJson = Project.toJsonArray(list))
        saveCurrentResume()
    }

    fun addCertification(certName: String) {
        val current = _currentResume.value ?: return
        val list = current.getCertificationsList().toMutableList()
        if (certName.isNotBlank() && !list.contains(certName)) {
            list.add(certName)
            val arr = JSONArray()
            list.forEach { arr.put(it) }
            _currentResume.value = current.copy(certificationsJson = arr.toString())
            saveCurrentResume()
        }
    }

    fun removeCertification(certName: String) {
        val current = _currentResume.value ?: return
        val list = current.getCertificationsList().filter { it != certName }
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        _currentResume.value = current.copy(certificationsJson = arr.toString())
        saveCurrentResume()
    }

    fun addLanguage(langName: String) {
        val current = _currentResume.value ?: return
        val list = current.getLanguagesList().toMutableList()
        if (langName.isNotBlank() && !list.contains(langName)) {
            list.add(langName)
            val arr = JSONArray()
            list.forEach { arr.put(it) }
            _currentResume.value = current.copy(languagesJson = arr.toString())
            saveCurrentResume()
        }
    }

    fun removeLanguage(langName: String) {
        val current = _currentResume.value ?: return
        val list = current.getLanguagesList().filter { it != langName }
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        _currentResume.value = current.copy(languagesJson = arr.toString())
        saveCurrentResume()
    }
}
