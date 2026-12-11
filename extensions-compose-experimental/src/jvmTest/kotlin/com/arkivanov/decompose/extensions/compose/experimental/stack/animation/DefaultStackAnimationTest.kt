package com.arkivanov.decompose.extensions.compose.experimental.stack.animation

import androidx.compose.animation.core.tween
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.MainTestClock
import androidx.compose.ui.test.junit4.createComposeRule
import com.arkivanov.decompose.Child
import com.arkivanov.decompose.extensions.compose.experimental.animateFloat
import com.arkivanov.decompose.extensions.compose.experimental.takeSorted
import com.arkivanov.decompose.extensions.compose.stack.animation.Direction
import com.arkivanov.decompose.router.stack.ChildStack
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@Suppress("TestFunctionName")
class DefaultStackAnimationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun WHEN_animating_push_and_stack_popped_during_animation_THEN_animated_push_and_pop_fully() {
        val anim = defaultStackAnimation()
        var stack by mutableStateOf(stack("1"))
        val values1 = ArrayList<Pair<Long, Float>>()
        val values2 = ArrayList<Pair<Long, Float>>()

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                val value by transition.animateFloat(durationMillis = 1000)
                val pair = composeRule.mainClock.currentTime to value

                when (it.key) {
                    "1" -> values1 += pair
                    "2" -> values2 += pair
                }
            }
        }

        stack = stack("1", "2")
        composeRule.mainClock.advanceFramesBy(millis = 500L)
        stack = stack("1")
        composeRule.waitForIdle()

        val v11 = values1.takeSorted(compareByDescending { it.second })
        val v21 = values2.takeSorted(compareBy { it.second })
        assertTrue(v11.size > 10)
        assertTrue(v21.size > 10)
        assertEquals(1F, v11.first().second)
        assertEquals(0F, v11.last().second)
        assertEquals(0F, v21.first().second)
        assertEquals(1F, v21.last().second)

        val v12 = values1.drop(v11.size - 1).takeSorted(compareBy { it.second })
        val v22 = values2.drop(v21.size - 1).takeSorted(compareByDescending { it.second })
        assertTrue(v12.size > 10)
        assertTrue(v22.size > 10)
        assertEquals(0F, v12.first().second)
        assertEquals(1F, v12.last().second)
        assertEquals(1F, v22.first().second)
        assertEquals(0F, v22.last().second)
    }

    @Test
    fun WHEN_animating_push_and_stack_popped_during_animation_THEN_first_child_restarted() {
        val anim = defaultStackAnimation()
        var stack by mutableStateOf(stack("1"))
        var counter = 0

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                transition.animateFloat(durationMillis = 1000)

                if (it.key == "1") {
                    LaunchedEffect(Unit) {
                        counter++
                    }
                }
            }
        }

        stack = stack("1", "2")
        composeRule.mainClock.advanceFramesBy(millis = 500L)
        stack = stack("1")
        composeRule.waitForIdle()

        assertEquals(2, counter)
    }

    @Test
    fun WHEN_created_and_idle_THEN_stackAnimationDirection_is_null() {
        val anim = defaultStackAnimation()
        var stack by mutableStateOf(stack("1"))
        var direction: Direction? = null

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                transition.animateFloat(durationMillis = 1000)
                if (it.key == "1") {
                    LaunchedEffect(stackAnimationDirection) {
                        direction = stackAnimationDirection
                    }
                }
            }
        }

        composeRule.waitForIdle()

        assertNull(direction)
    }

    @Test
    fun WHEN_animating_push_THEN_new_stackAnimationDirection_is_ENTER_FRONT() {
        val anim = defaultStackAnimation()
        var stack by mutableStateOf(stack("1"))
        var direction: Direction? = null

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                transition.animateFloat(durationMillis = 1000)
                if (it.key == "2") {
                    LaunchedEffect(stackAnimationDirection) {
                        direction = stackAnimationDirection
                    }
                }
            }
        }

        stack = stack("1", "2")
        composeRule.mainClock.advanceFramesBy(millis = 500L)

        assertEquals(Direction.ENTER_FRONT, direction)
    }

    @Test
    fun WHEN_animating_push_THEN_old_stackAnimationDirection_is_EXIT_BACK() {
        val anim = defaultStackAnimation()
        var stack by mutableStateOf(stack("1"))
        var direction: Direction? = null

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                transition.animateFloat(durationMillis = 1000)
                if (it.key == "1") {
                    LaunchedEffect(stackAnimationDirection) {
                        direction = stackAnimationDirection
                    }
                }
            }
        }

        stack = stack("1", "2")
        composeRule.mainClock.advanceFramesBy(millis = 500L)

        assertEquals(Direction.EXIT_BACK, direction)
    }

    @Test
    fun WHEN_animated_push_and_idle_THEN_new_stackAnimationDirection_is_null() {
        val anim = defaultStackAnimation()
        var stack by mutableStateOf(stack("1"))
        var direction: Direction? = null

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                transition.animateFloat(durationMillis = 1000)
                if (it.key == "2") {
                    LaunchedEffect(stackAnimationDirection) {
                        direction = stackAnimationDirection
                    }
                }
            }
        }

        stack = stack("1", "2")
        composeRule.mainClock.advanceFramesBy(millis = 1000L)
        composeRule.waitForIdle()

        assertNull(direction)
    }

    @Test
    fun WHEN_animating_pop_THEN_old_stackAnimationDirection_is_EXIT_FRONT() {
        val anim = defaultStackAnimation()
        var stack by mutableStateOf(stack("1", "2"))
        var direction: Direction? = null

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                transition.animateFloat(durationMillis = 1000)
                if (it.key == "2") {
                    LaunchedEffect(stackAnimationDirection) {
                        direction = stackAnimationDirection
                    }
                }
            }
        }

        stack = stack("1")
        composeRule.mainClock.advanceFramesBy(millis = 500L)

        assertEquals(Direction.EXIT_FRONT, direction)
    }

    @Test
    fun WHEN_animating_pop_THEN_new_stackAnimationDirection_is_ENTER_BACK() {
        val anim = defaultStackAnimation()
        var stack by mutableStateOf(stack("1", "2"))
        var direction: Direction? = null

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                transition.animateFloat(durationMillis = 1000)
                if (it.key == "1") {
                    LaunchedEffect(stackAnimationDirection) {
                        direction = stackAnimationDirection
                    }
                }
            }
        }

        stack = stack("1")
        composeRule.mainClock.advanceFramesBy(millis = 500L)

        assertEquals(Direction.ENTER_BACK, direction)
    }

    @Test
    fun WHEN_animated_pop_and_idle_THEN_new_stackAnimationDirection_is_null() {
        val anim = defaultStackAnimation()
        var stack by mutableStateOf(stack("1", "2"))
        var direction: Direction? = null

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                transition.animateFloat(durationMillis = 1000)
                if (it.key == "1") {
                    LaunchedEffect(stackAnimationDirection) {
                        direction = stackAnimationDirection
                    }
                }
            }
        }

        stack = stack("1")
        composeRule.mainClock.advanceFramesBy(millis = 1000L)
        composeRule.waitForIdle()

        assertNull(direction)
    }

    @Test
    fun WHEN_animating_push_and_stack_pushed_during_animation_THEN_only_last_child_displayed() {
        val anim = fadingStackAnimation()
        var stack by mutableStateOf(stack("1"))
        val displayedKeys = HashSet<String>()

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                DisposableEffect(it.key) {
                    displayedKeys += it.key
                    onDispose { displayedKeys -= it.key }
                }
            }
        }

        stack = stack("1", "2")
        composeRule.mainClock.advanceFramesBy(millis = 500L)
        stack = stack("1", "2", "3")
        composeRule.waitForIdle()

        assertEquals(setOf("3"), displayedKeys)
    }

    @Test
    fun WHEN_animating_pop_and_stack_pushed_during_animation_THEN_only_last_child_displayed() {
        val anim = fadingStackAnimation()
        var stack by mutableStateOf(stack("1", "2"))
        val displayedKeys = HashSet<String>()

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                DisposableEffect(it.key) {
                    displayedKeys += it.key
                    onDispose { displayedKeys -= it.key }
                }
            }
        }

        stack = stack("1")
        composeRule.mainClock.advanceFramesBy(millis = 500L)
        stack = stack("1", "3")
        composeRule.waitForIdle()

        assertEquals(setOf("3"), displayedKeys)
    }

    @Test
    fun WHEN_animating_push_and_stack_popped_during_animation_THEN_only_previous_child_displayed() {
        val anim = fadingStackAnimation()
        var stack by mutableStateOf(stack("1"))
        val displayedKeys = HashSet<String>()

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                DisposableEffect(it.key) {
                    displayedKeys += it.key
                    onDispose { displayedKeys -= it.key }
                }
            }
        }

        stack = stack("1", "2")
        composeRule.mainClock.advanceFramesBy(millis = 500L)
        stack = stack("1")
        composeRule.waitForIdle()

        assertEquals(setOf("1"), displayedKeys)
    }

    @Test
    fun WHEN_push_settles_and_stack_popped_THEN_only_previous_child_displayed() {
        val anim = fadingStackAnimation()
        var stack by mutableStateOf(stack("1"))
        val displayedKeys = HashSet<String>()

        composeRule.setContent {
            anim(stack = stack, modifier = Modifier) {
                DisposableEffect(it.key) {
                    displayedKeys += it.key
                    onDispose { displayedKeys -= it.key }
                }
            }
        }

        stack = stack("1", "2")
        composeRule.mainClock.advanceFramesBy(millis = 1000L)
        composeRule.waitForIdle()
        stack = stack("1")
        composeRule.waitForIdle()

        assertEquals(setOf("1"), displayedKeys)
    }

    private fun defaultStackAnimation(): DefaultStackAnimation<String, Any> =
        DefaultStackAnimation(
            disableInputDuringAnimation = true,
            predictiveBackParams = { null },
            selector = { _, _, _, _ -> null },
        )

    private fun fadingStackAnimation(): DefaultStackAnimation<String, Any> =
        DefaultStackAnimation(
            disableInputDuringAnimation = true,
            predictiveBackParams = { null },
            selector = { _, _, _, _ -> fade(animationSpec = tween(durationMillis = 1000)) },
        )

    private fun MainTestClock.advanceFramesBy(millis: Long) {
        val endTime = currentTime + millis
        while (currentTime < endTime) {
            advanceTimeByFrame()
        }
    }

    private fun child(key: String): Child.Created<String, Any> =
        Child.Created(configuration = "Config", instance = Any(), key = key)

    private fun stack(vararg keys: String): ChildStack<String, Any> =
        ChildStack(
            active = child(keys.last()),
            backStack = keys.dropLast(1).map(::child),
        )
}
