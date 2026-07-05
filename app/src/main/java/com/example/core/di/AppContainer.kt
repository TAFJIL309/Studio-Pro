package com.example.core.di

import android.content.Context
import com.example.core.data.ProjectDatabase
import com.example.core.network.AIService
import com.example.core.network.MockAIService
import com.example.data.repository.ProjectRepositoryImpl
import com.example.domain.repository.ProjectRepository

class AppContainer(private val context: Context) {
    
    // Database and Dao
    private val database: ProjectDatabase by lazy {
        ProjectDatabase.getDatabase(context)
    }
    
    // Project Repository
    val projectRepository: ProjectRepository by lazy {
        ProjectRepositoryImpl(database.projectDao())
    }
    
    // AI Abstraction Layer
    val aiService: AIService by lazy {
        MockAIService() // Standard mock implementation, can swap easily with Gemini service
    }
}
