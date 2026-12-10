package com.arkivanov.decompose

import com.arkivanov.essenty.lifecycle.attachToApplication
import com.arkivanov.essenty.lifecycle.doOnDestroy
import kotlin.experimental.ExperimentalObjCName

@OptIn(ExperimentalObjCName::class)
fun attachToApplication(
    @ObjCName(swiftName = "_") componentContext: HostComponentContext,
): HostComponentContext {
    attachToApplication(componentContext.lifecycle)
    componentContext.lifecycle.doOnDestroy(componentContext::destroy)
    return componentContext
}
