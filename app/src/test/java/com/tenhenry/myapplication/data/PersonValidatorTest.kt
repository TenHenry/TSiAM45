package com.tenhenry.myapplication.data

import com.tenhenry.myapplication.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonValidatorTest {

    private val valid = Person(
        firstName = "Łucja",
        lastName = "Nowak-Żółć",
        birthDate = "1999-02-28",
        phone = "+48 123-456-789",
        email = "lucja.nowak@example.com",
        address = "ul. Długa 1/2, 00-001 Warszawa"
    )

    private fun validate(person: Person) = PersonValidator.validate(person, today = "2026-12-12")

    @Test
    fun acceptsValidPerson() = assertEquals(emptyMap<Field, Int>(), validate(valid))

    @Test
    fun requiresEveryField() {
        assertEquals(Field.entries.associateWith { R.string.error_required }, validate(Person()))
        assertEquals(setOf(Field.ADDRESS), validate(valid.copy(address = "   ")).keys)
    }

    @Test
    fun rejectsInvalidNames() {
        listOf("Jan1", "-Jan", "J@n").forEach {
            assertEquals(it, setOf(Field.FIRST_NAME), validate(valid.copy(firstName = it)).keys)
        }
    }

    @Test
    fun checksBirthDateRange() {
        listOf("1900-01-01", "2026-12-12").forEach {
            assertTrue(it, validate(valid.copy(birthDate = it)).isEmpty())
        }
        listOf("1899-12-31", "2026-12-13").forEach {
            assertEquals(it, setOf(Field.BIRTH_DATE), validate(valid.copy(birthDate = it)).keys)
        }
    }

    @Test
    fun rejectsInvalidPhones() {
        listOf("12345678", "1234567890123456", "12345678a", "123+456789").forEach {
            assertEquals(it, setOf(Field.PHONE), validate(valid.copy(phone = it)).keys)
        }
    }

    @Test
    fun rejectsInvalidEmails() {
        listOf("jan", "jan@", "@x.pl", "jan@x", "jan..k@x.pl", "jan@x..pl", "jan k@x.pl").forEach {
            assertEquals(it, setOf(Field.EMAIL), validate(valid.copy(email = it)).keys)
        }
    }

    @Test
    fun normalizesInput() {
        val person = valid.copy(firstName = "  Anna   Maria ", email = " a@b.pl ").normalized()
        assertEquals("Anna Maria", person.firstName)
        assertEquals("a@b.pl", person.email)
        assertEquals("+48123456789", person.phone)
    }

    @Test
    fun detectsDuplicates() {
        val saved = valid.copy(id = 1)
        assertTrue(valid.copy(firstName = "łucja").isDuplicateOf(saved))
        assertFalse(valid.copy(birthDate = "1999-03-01").isDuplicateOf(saved))
        assertFalse(saved.isDuplicateOf(saved))
    }

    @Test
    fun convertsDates() {
        assertEquals("28.02.1999", isoToDisplay("1999-02-28"))
        assertEquals("", isoToDisplay(""))
        assertEquals("1965-07-04", millisToIso(isoToMillis("1965-07-04")!!))
    }
}
