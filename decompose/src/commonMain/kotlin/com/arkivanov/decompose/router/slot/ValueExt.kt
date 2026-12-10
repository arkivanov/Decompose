package com.arkivanov.decompose.router.slot

import com.arkivanov.decompose.Child
import kotlinx.coroutines.flow.StateFlow

val <C : Any, T : Any> StateFlow<ChildSlot<C, T>>.child: Child.Created<C, T>? get() = value.child
