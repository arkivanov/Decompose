package com.arkivanov.decompose.router.stack

import com.arkivanov.decompose.Child
import kotlinx.coroutines.flow.StateFlow

val <C : Any, T : Any> StateFlow<ChildStack<C, T>>.active: Child.Created<C, T> get() = value.active

val <C : Any, T : Any> StateFlow<ChildStack<C, T>>.backStack: List<Child.Created<C, T>> get() = value.backStack

val <C : Any, T : Any> StateFlow<ChildStack<C, T>>.items: List<Child.Created<C, T>> get() = value.items
