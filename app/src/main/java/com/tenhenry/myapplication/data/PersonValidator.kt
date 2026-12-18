package com.tenhenry.myapplication.data

import androidx.annotation.StringRes
import com.tenhenry.myapplication.R

enum class Field { FIRST_NAME, LAST_NAME, BIRTH_DATE, PHONE, EMAIL, ADDRESS }

object PersonValidator {

    private val name = Regex("\\p{L}[\\p{L}\\p{M} '’-]*")
    private val phone = Regex("\\+?[0-9]{9,15}")
    private val email =
        Regex("[A-Za-z0-9_%+-]+(\\.[A-Za-z0-9_%+-]+)*@([A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}")

    fun validate(person: Person, today: String = todayIso()): Map<Field, Int> {
        val p = person.normalized()
        return buildMap {
            check(Field.FIRST_NAME, p.firstName, R.string.error_name) { name.matches(it) }
            check(Field.LAST_NAME, p.lastName, R.string.error_name) { name.matches(it) }
            check(Field.BIRTH_DATE, p.birthDate, R.string.error_birth_date) {
                it in "$MIN_BIRTH_YEAR-01-01"..today
            }
            check(Field.PHONE, p.phone, R.string.error_phone) { phone.matches(it) }
            check(Field.EMAIL, p.email, R.string.error_email) { email.matches(it) }
            check(Field.ADDRESS, p.address, R.string.error_required) { true }
        }
    }

    private fun MutableMap<Field, Int>.check(
        field: Field,
        value: String,
        @StringRes error: Int,
        isValid: (String) -> Boolean
    ) {
        if (value.isEmpty()) put(field, R.string.error_required)
        else if (!isValid(value)) put(field, error)
    }
}
