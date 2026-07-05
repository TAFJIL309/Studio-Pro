package com.example.data.repository

import com.example.core.data.ProjectDao
import com.example.core.data.ProjectEntity
import com.example.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow

class ProjectRepositoryImpl(private val projectDao: ProjectDao) : ProjectRepository {
    override fun getAllProjects(): Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    override suspend fun getProjectById(id: Int): ProjectEntity? = projectDao.getProjectById(id)

    override suspend fun insertProject(project: ProjectEntity): Long = projectDao.insertProject(project)

    override suspend fun updateProject(project: ProjectEntity) = projectDao.updateProject(project)

    override suspend fun deleteProject(project: ProjectEntity) = projectDao.deleteProject(project)

    override suspend fun deleteProjectById(id: Int) = projectDao.deleteProjectById(id)
}
