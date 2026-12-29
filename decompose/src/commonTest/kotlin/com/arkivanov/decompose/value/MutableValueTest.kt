package com.arkivanov.decompose.value

import com.arkivanov.decompose.Cancellation
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@Suppress("TestFunctionName")
class MutableValueTest {

    private val value = MutableValue("0")

    @Test
    fun WHEN_created_THEN_initial_value() {
        assertEquals("0", value.value)
    }

    @Test
    fun WHEN_value_changed_THEN_new_value() {
        value.value = "1"

        assertEquals("1", value.value)
    }

    @Test
    fun WHEN_subscribe_THEN_current_value_emitted() {
        val values = ArrayList<String>()

        value.subscribe { values += it }

        assertContentEquals(listOf("0"), values)
    }

    @Test
    fun WHEN_observer_replaced_during_delivery_THEN_value_emitted_only_once() {
        val values = ArrayList<String>()
        val observer: (String) -> Unit = { values += it }
        lateinit var cancellation: Cancellation
        value.subscribe {
            if (it == "1") {
                cancellation.cancel()
                value.subscribe(observer)
            }
        }
        cancellation = value.subscribe(observer)

        value.value = "1"
        value.value = "2"

        assertContentEquals(listOf("0", "1", "2"), values)
    }

    @Test
    fun GIVEN_observer_threw_on_subscribe_WHEN_subscribed_again_THEN_values_emitted() {
        val values = ArrayList<String>()
        val observer: (String) -> Unit = {
            check(it != "0")
            values += it
        }
        assertFailsWith<IllegalStateException> { value.subscribe(observer) }
        value.value = "1"

        value.subscribe(observer)
        value.value = "2"

        assertContentEquals(listOf("1", "2"), values)
    }

    @Test
    fun GIVEN_observer_resubscribed_WHEN_first_subscription_throws_THEN_new_subscription_kept() {
        val values = ArrayList<String>()
        lateinit var observer: (String) -> Unit
        observer = {
            if (it == "0") {
                value.subscribe(observer).cancel()
                value.value = "1"
                value.subscribe(observer)
                error("Initial delivery failed")
            }

            values += it
        }

        assertFailsWith<IllegalStateException> { value.subscribe(observer) }
        value.value = "2"

        assertContentEquals(listOf("1", "2"), values)
    }

    @Test
    fun GIVEN_observer_resubscribed_WHEN_old_subscription_cancelled_THEN_new_subscription_kept() {
        val values = ArrayList<String>()
        val observer: (String) -> Unit = { values += it }
        val old = value.subscribe(observer)
        value.subscribe(observer).cancel()
        val current = value.subscribe(observer)

        old.cancel()
        value.value = "1"
        current.cancel()
        value.value = "2"

        assertContentEquals(listOf("0", "0", "1"), values)
    }

    @Test
    fun GIVEN_multiple_observers_subscribed_WHEN_value_changed_THEN_new_value_emitted() {
        val values = List(10) { ArrayList<String>() }

        repeat(10) { index ->
            value.subscribe { values[index] += it }
        }

        value.value = "1"
        value.value = "2"
        value.value = "3"

        assertContentEquals(List(10) { listOf("0", "1", "2", "3") }, values)
    }

    @Test
    fun GIVEN_observer_threw_on_update_WHEN_value_changed_again_THEN_new_value_emitted() {
        val cancellation = value.subscribe { check(it != "1") }
        assertFailsWith<IllegalStateException> { value.value = "1" }
        cancellation.cancel()
        val values = ArrayList<String>()
        value.subscribe { values += it }

        value.value = "2"

        assertContentEquals(listOf("1", "2"), values)
    }

    @Test
    fun GIVEN_unsubscribed_WHEN_value_changed_THEN_not_emitted() {
        val values = ArrayList<String>()
        val cancellation = value.subscribe { values += it }
        cancellation.cancel()
        values.clear()

        value.value = "1"

        assertContentEquals(emptyList(), values)
    }

    @Test
    fun GIVEN_multiple_subscribes_and_one_unsubscribed_WHEN_value_changed_THEN_value_emitted_to_subscribed() {
        val values = ArrayList<String>()
        val cancellation = value.subscribe {}
        value.subscribe { values += it }
        cancellation.cancel()
        values.clear()

        value.value = "1"

        assertContentEquals(listOf("1"), values)
    }

    @Test
    fun GIVEN_multiple_subscribes_and_one_unsubscribed_WHEN_value_changed_THEN_value_not_emitted_to_unsubscribed() {
        val values = ArrayList<String>()
        val cancellation = value.subscribe { values += it }
        value.subscribe {}
        cancellation.cancel()
        values.clear()

        value.value = "1"

        assertContentEquals(emptyList(), values)
    }

    @Test
    fun WHEN_compareAndSet_with_expected_value_THEN_returns_true() {
        val result = value.compareAndSet(expected = value.value, new = "1")

        assertTrue(result)
    }

    @Test
    fun WHEN_compareAndSet_with_expected_value_THEN_new_value() {
        value.compareAndSet(expected = value.value, new = "1")

        assertEquals("1", value.value)
    }

    @Test
    fun WHEN_compareAndSet_with_unexpected_value_THEN_returns_false() {
        val result = value.compareAndSet(expected = "1", new = "2")

        assertFalse(result)
    }

    @Test
    fun WHEN_compareAndSet_with_unexpected_value_THEN_old_value() {
        value.compareAndSet(expected = "1", new = "2")

        assertEquals("0", value.value)
    }

    @Test
    fun WHEN_update_THEN_new_value() {
        value.update { it + "1" }

        assertEquals("01", value.value)
    }

    @Test
    fun WHEN_getAndUpdate_THEN_new_value() {
        value.getAndUpdate { it + "1" }

        assertEquals("01", value.value)
    }

    @Test
    fun WHEN_getAndUpdate_THEN_returns_old_value() {
        val result = value.getAndUpdate { it + "1" }

        assertEquals("0", result)
    }

    @Test
    fun WHEN_updateAndGet_THEN_new_value() {
        value.updateAndGet { it + "1" }

        assertEquals("01", value.value)
    }

    @Test
    fun WHEN_updateAndGet_THEN_returns_new_value() {
        val result = value.updateAndGet { it + "1" }

        assertEquals("01", result)
    }
}
