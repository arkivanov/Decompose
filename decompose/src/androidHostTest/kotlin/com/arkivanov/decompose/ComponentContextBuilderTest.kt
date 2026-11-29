package com.arkivanov.decompose

import com.arkivanov.decompose.router.TestViewModel
import com.arkivanov.decompose.testutils.consume
import com.arkivanov.decompose.testutils.logEvents
import com.arkivanov.decompose.testutils.register
import com.arkivanov.essenty.viewmodel.getOrCreate
import com.arkivanov.essenty.navigationevent.addDirectInput
import com.arkivanov.essenty.navigationevent.addHandler
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@Suppress("TestFunctionName")
@RunWith(RobolectricTestRunner::class)
class ComponentContextBuilderTest {

    @Test
    fun WHEN_created_THEN_lifecycle_resumed() {
        val owner = TestOwner()
        val ctx = owner.componentContext()
        val events = ctx.lifecycle.logEvents()

        assertContentEquals(listOf("onCreate", "onStart", "onResume"), events)
    }

    @Test
    fun WHEN_recreated_THEN_old_lifecycle_destroyed() {
        var owner = TestOwner()
        val ctx = owner.componentContext()
        val events = ctx.lifecycle.logEvents()
        events.clear()

        owner = owner.recreate(isChangingConfigurations = false)
        owner.componentContext()

        assertContentEquals(listOf("onPause", "onStop", "onDestroy"), events)
    }

    @Test
    fun WHEN_recreated_THEN_new_lifecycle_resumed() {
        var owner = TestOwner()
        owner.componentContext()

        owner = owner.recreate(isChangingConfigurations = false)
        val ctx = owner.componentContext()
        val events = ctx.lifecycle.logEvents()

        assertContentEquals(listOf("onCreate", "onStart", "onResume"), events)
    }

    @Test
    fun WHEN_recreated_THEN_saves_and_restores_state() {
        var owner = TestOwner()
        var ctx = owner.componentContext()
        ctx.stateKeeper.register(key = "key") { "saved_state" }

        owner = owner.recreate(isChangingConfigurations = false)
        ctx = owner.componentContext()
        val restoredState = ctx.stateKeeper.consume<String>(key = "key")

        assertEquals("saved_state", restoredState)
    }

    @Test
    fun WHEN_configuration_changed_THEN_saves_and_restores_state() {
        var owner = TestOwner()
        var ctx = owner.componentContext()
        ctx.stateKeeper.register(key = "key") { "saved_state" }

        owner = owner.recreate(isChangingConfigurations = true)
        ctx = owner.componentContext()
        val restoredState = ctx.stateKeeper.consume<String>(key = "key")

        assertEquals("saved_state", restoredState)
    }

    @Test
    fun retains_instances() {
        var owner = TestOwner()
        var ctx = owner.componentContext()
        val instance1 = ctx.viewModelStore.getOrCreate(key = "key", factory = ::TestViewModel)

        owner = owner.recreate()
        ctx = owner.componentContext()
        val instance2 = ctx.viewModelStore.getOrCreate(key = "key", factory = ::TestViewModel)

        assertSame(instance1, instance2)
    }

    @Test
    fun GIVEN_isStateSavingAllowed_is_false_on_save_WHEN_configuration_changed_THEN_state_not_saved() {
        var owner = TestOwner()
        var ctx = owner.componentContext(isStateSavingAllowed = { false })
        ctx.stateKeeper.register(key = "key") { "saved_state" }

        owner = owner.recreate()
        ctx = owner.componentContext()
        val restoredState = ctx.stateKeeper.consume<String>(key = "key")

        assertNull(restoredState)
    }

    @Test
    fun GIVEN_isStateSavingAllowed_is_false_on_save_WHEN_configuration_changed_THEN_instances_not_retained() {
        var owner = TestOwner()
        var ctx = owner.componentContext(isStateSavingAllowed = { false })
        val instance1 = ctx.viewModelStore.getOrCreate(key = "key", factory = ::TestViewModel)

        owner = owner.recreate()
        ctx = owner.componentContext()
        val instance2 = ctx.viewModelStore.getOrCreate(key = "key", factory = ::TestViewModel)

        assertNotSame(instance1, instance2)
    }

    @Test
    fun GIVEN_isStateSavingAllowed_is_false_on_save_WHEN_configuration_changed_THEN_old_instances_destroyed() {
        var owner = TestOwner()
        val ctx = owner.componentContext(isStateSavingAllowed = { false })
        val instance1 = ctx.viewModelStore.getOrCreate(key = "key", factory = ::TestViewModel)

        owner = owner.recreate()
        owner.componentContext()

        assertTrue(instance1.isDestroyed)
    }

    @Test
    fun WHEN_configuration_changed_and_discardSavedState_is_true_on_restore_THEN_discards_saved_state() {
        var owner = TestOwner()
        var ctx = owner.componentContext()
        ctx.stateKeeper.register(key = "key") { "saved_state" }

        owner = owner.recreate()
        ctx = owner.componentContext(discardSavedState = true)
        val restoredState = ctx.stateKeeper.consume<String>(key = "key")

        assertNull(restoredState)
    }

    @Test
    fun WHEN_configuration_changed_and_discardSavedState_is_true_on_restore_THEN_instances_not_retained() {
        var owner = TestOwner()
        var ctx = owner.componentContext()
        val instance1 = ctx.viewModelStore.getOrCreate(key = "key", factory = ::TestViewModel)

        owner = owner.recreate()
        ctx = owner.componentContext(discardSavedState = true)
        val instance2 = ctx.viewModelStore.getOrCreate(key = "key", factory = ::TestViewModel)

        assertNotSame(instance1, instance2)
    }

    @Test
    fun WHEN_configuration_changed_and_discardSavedState_is_true_on_restore_THEN_old_instances_destroyed() {
        var owner = TestOwner()
        val ctx = owner.componentContext()
        val instance1 = ctx.viewModelStore.getOrCreate(key = "key", factory = ::TestViewModel)

        owner = owner.recreate()
        owner.componentContext(discardSavedState = true)

        assertTrue(instance1.isDestroyed)
    }

    @Test
    fun GIVEN_enabled_BackCallback_registered_WHEN_onBackPressed_THEN_callback_called() {
        val owner = TestOwner()
        val ctx = owner.componentContext()
        var isCalled = false
        ctx.navigationEventDispatcher.addHandler { isCalled = true }

        owner.navigationEventDispatcher.addDirectInput().backCompleted()

        assertTrue(isCalled)
    }

    @Test
    fun GIVEN_disabled_BackCallback_registered_WHEN_onBackPressed_THEN_callback_not_called() {
        val owner = TestOwner()
        val ctx = owner.componentContext()
        var isCalled = false
        ctx.navigationEventDispatcher.addHandler(isBackEnabled = false) { isCalled = true }

        owner.navigationEventDispatcher.addDirectInput().backCompleted()

        assertFalse(isCalled)
    }
}
