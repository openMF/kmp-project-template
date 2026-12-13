/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.crypto.converter

import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Round-trips the composite values [FintechTypeConverters] persists — a `code→rate` map and a
 * `List<RatePointPair>` rate series — through their JSON column form.
 *
 * These converters back the economic-data screens (FRED series, currency rates): the map/list are
 * stored as a single JSON column, so a change to [RatePointPair]'s shape or the serialization format
 * silently breaks every stored row. The round-trips catch that, and the malformed-input cases pin the
 * contract that a corrupt column fails loudly rather than returning empty/partial data.
 */
class FintechTypeConvertersTest {

    private val converters = FintechTypeConverters()

    @Test
    fun mapRoundTripPreservesEntries() {
        val map = mapOf("USD" to 1.0, "EUR" to 0.92, "JPY" to 157.3)
        val decoded = converters.stringToMap(converters.mapToString(map))
        assertEquals(map, decoded)
    }

    @Test
    fun emptyMapRoundTrips() {
        val decoded = converters.stringToMap(converters.mapToString(emptyMap()))
        assertEquals(emptyMap(), decoded)
    }

    @Test
    fun mapRoundTripPreservesZeroNegativeAndLargeRates() {
        val map = mapOf("ZERO" to 0.0, "NEG" to -3.5, "BIG" to 1_234_567.89, "TINY" to 0.0001)
        val decoded = converters.stringToMap(converters.mapToString(map))
        assertEquals(map, decoded)
    }

    @Test
    fun ratePointsRoundTripPreservesOrderAndValues() {
        val points = listOf(
            RatePointPair("2026-01-01", 5.25),
            RatePointPair("2026-02-01", 5.00),
            RatePointPair("2026-03-01", 4.75),
        )
        val decoded = converters.stringToRatePoints(converters.ratePointsToString(points))
        assertEquals(points, decoded)
        // Order matters — a rate series is a time-ordered sequence, not a set.
        assertEquals(points.map { it.date }, decoded.map { it.date })
    }

    @Test
    fun emptyRatePointsRoundTrips() {
        val decoded = converters.stringToRatePoints(converters.ratePointsToString(emptyList()))
        assertEquals(emptyList(), decoded)
    }

    @Test
    fun singleRatePointRoundTrips() {
        val points = listOf(RatePointPair("2026-06-15", -0.1))
        assertEquals(points, converters.stringToRatePoints(converters.ratePointsToString(points)))
    }

    @Test
    fun mapToStringEmitsJsonObject() {
        assertTrue(converters.mapToString(mapOf("USD" to 1.0)).trim().startsWith("{"))
    }

    @Test
    fun ratePointsToStringEmitsJsonArray() {
        assertTrue(converters.ratePointsToString(listOf(RatePointPair("2026-01-01", 1.0))).trim().startsWith("["))
    }

    @Test
    fun malformedMapJsonThrows() {
        // A corrupted column must fail loudly — not silently decode to an empty/partial map.
        assertFailsWith<SerializationException> {
            converters.stringToMap("not-json")
        }
    }

    @Test
    fun malformedRatePointsJsonThrows() {
        assertFailsWith<SerializationException> {
            converters.stringToRatePoints("""[{"date":"2026-01-01"}]""") // missing required `value`
        }
    }
}
