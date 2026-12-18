package com.tenhenry.myapplication.data

import java.io.Serializable

data class Person(
    val id: Long = 0,
    val firstName: String = "",
    val lastName: String = "",
    val birthDate: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = ""
) : Serializable {

    val fullName get() = "$firstName $lastName"

    fun normalized() = copy(
        firstName = firstName.collapseSpaces(),
        lastName = lastName.collapseSpaces(),
        phone = phone.filterNot { it.isWhitespace() || it == '-' },
        email = email.trim(),
        address = address.collapseSpaces()
    )

    fun isDuplicateOf(other: Person) = id != other.id &&
        firstName.equals(other.firstName, ignoreCase = true) &&
        lastName.equals(other.lastName, ignoreCase = true) &&
        birthDate == other.birthDate

    private fun String.collapseSpaces() = trim().replace(Regex("\\s+"), " ")
}
