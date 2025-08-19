package com.example.ssmanager.core.domain.model

data class Password(
    val id: Int = 0,
    val title: String,
    val username: String,
    val password: String,
    val url: String = "",
    val notes: String = "",
    val category: String = "General",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun isValid(): Boolean {
        return title.isNotBlank() &&
                username.isNotBlank() &&
                password.isNotBlank()
    }

    fun withUpdatedTimestamp(): Password {
        return copy(updatedAt = System.currentTimeMillis())
    }

    fun toSafeString(): String {
        return "Password(id=$id, title='$title', username='$username', " +
                "password='***', url='$url', category='$category')"
    }

    fun containsSearchTerm(searchTerm: String): Boolean {
        if (searchTerm.isBlank()) return true

        val term = searchTerm.lowercase()
        return title.lowercase().contains(term) ||
                username.lowercase().contains(term) ||
                url.lowercase().contains(term) ||
                notes.lowercase().contains(term) ||
                category.lowercase().contains(term)
    }
}

object PasswordCategories {
    const val GENERAL = "General"
    const val SOCIAL_MEDIA = "Redes Sociales"
    const val BANKING = "Bancos"
    const val EMAIL = "Email"
    const val WORK = "Trabajo"
    const val ENTERTAINMENT = "Entretenimiento"
    const val SHOPPING = "Compras"
    const val UTILITIES = "Servicios"

    val allCategories = listOf(
        GENERAL,
        SOCIAL_MEDIA,
        BANKING,
        EMAIL,
        WORK,
        ENTERTAINMENT,
        SHOPPING,
        UTILITIES
    )
}

fun List<Password>.filterByCategory(category: String): List<Password> {
    return filter { it.category == category }
}

fun List<Password>.searchByTerm(searchTerm: String): List<Password> {
    return filter { it.containsSearchTerm(searchTerm) }
}

fun List<Password>.sortedByTitle(): List<Password> {
    return sortedBy { it.title.lowercase() }
}

fun List<Password>.sortedByLastUpdated(): List<Password> {
    return sortedByDescending { it.updatedAt }
}