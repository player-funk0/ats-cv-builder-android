package com.example.data

import kotlinx.coroutines.flow.Flow

class ResumeRepository(private val resumeDao: ResumeDao) {
    val allResumes: Flow<List<ResumeEntity>> = resumeDao.getAllResumes()

    fun getResumeById(id: Int): Flow<ResumeEntity?> = resumeDao.getResumeById(id)

    suspend fun getResumeByIdOneShot(id: Int): ResumeEntity? = resumeDao.getResumeByIdOneShot(id)

    suspend fun insert(resume: ResumeEntity): Long = resumeDao.insertResume(resume)

    suspend fun update(resume: ResumeEntity) = resumeDao.updateResume(resume)

    suspend fun delete(resume: ResumeEntity) = resumeDao.deleteResume(resume)
}
