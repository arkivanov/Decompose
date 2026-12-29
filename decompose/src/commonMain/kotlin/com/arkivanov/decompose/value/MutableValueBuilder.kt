package com.arkivanov.decompose.value

import com.arkivanov.decompose.Cancellation
import com.arkivanov.decompose.Lock
import com.arkivanov.decompose.synchronized

/**
 * Returns a new instance of [MutableValue] initialized with the provided [initialValue].
 */
fun <T : Any> MutableValue(initialValue: T): MutableValue<T> = MutableValueImpl(initialValue)

private class MutableValueImpl<T : Any>(initialValue: T) : MutableValue<T>() {

    private val lock = Lock()
    private var _value: T = initialValue
    private var isEmitting = false
    private var observers: Map<(T) -> Unit, Registration> = emptyMap()

    override var value: T
        get() = lock.synchronized { _value }
        set(value) {
            setValue(value)
        }

    override fun compareAndSet(expected: T, new: T): Boolean =
        setValue(new) { it === expected }

    private inline fun setValue(value: T, predicate: (T) -> Boolean = { true }): Boolean {
        lock.synchronized {
            if (!predicate(_value)) {
                return false
            }

            _value = value

            if (isEmitting) {
                return true
            }

            isEmitting = true
        }

        try {
            emit()
        } catch (e: Throwable) {
            lock.synchronized { isEmitting = false }
            throw e
        }

        return true
    }

    private fun emit() {
        while (true) {
            val value: T
            val observersCopy: Map<(T) -> Unit, Registration>

            lock.synchronized {
                value = _value
                observersCopy = observers
            }

            observersCopy.forEach { (observer, registration) ->
                if (registration.isEnabled && lock.synchronized { observers[observer] === registration }) {
                    observer(value)
                }
            }

            lock.synchronized {
                if (value === _value) {
                    isEmitting = false
                    return
                }
            }
        }
    }

    override fun subscribe(observer: (T) -> Unit): Cancellation {
        val token = subscribeObserver(observer)

        return Cancellation { unsubscribeObserver(observer, token) }
    }

    private fun subscribeObserver(observer: (T) -> Unit): Any {
        val token = Any()

        lock.synchronized {
            observers[observer]?.let { return it.token }

            observers += observer to Registration(token, isEnabled = false)
        }

        while (true) {
            val value = lock.synchronized { _value }

            try {
                observer(value)
            } catch (e: Throwable) {
                unsubscribeObserver(observer, token)
                throw e
            }

            lock.synchronized {
                if (observers[observer]?.token !== token) {
                    return token
                }

                if (value === _value) {
                    observers += observer to Registration(token, isEnabled = true)
                    return token
                }
            }
        }
    }

    private fun unsubscribeObserver(observer: (T) -> Unit, token: Any) {
        lock.synchronized {
            if (observers[observer]?.token === token) {
                observers -= observer
            }
        }
    }

    private class Registration(val token: Any, val isEnabled: Boolean)
}
