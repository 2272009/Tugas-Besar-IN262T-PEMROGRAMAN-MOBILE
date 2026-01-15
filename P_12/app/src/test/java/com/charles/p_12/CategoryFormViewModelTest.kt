package com.charles.p_12

import android.app.Application
import com.charles.p_12.entity.Category
import com.charles.p_12.repository.CategoryRepository
import com.charles.p_12.viewmodel.CategoryFormViewModel
import io.mockk.mockk
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CategoryFormViewModelTest {
    private lateinit var viewModel: CategoryFormViewModel
    private val mockRepo = mockk<CategoryRepository>(relaxed = true)
    private val mockApp = mockk<Application>(relaxed = true)

    @Before
    fun setup() {
        viewModel = CategoryFormViewModel(mockApp)
        // SUNTIKKAN mockRepo ke dalam viewModel
        viewModel.repository = mockRepo
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `saveCategory fails when ID is already used`() {
        val existingCategories = listOf(Category(1, "Electronics"))
        viewModel.idText = "1"
        viewModel.saveCategory(existingCategories) { }
        assertEquals("ID 1 sudah terdaftar!", viewModel.errorMessage)
    }

    @Test
    fun `saveCategory fails when ID is not a number`() {
        viewModel.idText = "abc"
        viewModel.saveCategory(emptyList()) { }
        assertEquals("ID harus berupa angka!", viewModel.errorMessage)
    }
}