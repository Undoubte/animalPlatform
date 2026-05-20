package com.example.animalplatform.data.remote

data class FieldConfig(
    val fieldId: String,
    val label: String,
    val type: String,          // TEXT, NUMERIC, SINGLE_SELECT
    val required: Boolean = false,
    val options: List<String>? = null
)