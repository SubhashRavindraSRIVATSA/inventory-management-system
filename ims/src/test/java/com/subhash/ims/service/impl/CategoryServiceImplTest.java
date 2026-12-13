package com.subhash.ims.service.impl;

import com.subhash.ims.dto.request.CategoryRequestDto;
import com.subhash.ims.dto.response.CategoryResponseDto;
import com.subhash.ims.entity.Category;
import com.subhash.ims.exception.BadRequestException;
import com.subhash.ims.exception.ResourceAlreadyExistsException;
import com.subhash.ims.exception.ResourceNotFoundException;
import com.subhash.ims.mapper.CategoryMapper;
import com.subhash.ims.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category category;
    private Category parentCategory;
    private CategoryRequestDto requestDto;
    private CategoryResponseDto responseDto;

    @BeforeEach
    void setUp() {
        parentCategory = Category.builder()
                .name("Parent Category")
                .description("Parent Description")
                .active(true)
                .build();
        parentCategory.setId(1L);

        category = Category.builder()
                .name("Electronics")
                .description("Electronic items")
                .active(true)
                .build();
        category.setId(2L);

        requestDto = new CategoryRequestDto();
        requestDto.setName("Electronics");
        requestDto.setDescription("Electronic items");
        requestDto.setActive(true);

        responseDto = CategoryResponseDto.builder()
                .id(2L)
                .name("Electronics")
                .description("Electronic items")
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Create category successfully without parent")
    void createCategory_Success_NoParent() {
        when(categoryRepository.existsByNameIgnoreCase(requestDto.getName())).thenReturn(false);
        when(categoryMapper.toEntity(requestDto)).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        CategoryResponseDto result = categoryService.createCategory(requestDto);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Electronics");
        verify(categoryRepository).existsByNameIgnoreCase("Electronics");
        verify(categoryRepository).save(category);
        verify(categoryMapper).toResponse(category);
    }

    @Test
    @DisplayName("Create category successfully with valid parent ID")
    void createCategory_Success_WithParent() {
        requestDto.setParentCategoryId(1L);
        when(categoryRepository.existsByNameIgnoreCase(requestDto.getName())).thenReturn(false);
        when(categoryMapper.toEntity(requestDto)).thenReturn(category);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(parentCategory));
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        CategoryResponseDto result = categoryService.createCategory(requestDto);

        assertThat(result).isNotNull();
        assertThat(category.getParentCategory()).isEqualTo(parentCategory);
        verify(categoryRepository).findById(1L);
        verify(categoryRepository).save(category);
    }

    @Test
    @DisplayName("Create category throws ResourceAlreadyExistsException when name exists")
    void createCategory_ThrowsAlreadyExists() {
        when(categoryRepository.existsByNameIgnoreCase(requestDto.getName())).thenReturn(true);

        assertThatThrownBy(() -> categoryService.createCategory(requestDto))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessageContaining("Category already exists");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create category throws ResourceNotFoundException when parent not found")
    void createCategory_ThrowsParentNotFound() {
        requestDto.setParentCategoryId(99L);
        when(categoryRepository.existsByNameIgnoreCase(requestDto.getName())).thenReturn(false);
        when(categoryMapper.toEntity(requestDto)).thenReturn(category);
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.createCategory(requestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Parent category not found");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Update category successfully")
    void updateCategory_Success() {
        CategoryRequestDto updateRequest = new CategoryRequestDto();
        updateRequest.setName("Updated Electronics");
        updateRequest.setDescription("Updated description");
        updateRequest.setActive(true);

        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCase("Updated Electronics")).thenReturn(false);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        CategoryResponseDto result = categoryService.updateCategory(2L, updateRequest);

        assertThat(result).isNotNull();
        verify(categoryMapper).updateEntity(updateRequest, category);
        verify(categoryRepository).save(category);
    }

    @Test
    @DisplayName("Update category throws ResourceNotFoundException when category not found")
    void updateCategory_ThrowsNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.updateCategory(99L, requestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Category not found with id : 99");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Update category throws ResourceAlreadyExistsException when new name exists")
    void updateCategory_ThrowsAlreadyExists() {
        CategoryRequestDto updateRequest = new CategoryRequestDto();
        updateRequest.setName("Existing Name");

        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCase("Existing Name")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.updateCategory(2L, updateRequest))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessageContaining("Category already exists");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Delete category successfully when no subcategories exist")
    void deleteCategory_Success() {
        category.setSubCategories(Collections.emptyList());
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));

        categoryService.deleteCategory(2L);

        verify(categoryRepository).delete(category);
    }

    @Test
    @DisplayName("Delete category throws BadRequestException when subcategories exist")
    void deleteCategory_ThrowsBadRequestWhenSubCategoriesExist() {
        category.getSubCategories().add(parentCategory);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));

        assertThatThrownBy(() -> categoryService.deleteCategory(2L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Cannot delete category having sub categories.");

        verify(categoryRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Get category by ID successfully")
    void getCategoryById_Success() {
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        CategoryResponseDto result = categoryService.getCategoryById(2L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        verify(categoryRepository).findById(2L);
    }

    @Test
    @DisplayName("Get category by ID throws ResourceNotFoundException when not found")
    void getCategoryById_ThrowsNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getCategoryById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Category not found with id : 99");
    }

    @Test
    @DisplayName("Get all categories successfully")
    void getAllCategories_Success() {
        when(categoryRepository.findAll()).thenReturn(List.of(category));
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        List<CategoryResponseDto> result = categoryService.getAllCategories();

        assertThat(result).hasSize(1);
        verify(categoryRepository).findAll();
    }

    @Test
    @DisplayName("Get root categories successfully")
    void getRootCategories_Success() {
        when(categoryRepository.findByParentCategoryIsNull()).thenReturn(List.of(category));
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        List<CategoryResponseDto> result = categoryService.getRootCategories();

        assertThat(result).hasSize(1);
        verify(categoryRepository).findByParentCategoryIsNull();
    }

    @Test
    @DisplayName("Get subcategories successfully")
    void getSubCategories_Success() {
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(categoryRepository.findByParentCategoryId(1L)).thenReturn(List.of(category));
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        List<CategoryResponseDto> result = categoryService.getSubCategories(1L);

        assertThat(result).hasSize(1);
        verify(categoryRepository).existsById(1L);
        verify(categoryRepository).findByParentCategoryId(1L);
    }

    @Test
    @DisplayName("Get subcategories throws ResourceNotFoundException when parent does not exist")
    void getSubCategories_ThrowsParentNotFound() {
        when(categoryRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> categoryService.getSubCategories(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Parent category not found.");

        verify(categoryRepository, never()).findByParentCategoryId(any());
    }
}
