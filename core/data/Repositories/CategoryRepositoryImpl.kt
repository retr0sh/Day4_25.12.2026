package com.finpulse.core.data.repository

import com.finpulse.core.data.mapper.toDomain
import com.finpulse.core.database.dao.CategoryDao
import com.finpulse.core.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
) : CategoryRepository {

    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeActive().map { list -> list.map { it.toDomain() } }

    override suspend fun getCategories(): List<Category> = categoryDao.getActive().map { it.toDomain() }

    override suspend fun getCategory(id: Long): Category? = categoryDao.getById(id)?.toDomain()
}
