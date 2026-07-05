package com.example.domain.repository

import com.example.core.data.ProjectEntity
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun getAllProjects(): Flow<List<ProjectEntity>>
    suspend fun getProjectById(id: Int): ProjectEntity?
    suspend fun insertProject(project: ProjectEntity): Long
    suspend fun updateProject(project: ProjectEntity)
    suspend fun deleteProject(project: ProjectEntity)
    suspend fun deleteProjectById(id: Int)
}
