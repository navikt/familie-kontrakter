package no.nav.familie.kontrakter.felles

import no.nav.familie.kontrakter.felles.oppdrag.Utbetalingsperiode
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime

data class TestData(
    val field: String,
)

data class TestDataMedKeySomBegynnerMedNorskeTegn(
    val år: String,
    val felt: String,
)

data class TestDataMedNorskeTegnIKey(
    val søknad: String,
)

class EmptyBean

class JsonMapperTest {
    @Test
    fun `skal gi samme mapper ved hver bruk`() {
        assertSame(jsonMapper, jsonMapper)
    }

    @Test
    fun `utbetalingsperiode kan leses med null, utelatt og utfylt sluttdato`() {
        val json =
            """{
                "erEndringPåEksisterendePeriode": false,
                "periodeId": 1,
                "datoForVedtak": "2026-01-01",
                "klassifisering": "GHGSORMG",
                "vedtakdatoFom": "2026-01-01",
                "vedtakdatoTom": null,
                "sats": 100,
                "satsType": "MND",
                "utbetalesTil": "mottaker",
                "behandlingId": 1
            }"""
        val type = Utbetalingsperiode::class.java
        val løpendePeriode = jsonMapper.readValue(json, type)

        assertEquals(null, løpendePeriode.vedtakdatoTom)
        assertEquals(løpendePeriode, jsonMapper.readValue(json.replace("\"vedtakdatoTom\": null,", ""), type))
        assertEquals(løpendePeriode, jsonMapper.readValue(jsonMapper.writeValueAsString(løpendePeriode), type))
        assertEquals(
            LocalDate.of(2026, 12, 31),
            jsonMapper.readValue(json.replace("\"vedtakdatoTom\": null", "\"vedtakdatoTom\": \"2026-12-31\""), type).vedtakdatoTom,
        )
    }

    @Test
    fun `skal serialisere og deserialisere felt med privat synlighet`() {
        data class PrivateField(
            val visible: String,
            private val hidden: String = "secret",
        )
        val obj = PrivateField("yes")
        val json = jsonMapper.writeValueAsString(obj)
        val deserialized = jsonMapper.readValue(json, PrivateField::class.java)
        assertEquals(obj, deserialized)
    }

    @Test
    fun `skal støtte Kotlin data-klasser`() {
        val data = TestData("abc")
        val json = jsonMapper.writeValueAsString(data)
        val result = jsonMapper.readValue(json, TestData::class.java)
        assertEquals(data, result)
    }

    @Test
    fun `skal deserialisere YearMonth`() {
        val yearMonth = YearMonth.of(2024, 6)
        val json = "\"2024-06\""
        val result = jsonMapper.readValue(json, YearMonth::class.java)
        assertEquals(yearMonth, result)
    }

    @Test
    fun `skal deserialisere LocalDate`() {
        val date = LocalDate.of(2024, 6, 1)
        val json = "\"2024-06-01\""
        val result = jsonMapper.readValue(json, LocalDate::class.java)
        assertEquals(date, result)
    }

    @Test
    fun `skal deserialisere LocalDateTime`() {
        val dateTime = LocalDateTime.of(2024, 6, 1, 1, 2, 3, 400)
        val json = "\"2024-06-01T01:02:03.000000400\""
        val result = jsonMapper.readValue(json, LocalDateTime::class.java)
        assertEquals(dateTime, result)
    }

    @Test
    fun `skal deserialisere ZonedDateTime`() {
        val dateTime = ZonedDateTime.of(2024, 6, 1, 1, 2, 3, 400, ZoneId.of("Europe/Oslo"))
        val json = "\"2024-06-01T01:02:03.000000400+02:00\""
        val result = jsonMapper.readValue(json, ZonedDateTime::class.java)
        assertEquals(dateTime, result.toInstant().atZone(ZoneId.of("Europe/Oslo")))
    }

    @Test
    fun `skal deserialisere YearMonth over 9999`() {
        val yearMonth = YearMonth.of(999999, 6)
        val json = "\"999999-06\""
        val result = jsonMapper.readValue(json, YearMonth::class.java)
        assertEquals(yearMonth, result)
    }

    @Test
    fun `skal ignorere ukjente felter`() {
        val json = """{"field":"abc","unknown":"value"}"""
        val result = jsonMapper.readValue(json, TestData::class.java)
        assertEquals("abc", result.field)
    }

    @Test
    fun `skal ikke feile på tomme beans`() {
        val bean = EmptyBean()
        assertDoesNotThrow {
            jsonMapper.writeValueAsString(bean)
        }
    }

    @Test
    fun `skal skrive datoer som ISO-8601-strenger, ikke tidsstempler`() {
        val yearMonth = YearMonth.of(2024, 6)
        val json = jsonMapper.writeValueAsString(yearMonth)
        assertEquals("\"2024-06\"", json)
    }

    @Test
    fun `skal skrive støtte å skriver YearMonth over 9999`() {
        val yearMonth = YearMonth.of(999999999, 6)
        val json = jsonMapper.writeValueAsString(yearMonth)
        assertEquals("\"999999999-06\"", json)
    }

    @Test
    fun `skal skrive LocalDate`() {
        val date = LocalDateTime.of(2024, 6, 1, 1, 1).toLocalDate()
        val json = jsonMapper.writeValueAsString(date)
        assertEquals("\"2024-06-01\"", json)
    }

    @Test
    fun `skal skrive LocalDateTime`() {
        val dateTime = LocalDateTime.of(2024, 6, 1, 1, 1)
        val json = jsonMapper.writeValueAsString(dateTime)
        assertEquals("\"2024-06-01T01:01:00\"", json)
    }

    @Test
    fun `skal skrive ZonedDateTime`() {
        val dateTime = ZonedDateTime.of(2024, 6, 1, 1, 1, 42, 32, ZoneId.of("Europe/Oslo"))
        val json = jsonMapper.writeValueAsString(dateTime)
        assertEquals("\"2024-06-01T01:01:42.000000032+02:00\"", json)
    }

    @Test
    fun `skal serialisere og deserialisere json key som starter med norske tegn`() {
        val data = TestDataMedKeySomBegynnerMedNorskeTegn(år = "2024", felt = "Foo")
        val json = jsonMapper.writeValueAsString(data)
        assertEquals("""{"år":"2024","felt":"Foo"}""", json)

        val deserialized = jsonMapper.readValue(json, TestDataMedKeySomBegynnerMedNorskeTegn::class.java)
        assertEquals(data, deserialized)
    }

    @Test
    fun `skal serialisere og deserialisere json key som harnorske tegn`() {
        val data = TestDataMedNorskeTegnIKey(søknad = "Jeg søker")
        val json = jsonMapper.writeValueAsString(data)
        assertEquals("""{"søknad":"Jeg søker"}""", json)

        val deserialized = jsonMapper.readValue(json, TestDataMedNorskeTegnIKey::class.java)
        assertEquals(data, deserialized)
    }

    @Test
    fun `skal serialisere og deserialisere tom string`() {
        val data = TestData("")
        val json = jsonMapper.writeValueAsString(data)
        assertEquals("""{"field":""}""", json)

        val deserialized = jsonMapper.readValue(json, TestData::class.java)
        assertEquals(data, deserialized)
    }

    @Test
    fun `skal serialiser og deserialiser null`() {
        data class TestData(
            val field: String,
            val field2: String? = null,
        )

        val data = TestData("fdsfd")
        val json = jsonMapper.writeValueAsString(data)
        assertEquals("""{"field":"fdsfd","field2":null}""", json)

        val deserialized = jsonMapper.readValue(json, TestData::class.java)
        assertEquals(data, deserialized)
    }

    @Test
    fun `enum med toString skal serialiseres med name`() {
        val firstJson = jsonMapper.writeValueAsString(TestEnum.ENUM)
        assertEquals("\"ENUM\"", firstJson)

        assertEquals(TestEnum.ENUM, jsonMapper.readValue("\"ENUM\"", TestEnum::class.java))
    }

    enum class TestEnum {
        ENUM,
        ;

        override fun toString(): String =
            when (this) {
                ENUM -> "EnumString"
            }
    }
}
